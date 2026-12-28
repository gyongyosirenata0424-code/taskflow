# TaskFlow — Komponens- és Modulvázlat (C4 Level 3)

## 1. Belső modulok és felelősségük (Application / API containeren belül)

*(Megjegyzés: Mivel a Notifications funkció a 2. héten az Out-of-Scope listába került, az MVP architektúra az alábbi 4 alapmodulra épül.)*

1. **Identity & Access (Azonosítás és Jogosultságkezelés):**
    - *Felelősség:* Kezeli a felhasználók hitelesítését (bejelentkezését) és a szerepkör-alapú hozzáférés-ellenőrzést (*Projekt tag* vs. *Projektadminisztrátor*). Eldönti, hogy az adott felhasználó jogosult-e egy kért művelet végrehajtására.

2. **Projects (Projekt- és Táblakezelés):**
    - *Felelősség:* Felelős a projektek létrehozásáért, metaadataik kezeléséért és a projektcsapat tagjainak összerendeléséért. Biztosítja a Kanban tábla alapstruktúráját.

3. **Tasks (Feladatkezelés és Munkafolyamat):**
    - *Felelősség:* Kezeli a feladatok (issue-k) életciklusát: létrehozásukat, prioritásukat, határidejüket, felelősre (Assignee) szűrésüket és a Kanban státuszváltások (*To Do → In Progress → Review → Done*) szabályait.

4. **Comments (Visszajelzések és Megjegyzések):**
    - *Felelősség:* Lehetővé teszi szöveges visszajelzések és ellenőrzési megjegyzések rögzítését, valamint időrendi megjelenítését az egyes feladatok alatt.

---

## 2. Jogosultsági ellenőrzések (Kapcsolat az Identity & Access modullal)

Minden üzleti művelet előtt az alábbi modulok kérnek jogosultsági döntést az **Identity & Access** modultól:
- **Projects modul:** Ellenőrzi, hogy a felhasználó *Projektadminisztrátor*-e új projekt létrehozásakor vagy tagok hozzáadásakor.
- **Tasks modul:** Ellenőrzi, hogy a felhasználó tagja-e az adott projektnek, és jogosult-e új feladatot felvenni (*Admin*) vagy státuszt módosítani (*Tag / Admin*).
- **Comments modul:** Ellenőrzi, hogy a felhasználó hozzáfér-e az adott projekthez, mielőtt megjegyzést fűzne egy feladathoz.

---

## 3. Explicit függőségi szabályok (Dependency Rules)

1. **Adatbázis-elérési szabály:** A *Web UI* soha nem olvashat vagy írhat közvetlenül az adatbázisba; minden adatlekérés és módosítás kizárólag az *Application / API* REST végpontjain keresztül történhet.
2. **Modulközi adatelérési szabály:** A modulok nem nyúlhatnak bele közvetlenül egymás adatbázis-tábláiba (pl. a *Comments* modul nem módosíthatja közvetlenül a *Tasks* táblát) — minden módosítást a célmodul saját szolgáltatási (Service) interfészén keresztül kell kezdeményezni.
3. **Jogosultság-ellenőrzési szabály:** Az üzleti modulok (*Projects*, *Tasks*, *Comments*) nem tartalmazhatnak saját, beégetett szerepkör-ellenőrzést; a jogosultsági döntéseket központilag az *Identity & Access* modultól kell lekérniük.

---

## 4. Döntés a külön Component diagramról

- **Döntés:** Az MVP fázisban **nem készítünk külön vizuális C4 Component diagramot**, a fenti szöveges modulvázlat és függőségi szabályrendszer elegendő.
- **Indoklás:** A rendszer egy kis csapat által fejlesztett moduláris monolit, mindössze 4 jól elkülönülő üzleti modullal. Egy külön dobozos ábra nem adna hozzá olyan információt, amelyet a C4 Container diagram és ez a felelősségi/függőségi leírás ne fedne le világosan.
