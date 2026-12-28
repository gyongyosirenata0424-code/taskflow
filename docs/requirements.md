# TaskFlow — Követelményspecifikáció (Requirements)

## 1. Stakeholderek és Szerepkörök

Az alábbi táblázat foglalja össze a TaskFlow rendszer elsődleges végfelhasználóit és a projektet támogató érintetteket (stakeholdereket):

| Szerepkör / Stakeholder | Típus | Fő cél (Goal) | Fontos igény / Kockázat (Need / Risk) |
| :--- | :--- | :--- | :--- |
| **Projektvezető (Project Manager)** | Tényleges végfelhasználó | A csapat feladatainak átlátása, priorizálása, határidők és mérföldkövek nyomon követése. | **Igény:** Valós idejű státuszkövetés és gyors szűrés. <br> **Kockázat:** Átláthatatlan tábla esetén elcsúsznak a határidők. |
| **Fejlesztő (Developer)** | Tényleges végfelhasználó | A saját feladatainak (issue-k) megtekintése, státuszok frissítése és az elfogadási kritériumok elérése. | **Igény:** Egyértelmű feladatleírások és gyors, minimális adminisztráció. <br> **Kockázat:** Túl bonyolult felület esetén elmarad a státuszok frissítése. |
| **Tesztelő / Reviewer (QA)** | Tényleges végfelhasználó | Az elkészült feladatok ellenőrzése az elfogadási kritériumok alapján, hibák visszajelzése. | **Igény:** Könnyű visszakövethetőség a követelmények és a teszteredmények között. <br> **Kockázat:** Hiányos kritériumok miatt hibás funkciók kerülnek élesbe. |
| **Terméktulajdonos / Megrendelő (Product Owner)** | Támogató stakeholder | A projekt üzleti céljainak meghatározása és a leszállított érték ellenőrzése. | **Igény:** Rendszeres áttekintés a készültségi fokról (MVP scope). <br> **Kockázat:** Folyamatos igényváltozás (*scope creep*) veszélyezteti a leadást. |
| **Rendszerüzemeltető (DevOps / Admin)** | Támogató stakeholder | A rendszer stabil futtatása, jogosultságok kezelése és az adatok biztonságos mentése. | **Igény:** Egyszerű, konténerizált telepíthetőség és biztonságos konfiguráció. <br> **Kockázat:** Érzékeny adatok kiszivárgása vagy szolgáltatásleállás. |
## 2. Terjedelem meghatározása (In-Scope / Out-of-Scope)

### In-Scope (Az MVP részét képező alapfunkciók)
1. **Feladatok (Issue-k) létrehozása és szerkesztése:** Cím, részletes leírás, prioritás és határidő megadása.
2. **Státuszkezelés (Kanban munkafolyamat):** A feladatok állapotának követése és módosítása (*Teendő / Folyamatban / Ellenőrzés alatt / Kész*).
3. **Feladatok hozzárendelése csapattagokhoz (Assignee):** Egyértelmű felelős kijelölése minden egyes feladathoz.
4. **Címkézés és szűrés:** Feladatok kategorizálása címkékkel (pl. `bug`, `feature`, `docs`) és szűrés státusz vagy felelős alapján.
5. **Kommentelés a feladatokhoz:** Rövid visszajelzések, kérdések és státuszfrissítések rögzítése az adott issue alatt.
6. **Alapvető szerepkör- és hozzáférés-kezelés:** Felhasználók azonosítása és a projektadatok védelme.

### Out-of-Scope (Kizárt funkciók és indoklásuk)
1. **Beépített valós idejű chat és videóhívás:** *Indok:* Külső eszközök (pl. MS Teams, Discord) már adottak, a saját chat fejlesztése aránytalanul nagy erőforrást venne el az alapfunkcióktól.
2. **Időmérő (Time tracking) és számlázási modul:** *Indok:* A TaskFlow célja a feladatok státuszának és felelőseinek követése, nem pedig a munkaidő-elszámolás vagy pénzügyi adminisztráció.
3. **Natív mobilalkalmazás (iOS / Android):** *Indok:* Az első verzióban a reszponzív webes felület minden eszközön elegendő hozzáférést biztosít, a natív appok fenntartása túlterhelné a fejlesztést.
4. **AI-alapú automatikus feladatgenerálás és becslés:** *Indok:* Bár látványos kiegészítő lenne, nem szükséges a rendszer alapértékéhez, és jelentősen növelné a technikai komplexitást.
5. **Külső naptár- és e-mail kliens kétirányú szinkronizáció:** *Indok:* A külső API-integrációk hibakezelése elvinné a fókuszt az alapvető backlog- és státuszkezelés stabil megvalósításáról.
## 3. Funkcionális követelmények és User Story-k

