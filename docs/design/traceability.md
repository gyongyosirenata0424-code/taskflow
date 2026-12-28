# TaskFlow — Követelmény-visszakövethetőség és Domain Elemzés (Traceability)

Ez a dokumentum a 2. heti magas prioritású User Story-kat bontja le domain elemekre, és összeköti őket a tervezési fázis (Adatmodell, API, UI) kimeneteivel.

## 1. Domain elemzés (Főnevek, Műveletek, Üzleti szabályok)

### FR-01: Új feladat (Issue) létrehozása (*Create a task*)
- **Főnevek (Entitások / Attribútumok):** Feladat (*Task*), Projekt (*Project*), Projektvezető (*User*), cím (*title*), leírás (*description*), prioritás (*priority*), határidő (*dueDate*), státusz (*status*).
- **Műveletek (Igék):** létrehoz (*create*), kitölt, validál, ment (*save*), megjelenít.
- **Üzleti szabályok:**
    - A feladat címe nem lehet üres (kötelező mező).
    - Minden újonnan létrehozott feladat alapértelmezett státusza `TO_DO`.
    - Csak a projekthez hozzáférő, megfelelő jogosultságú felhasználó hozhat létre feladatot.

### FR-02: Feladat státuszának módosítása (*Update task status*)
- **Főnevek:** Feladat (*Task*), Fejlesztő (*User*), státusz (*status*: `TO_DO`, `IN_PROGRESS`, `REVIEW`, `DONE`), befejezés időpontja (*completedAt*).
- **Műveletek:** módosít (*update*), áthelyez, ment, naplóz.
- **Üzleti szabályok:**
    - Csak érvényes státuszértékek vehetők fel.
    - Amikor a feladat `DONE` státuszba kerül, a rendszer rögzíti a lezárás időbélyegét.

### FR-03: Felelős hozzárendelése és szűrés (*Assign & Filter tasks*)
- **Főnevek:** Feladat (*Task*), Felelős (*Assignee / User*), Címke (*Label*).
- **Műveletek:** hozzárendel (*assign*), szűr (*filter*), lekérdez (*list*).
- **Üzleti szabályok:**
    - Felelősnek kizárólag az adott projekt csapattagja jelölhető ki.
    - A szűrés kombinálható (pl. felelős és státusz alapján egyszerre).

### FR-04: Feladat ellenőrzése és kommentelése (*Review & Comment*)
- **Főnevek:** Feladat (*Task*), Megjegyzés (*Comment*), Szerző (*Author / User*), létrehozás ideje (*createdAt*).
- **Műveletek:** kommentel (*add comment*), jóváhagy (*approve*), visszaküld javításra (*reject / rework*).
- **Üzleti szabályok:**
    - Üres szövegű megjegyzés nem menthető el.
    - Visszaküldés esetén a feladat státusza `REVIEW`-ból `IN_PROGRESS`-re vált vissza.

---

## 2. Traceability Matrix (Visszakövethetőségi táblázat)

| Story | Data (Adatmodell tábla/mező) | API (Végpont és metódus) | UI (Képernyő / Komponens) | Open questions (Nyitott kérdések) |
| :--- | :--- | :--- | :--- | :--- |
| **FR-01:** Új feladat létrehozása | `tasks` tábla (`id`, `project_id`, `title`, `description`, `priority`, `due_date`, `status`) | `POST /api/projects/{projectId}/tasks` | Kanban tábla + *"Új feladat"* modális űrlap (`WF-01`) | **Open question:** Legyen-e maximális karakterkorlát a feladat címére és leírására (pl. 120 vs. 255 karakter)? |
| **FR-02:** Feladat státuszának módosítása | `tasks.status`, `tasks.updated_at` | `PATCH /api/tasks/{taskId}/status` | Kanban oszlopok közötti váltás / státusz legördülő menü (`WF-01`) | **Open question:** Bármelyik oszlopból bármelyikbe húzható legyen a kártya, vagy tiltsuk a `TO_DO` $\rightarrow$ `DONE` közvetlen ugrást? |
| **FR-03:** Felelős hozzárendelése és szűrés | `tasks.assignee_id` (FK $\rightarrow$ `users.id`), `task_labels` | `GET /api/projects/{projectId}/tasks?assigneeId=...`, `PATCH /api/tasks/{taskId}` | Fejléc szűrősáv (*Assignee* és *Label* választó) (`WF-01`) | **Open question:** Egy feladathoz pontosan egy felelős tartozhat, vagy több csapattag is kijelölhető egyszerre? |
| **FR-04:** Feladat ellenőrzése és kommentelése | `comments` tábla (`id`, `task_id`, `author_id`, `content`, `created_at`) | `POST /api/tasks/{taskId}/comments`, `GET /api/tasks/{taskId}/comments` | Feladat részletező oldal / panel megjegyzés mezővel (`WF-02`) | **Open question:** Szerkesztheti vagy törölheti-e a szerző a már elküldött kommentjét utólag? |
