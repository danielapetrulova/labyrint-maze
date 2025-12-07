ODKAZ NA VIDEOZÁKLADNÁ LOGIKA HRY
https://youtu.be/HOfUpu1USqI


Hra Labyrynt- Maze funguje na jednoduchom princípe: hráč sa dostane na náhodné pole v bludisku, v ktorom sa následne pohybuje a musí nájsť cestu do cieľa, pričom sa nedá prechádzať cez steny. Herný stav sa neustále vyhodnocuje a po dosiahnutí cieľa alebo vypršaní času sa hra ukončí. V prípade dosiahnutia cieľa v riadnom čase, hráč postupuje do ďalšieho levelu. V opačnom prípade, že ak čas uplynie hráč prehráva a musí ísť znova.
SPÔSOB GENEROVANIA HERNÉHO POĽA
Pri hre labyrint – maze, je pri generovaný herného poľa potrebné:
1.	Náhodné vygenerované pole ( bludisko)
      	Herné pole je reprezentované triedou Maze, ktorá obsahuje ktorý obsahuje dvojrozmerné pole dlaždíc (Tile[][]) . Pri inicializácii poľa sa náhodne vygeneruje šírka (width) a výška(height) bludiska, ktoré sa budú každým levelom zväčšovať
      	Každá dlaždica (Tile) má typ (TileType), ktorý môže byť:
      •	WALL – neprechodná prekážka
      •	PATH – cesta, po ktorej sa hráč môže pohybovať
      •	START – počiatočná pozícia hráča, ktorá je náhodne vygenerovaná
      •	END – cieľová pozícia, kde hráč vyhráva
      	Generovanie bludiska zabezpečuje metóda generate(), ktorá vytvorí náhodnú, ale schodnú cestu od START po END.
      	Metóda isWall(x, y) umožňuje rýchlu kontrolu, či sa na daných súradniciach nachádza prekážka (WALL).
      	Metóda getTile(x, y) slúži na získanie informácií o konkrétnej dlaždici, čo je užitočné pri vykresľovaní aj pri kontrole stavu hry.
      SPÔSOB OVEROVANIA STAVOV HRY
      	Po každom ťahu v hre labyrint – maze sa kontroluje, či je hra prehratá, vyhratá alebo pokračuje. Hra môže mať tri stavy (GameState):
1.	PLAYING – Hra prebieha, hráč sa môže pohybovať
2.	WON – Hráč sa dostal na cieľovú dlaždicu (END)
3.	LOST – Hra skončila neúspešne, ak:
      •	Vypršal čas (časovač Timer), ktorý sa aktualizuje priebežne
      Po každom pohybe hráča (Player.move(Direction)) sa volá metóda Game.update(), ktorá:
1.	Skontroluje, či hráč dosiahol END → hráč vyhráva (state = WON).
2.	Ak hráčovi vypršal čas → hra končí (state = LOST)
3.	Inak hra pokračuje (state = PLAYING).
      SPÔSOB PRECHODU MEDZI STAVMI DLAŽDÍC A ŤAHY HRÁČA
      	Hráč (Player) sa pohybuje po bludisku a môže vykonávať nasledovné akcie / ťahy:
      •	Pohyb hore (UP)
      •	Pohyb  dole (DOWN)
      •	Pohyb  doľava (LEFT)
      •	Pohyb  doprava (RIGHT)
      	Všetky pohyby vie vykonať ak nie je v ceste WALL.
      	Pohyb sa realizuje metódou move(direction), ktorá skontroluje, či cieľová dlaždica nie je WALL.
      	Ak je pohyb možný, hráčova pozícia sa aktualizuje (x, y).
      	Ak hráč dosiahne END, hra sa označí ako vyhraná (GameState.WON).
      	Ak sa hráč nemôže nikam pohnúť (vypršal čas), hra sa označí ako prehratá (GameState.LOST).

CELKOVÁ LOGIKA HRY
1.	Používateľ ovláda hráča prostredníctvom rozhrania, ktoré spracováva vstupy
2.	Každý pohyb hráča vyvolá aktualizáciu hry (Game.update()), kde sa skontroluje:
      a.	Či je pohyb platný (isWall(x, y)).
      b.	Či hra dospela do koncového stavu (isFinished()).
3.	Časovač (Timer) meria, ako dlho hráč hrá, a keď čas uplynie hra sa končí – hráč prehráva
4.	Používateľ vidí stav hry v reálnom čase ktoré zobrazí bludisko, pozíciu hráča a čas hry.