Epic 1: Feladatkezelés és Kanban munkafolyamat
### FR-01: Új feladat (Issue) létrehozása
- **Description:** As a *Projektvezető*, I want *to create a new task with a title, description, priority, and due date*, so that *the team has clear, trackable work items*.
- **Acceptance criteria:**
    - **Given** a bejelentkezett Projektvezető a projekt táblán tartózkodik, **when** kitölti az új feladat kötelező mezőit (cím, leírás, prioritás) és menti azt, **then** a feladat megjelenik a táblán *Teendő (To Do)* státuszban.
    - **Given** a Projektvezető üres címmel próbál feladatot menteni, **when** a mentés gombra kattint, **then** a rendszer hibaüzenetet jelenít meg, és nem hozza létre a feladatot.

### FR-02: Feladat státuszának módosítása (Kanban munkafolyamat)
- **Description:** As a *Fejlesztő*, I want *to update the status of my assigned task (To Do, In Progress, Review, Done)*, so that *the team can see real-time progress*.
- **Acceptance criteria:**
    - **Given** egy létező feladat *Teendő* státuszban van, **when** a Fejlesztő átállítja a státuszát *Folyamatban* állapotra, **then** a feladat azonnal az új oszlopban jelenik meg, és az állapotváltozás mentésre kerül.

Epic 2: Csapatmunka és átláthatóság
### FR-03: Felelős (Assignee) hozzárendelése és szűrés
- **Description:** As a *Fejlesztő*, I want *to assign a task to a team member and filter tasks by assignee or label*, so that *everyone knows their responsibilities and can find relevant tasks quickly*.
- **Acceptance criteria:**
    - **Given** a projekt táblán több csapattaghoz rendelt feladat is szerepel, **when** a felhasználó kiválasztja a saját nevét az *Assignee* szűrőben, **then** a felület kizárólag a hozzá rendelt feladatokat jeleníti meg.

### FR-04: Feladat ellenőrzése és kommentelése
- **Description:** As a *Tesztelő / Reviewer*, I want *to add review comments to a task and approve or send it back for rework*, so that *only verified tasks reach the Done state*.
- **Acceptance criteria:**
    - **Given** egy feladat *Ellenőrzés alatt (Review)* státuszban van, **when** a Tesztelő megjegyzést ír és visszaküldi javításra, **then** a megjegyzés megjelenik a feladat előzményeiben, és a státusz visszavált *Folyamatban* állapotra.

---

## 4. Nem funkcionális követelmények (NFR)

- **NFR-01 (Teljesítmény):** A feladatlista és a Kanban tábla betöltési ideje normál hálózati kapcsolat mellett nem haladhatja meg az **1,5 másodpercet** (legfeljebb 500 aktív feladat és 20 egyidejű felhasználó esetén).
- **NFR-02 (Biztonság):** A felhasználói jelszavakat kizárólag erős, sózott kriptográfiai hash algoritmussal (pl. *BCrypt*) szabad tárolni; érzékeny konfigurációs adatok (kulcsok, adatbázis-jelszavak) nem kerülhetnek a forráskódba.
- **NFR-03 (Megbízhatóság és adatintegritás):** A feladatok státuszváltásai és módosításai tranzakcionálisan kerülnek mentésre az adatbázisban, biztosítva, hogy hálózati vagy szerverhiba esetén se vesszenek el már rögzített adatok.
- **NFR-04 (Használhatóság / Usability):** A felhasználói felület legyen letisztult és intuitív: egy új felhasználó külön betanítás nélkül, legfeljebb **3 kattintással** létre tudjon hozni egy új feladatot.
- **NFR-05 (Hordozhatóság):** Az alkalmazásnak konténerizált környezetben (Docker) és minden modern asztali böngészőben (Chrome, Firefox, Edge legfrissebb verziói) azonos módon kell működnie.

NFR mérési terv:• NFR-01 (Teljesítmény – max. 1,5 mp betöltés): Mérési módszer: Böngésző Fejlesztői Eszközök (Chrome DevTools → Network fül) segítségével mérjük a főoldal és a szűrési API válaszidejét 500 tesztadat betöltése mellett, 10 egymást követő lekérés átlagából.
• NFR-02 (Biztonság – titkok védelme): Mérési módszer: Code Review ellenőrzés és git log átvizsgálás, hogy egyetlen commitban sem szerepel jelszó vagy .env fájl.

Fő folyamat (Feladat életciklusa):1. Belépés → A felhasználó megnyitja a TaskFlow táblát.
2. Létrehozás → A Projektvezető új feladatot vesz fel (To Do).
3. Kiosztás és munka → A Fejlesztő elvállalja, és áthúzza In Progress oszlopba.
4. Ellenőrzés → Elkészülés után Review státuszba teszi, ahol a Reviewer kommentel és jóváhagyja.
5. Lezárás → A feladat bekerül a Done oszlopba.