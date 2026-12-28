# TaskFlow — Relációs Adatmodell és Normalizációs Elemzés

![TaskFlow ERD](./erd.png)

*(Szerkeszthető forrásfájl: [erd.mmd](./erd.mmd))*

## 1. Kapcsolatok és N:M felbontás
- A **Users** és **Projects** közötti sok-a-sokhoz (`N:M`) kapcsolatot a **`MEMBERSHIPS`** kapcsolótábla bontja fel két `1:N` kapcsolatra, és itt tároljuk a felhasználó projekt-szintű szerepkörét (`role`) is.
- Egy projekthez több feladat (`TASKS`, `1:N`), egy feladathoz pedig több megjegyzés (`COMMENTS`, `1:N`) tartozhat.
- Egy feladatnak opcionálisan lehet egy felelőse (`assignee_id` $\rightarrow$ `USERS.id`, `0..1:N`).

---

## 2. Integritási kényszerek (Constraints) és Törlési Policy

1. **NOT NULL kényszerek:** A kulcsfontosságú üzleti mezők (`USERS.email`, `USERS.password_hash`, `PROJECTS.name`, `TASKS.title`, `TASKS.status`, `COMMENTS.content`) nem vehetnek fel `NULL` értéket.
2. **UNIQUE kényszerek:**
    - `USERS.email`: Egy e-mail címmel csak egy felhasználói fiók regisztrálható.
    - `MEMBERSHIPS(user_id, project_id)`: Összetett egyediségi kényszer biztosítja, hogy egy felhasználó ne lehessen kétszer tagja ugyanannak a projektnek.
3. **FOREIGN KEY (Idegen kulcs) kényszerek:** Minden hivatkozás (`project_id`, `user_id`, `assignee_id`, `author_id`, `task_id`) valós, létező szülőrekordra mutat.
4. **CHECK / Domain kényszerek:**
    - `MEMBERSHIPS.role IN ('ADMIN', 'MEMBER')`
    - `TASKS.status IN ('TO_DO', 'IN_PROGRESS', 'REVIEW', 'DONE')`
    - `TASKS.priority IN ('LOW', 'MEDIUM', 'HIGH')`
5. **Törlési szabályok (Delete Policy):**
    - `PROJECTS` $\rightarrow$ `TASKS` és `MEMBERSHIPS`: **`ON DELETE CASCADE`** (projekt törlésekor a hozzá tartozó feladatok és tagságok is törlődnek).
    - `TASKS` $\rightarrow$ `COMMENTS`: **`ON DELETE CASCADE`** (feladat törlésekor a hozzászólásai is törlődnek).
    - `USERS` $\rightarrow$ `TASKS.assignee_id`: **`ON DELETE SET NULL`** (ha egy felhasználót törölnek a rendszerből, a feladatai nem vesznek el, csak felelős nélkül maradnak).
    - `USERS` $\rightarrow$ `PROJECTS.created_by`: **`ON DELETE RESTRICT`** (projekt-létrehozó nem törölhető, amíg a projekt létezik vagy nincs átadva).

---

## 3. Normalizációs ellenőrzés (1NF – 3NF)

- **1. Normálforma (1NF) — Atomi értékek:** Minden tábla minden oszlopa oszthatatlan (atomi) értéket tartalmaz; nincsenek vesszővel elválasztott listák vagy többértékű mezők (a felhasználó–projekt hozzárendelés külön `MEMBERSHIPS` sorokban szerepel).
- **2. Normálforma (2NF) — Teljes funkcionális függés:** Minden tábla egyetlen mesterséges elsődleges kulccsal (`id`) rendelkezik, így nincs részleges kulcsfüggés.
- **3. Normálforma (3NF) — Tranzitív függések kizárása:** A nem-kulcs attribútumok kizárólag a saját táblájuk elsődleges kulcsától függenek. Például a `TASKS` tábla nem tárolja redundánsan a felelős nevét vagy e-mail címét (csak az `assignee_id` idegen kulcsot), így elkerüljük a frissítési anomáliákat.
