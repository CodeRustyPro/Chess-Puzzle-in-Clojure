(ns adventure.core
  (:require [clojure.string :as str]
            [clojure.core.match :refer [match]]))

(defn square [f r]
  (keyword (str (nth "abcdefgh" f) (inc r))))

(defn exits [f r]
  (merge (if (< r 7) {:north (square f (inc r))} {})
         (if (> r 0) {:south (square f (dec r))} {})
         (if (< f 7) {:east  (square (inc f) r)} {})
         (if (> f 0) {:west  (square (dec f) r)} {})))

(defn plain-room [f r]
  {:title    (str "on " (name (square f r)))
   :desc     "An empty square.  The board stretches away in every direction."
   :dir      (exits f r)
   :contents #{}})

(def special-rooms
  {:e1 {:desc "A sign here reads: \"WHITE TO MOVE AND WIN. \n White: King on c6, Bishop on b6, Pawn on b7.  Black: King on a6.  Take the pawn to b8 and promote it.  Careful: a queen gives stalemate!\""}
   :c6 {:title "on c6, next to the White King"
        :desc "The White King guards b5 and b7."}
   :b6 {:title "on b6, next to the White Bishop"
        :desc "The White Bishop guards a5 and a7."}
   :a6 {:title "on a6, next to the Black King"
        :desc "The Black King is trapped in the corner."}
   :b7 {:desc "The pawn's square, one step from the last rank."
        :contents #{:pawn}}})

(def init-rooms
  (into {} (for [f (range 8)
                 r (range 8)]
             [(square f r) (merge (plain-room f r) (special-rooms (square f r)))])))

(def init-items
  {:pawn   {:name "a White Pawn"
            :desc "A pawn that reaches b8 can be promoted to a queen, rook, bishop or knight."}
   :knight {:name "a White Knight"
            :desc "A white knight, born from a humble pawn."}})

(def init-adventurer
  {:location :e1
   :inventory #{}
   :tick 0
   :seen #{}})

(def init-state
  {:rooms init-rooms
   :items init-items
   :adventurer init-adventurer})

(defn canonicalize [input]
  (mapv keyword (str/split input #" ")))

(defn status [state]
  (let [location (get-in state [:adventurer :location])
        room (get-in state [:rooms location])]
    (print (str "You are " (:title room) "."))
    (when-not (contains? (get-in state [:adventurer :seen]) location)
      (print (str " " (:desc room))))
    (println)
    (doseq [item (:contents room)]
      (println (str "You see " (get-in state [:items item :name]) " here.")))
    (update-in state [:adventurer :seen] conj location)))

(defn go [state dir]
  (let [location (get-in state [:adventurer :location])
        dest (get-in state [:rooms location :dir dir])]
    (if (nil? dest)
      (do (println "You can't go that way.")
          state)
      (assoc-in state [:adventurer :location] dest))))

(defn look [state]
  (let [location (get-in state [:adventurer :location])]
    (println (get-in state [:rooms location :desc]))
    state))

(defn examine [state item]
  (let [location (get-in state [:adventurer :location])
        in-room (contains? (get-in state [:rooms location :contents]) item)
        in-hand (contains? (get-in state [:adventurer :inventory]) item)]
    (if (or in-room in-hand)
      (println (get-in state [:items item :desc]))
      (println "You don't see that here."))
    state))

(defn inventory [state]
  (let [inv (get-in state [:adventurer :inventory])]
    (if (empty? inv)
      (println "You are not carrying anything.")
      (doseq [item inv]
        (println (str "You are carrying " (get-in state [:items item :name]) "."))))
    state))

(defn take-item [state item]
  (let [location (get-in state [:adventurer :location])]
    (if (contains? (get-in state [:rooms location :contents]) item)
      (let [state (update-in state [:rooms location :contents] disj item)]
        (println "Taken.")
        (update-in state [:adventurer :inventory] conj item))
      (do (println "That isn't here.")
          state))))

(defn drop-item [state item]
  (let [location (get-in state [:adventurer :location])]
    (if (contains? (get-in state [:adventurer :inventory]) item)
      (let [state (update-in state [:adventurer :inventory] disj item)]
        (println "Dropped.")
        (update-in state [:rooms location :contents] conj item))
      (do (println "You aren't carrying that.")
          state))))

(defn promote [state piece]
  (let [location (get-in state [:adventurer :location])
        has-pawn (contains? (get-in state [:adventurer :inventory]) :pawn)]
    (cond (not has-pawn)
          (do (println "You aren't carrying a pawn.") state)

          (not= location :b8)
          (do (println "This pawn can only be promoted on b8.") state)

          (= piece :knight)
          (do (println "The pawn becomes a White Knight!  It checks the Black King on a6.")
              (println "The bishop covers a5 and a7, the White King covers b5 and b7.")
              (println "CHECKMATE!  You win!")
              (assoc (assoc-in state [:adventurer :inventory] #{:knight}) :done true))

          :else
          (do (println "The Black King is not in check, but he has no legal moves.  STALEMATE!")
              (println "That's a draw, not a win.  Try a different piece.")
              state))))

(defn quit [state]
  (println "Goodbye!")
  (assoc state :done true))

(defn respond [state command]
  (match command
    [:n]                       (go state :north)
    [:north]                   (go state :north)
    [:go :north]               (go state :north)
    [:s]                       (go state :south)
    [:south]                   (go state :south)
    [:go :south]               (go state :south)
    [:e]                       (go state :east)
    [:east]                    (go state :east)
    [:go :east]                (go state :east)
    [:w]                       (go state :west)
    [:west]                    (go state :west)
    [:go :west]                (go state :west)
    [:look]                    (look state)
    [:examine item]            (examine state item)
    [:i]                       (inventory state)
    [:inventory]               (inventory state)
    [:take item]               (take-item state item)
    [:drop item]               (drop-item state item)
    [:promote :pawn :to piece] (promote state piece)
    [:quit]                    (quit state)
    :else                      (do (println "I don't understand.") state)))

(defn -main [& args]
  (loop [state init-state]
    (let [state (status state)
          _ (println "What do you want to do?")
          _ (print "> ")
          _ (flush)
          line (read-line)]
      (if (nil? line)
        (quit state)
        (let [new-state (respond state (canonicalize line))]
          (when-not (:done new-state)
            (recur (update-in new-state [:adventurer :tick] inc))))))))