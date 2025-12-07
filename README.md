# Labyrint – Maze Game

### 🎥 Video ukážka
https://youtu.be/HOfUpu1USqI

---

## 🧩 Základná logika hry
Hra funguje na jednoduchom princípe: hráč sa objaví na náhodnom mieste v bludisku, pohybuje sa po dostupných cestách a jeho cieľom je nájsť dlaždicu **END**. Hráč nemôže prechádzať cez steny (**WALL**).  
Herný stav sa neustále vyhodnocuje – hráč vyhrá, ak sa dostane do cieľa v časovom limite.  
Ak čas vyprší, prehrá.

---

## 🗺️ Generovanie herného poľa
Bludisko je reprezentované triedou `Maze`, ktorá obsahuje dvojrozmerné pole `Tile[][]`.  

### Každá dlaždica má typ:
- **WALL** – neprechodná prekážka  
- **PATH** – voľná cesta  
- **START** – náhodná počiatočná pozícia hráča  
- **END** – cieľ, ktorý hráč musí nájsť  

### Hlavné metódy:
- `generate()` – náhodne vytvorí schodnú cestu od START po END  
- `isWall(x, y)` – kontrola, či je na pozícii prekážka  
- `getTile(x, y)` – vráti informácie o konkrétnej dlaždici  

---

## 🎮 Herné stavy (GameState)
Hra môže byť v jednom z troch stavov:

- **PLAYING** – hráč sa pohybuje  
- **WON** – dosiahol END  
- **LOST** – vypršal čas  

Po každom pohybe hráča sa volá `Game.update()`, ktorá:

1. Skontroluje, či hráč dosiahol END → **WON**  
2. Skontroluje čas → ak vypršal → **LOST**  
3. Inak hra pokračuje  

---

## 🧍‍♂️ Pohyb hráča
Hráč (`Player`) sa môže pohybovať v štyroch smeroch:

- UP  
- DOWN  
- LEFT  
- RIGHT  

Pohyb je povolený iba vtedy, ak cieľová dlaždica nie je **WALL**.  
Metóda `move(direction)` aktualizuje pozíciu hráča.

---

## 🔄 Herný cyklus
Každý pohyb hráča spôsobí volanie `Game.update()`, ktorá kontroluje:

- platnosť pohybu  
- ukončenie hry  
- priebeh časovača  

Bludisko, pozícia hráča a čas sú zobrazované v reálnom čase.

---

## 📌 Zhrnutie
Táto hra demonštruje:

- prácu s náhodným generovaním bludiska  
- implementáciu herných stavov  
- spracovanie vstupov hráča  
- základný herný cyklus  
- objektovo orientovaný návrh v Jave  

Projekt vznikol v rámci semestrálneho zadania.
