# TaskFlow — UI/UX Tervezés: User Flow és Wireframe-ek

## 1. User Flow (Új feladat létrehozása)

![Create Task User Flow](./user-flow.png)

*(Szerkeszthető forrásfájl: [user-flow.mmd](./user-flow.mmd))*

---

## 2. Wireframe Állapotok

*(Megjegyzés: A képernyők kizárólag az adatmodellben és a `CreateTaskRequest` / `TaskResponse` API sémában definiált mezőket jelenítik meg.)*

### WF-01: Task Lista / Kanban Board (Alapállapot)
- **Adatforrás:** `GET /api/projects/{projectId}/tasks` (`id`, `title`, `status`, `priority`, `assigneeId`, `dueDate`)
- **Primary Action:** `[+ Új feladat]` gomb a jobb felső sarokban (csak `ADMIN` szerepkör esetén aktív).
- **Feedback:** Sikeres létrehozás után zöld értesítősáv (*„Feladat sikeresen létrehozva”*) jelenik meg 3 másodpercre.

```text
+-----------------------------------------------------------------------------------+

|  TaskFlow  |  Projekt: Webshop MVP           [ Szűrő: Felelős v ]  [+ Új feladat] |
+-----------------------------------------------------------------------------------+

|  TO DO (2)            |  IN PROGRESS (1)      |  REVIEW (1)         |  DONE (1)   |
|-----------------------|-----------------------|---------------------|-------------|
| +-------------------+ | +-------------------+ | +-----------------+ | +---------+ |
| | [HIGH] API terv   | | | [MED] Login UI    | | | [LOW] Git repo  | | | ERD     | |
| | Felelős: Renáta   | | | Felelős: Csaba    | | | Felelős: Krisz  | | | Kész    | |
| | Határidő: 04.15   | | | Határidő: 04.12   | | | Határidő: 04.10 | | |         | |
| +-------------------+ | +-------------------+ | +-----------------+ | +---------+ |
+-----------------------------------------------------------------------------------+
```

---

### WF-02: Create Task Modális Űrlap (Kitöltési állapot)
- **Adatforrás:** `POST /api/projects/{projectId}/tasks` (`CreateTaskRequest`: `title`, `description`, `priority`, `assigneeId`, `dueDate`)
- **Primary Action:** `[Mentés]` gomb (elküldi a `POST` kérést).
- **Cancel / Back:** `[Mégse]` gomb vagy a jobb felső `[X]` ikon (mentés nélkül visszatér a `WF-01` táblára).

```text
+-------------------------------------------------------+

|  Új feladat létrehozása                           [X] |
|-------------------------------------------------------|
|  Cím * (kötelező, max. 120 karakter):                 |
|  [ Kanban tábla szűrés megvalósítása               ]  |
|                                                       |
|  Leírás (opcionális):                                 |
|  [ Lehessen szűrni a feladatokat felelős alapján.  ]  |
|                                                       |
|  Prioritás *: [ HIGH v ]    Határidő: [ 2026-04-15 ]  |
|  Felelős:     [ Gyöngyösi Renáta (ID: 2) v ]          |
|-------------------------------------------------------|
|                                [ Mégse ]   [ Mentés ] |
+-------------------------------------------------------+
```

---

### WF-03: Validation / Error Állapot (Hibás bemenet vagy 403 jogosultság)
- **Adatforrás:** `400 Bad Request` vagy `403 Forbidden` (`ProblemDetail`: `title`, `detail`)
- **Feedback üzenetek:**
    - Üres cím esetén piros szegély a mező körül és inline hibaüzenet (*„A feladat címe kötelező, és nem lehet üres.”*).
    - Jogosultsági hiba (`403`) esetén piros figyelmeztető sáv az űrlap tetején.
    - A felhasználó által korábban beírt többi adat (leírás, prioritás, határidő) **nem vész el**.
- **Cancel / Back:** `[Mégse]` gomb visszavisz a táblára; `[Mentés]` gomb javítás után újra próbálkozik.

```text
+-------------------------------------------------------+

|  Új feladat létrehozása                           [X] |
|-------------------------------------------------------|
|  [!] Hiba: Érvénytelen feladatadatok (400)            |
|                                                       |
|  Cím * (kötelező):                                    |
|  [                                                 ]  |
|  ^ A feladat címe kötelező, és nem lehet üres.        |
|                                                       |
|  Leírás (opcionális):                                 |
|  [ Lehessen szűrni a feladatokat felelős alapján.  ]  |
|                                                       |
|  Prioritás *: [ HIGH v ]    Határidő: [ 2026-04-15 ]  |
|  Felelős:     [ Gyöngyösi Renáta (ID: 2) v ]          |
|-------------------------------------------------------|
|                                [ Mégse ]   [ Mentés ] |
+-------------------------------------------------------+
```

---

## 3. Mobile-Layout Megjegyzés (Keskeny nézet / < 768px)
- **Kanban oszlopok (`WF-01`):** Keskeny képernyőn a 4 oszlop nem egymás mellett zsugorodik össze, hanem **vízszintesen görgethető (horizontal scroll / swipe)** sávként jelenik meg (egyszerre 1–1,2 oszlop látszik teljes szélességben), vagy a fejlécben lévő fülválasztóval (*To Do | In Progress | Review | Done*) váltható. A `+ Új feladat` gomb a képernyő alján rögzített (sticky) gombként marad elérhető.
- **Create Task űrlap (`WF-02` / `WF-03`):** A modális ablak teljes képernyős nézetre (full-screen sheet) vált, az egymás melletti mezők (Prioritás, Határidő, Felelős) pedig **egymás alá (1 oszlopos elrendezésbe)** törnek a könnyebb érintéses kitöltés érdekében.
