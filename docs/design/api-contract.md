# TaskFlow — REST API Szerződés (API Contract)

## 1. Publikus erőforrások (Resources)
A rendszer RESTful interfésze az alábbi fő erőforrásokra épül:
- **`/api/projects`** — Projektek kezelése
- **`/api/projects/{projectId}/members`** — Projektcsapat-tagságok (`Membership`) és szerepkörök kezelése
- **`/api/projects/{projectId}/tasks`** és **`/api/tasks/{taskId}`** — Feladatok életciklusának és státuszának kezelése
- **`/api/tasks/{taskId}/comments`** — Feladatokhoz tartozó visszajelzések kezelése

---

## 2. Endpoint Inventory Tábla

| Method | Path | Purpose (Cél) | Success | Auth (Jogosultság) | Story / Req |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **GET** | `/api/projects` | Bejelentkezett felhasználó projektjeinek listázása | `200 OK` | Bejelentkezett user | FR-01 (Alap) |
| **POST** | `/api/projects` | Új projekt létrehozása | `201 Created` | Bejelentkezett user | Domain / FR-01 |
| **GET** | `/api/projects/{projectId}/members` | Projekt tagjainak és szerepköreinek lekérdezése | `200 OK` | Projekt tag (`MEMBER`/`ADMIN`) | FR-03 |
| **POST** | `/api/projects/{projectId}/members` | Új tag felvétele a projektbe | `201 Created` | Projekt admin (`ADMIN`) | Domain / FR-03 |
| **GET** | `/api/projects/{projectId}/tasks` | Projekt feladatainak listázása (opcionális szűréssel) | `200 OK` | Projekt tag (`MEMBER`/`ADMIN`) | FR-03, NFR-01 |
| **POST** | `/api/projects/{projectId}/tasks` | Új feladat létrehozása a projektben | `201 Created` | Projekt admin (`ADMIN`) | FR-01 |
| **GET** | `/api/tasks/{taskId}` | Egy adott feladat részletes adatainak lekérdezése | `200 OK` | Projekt tag (`MEMBER`/`ADMIN`) | FR-01, FR-04 |
| **PATCH** | `/api/tasks/{taskId}/status` | Feladat Kanban státuszának módosítása (*domain művelet*) | `200 OK` | Projekt tag (`MEMBER`/`ADMIN`) | FR-02 |
| **PATCH** | `/api/tasks/{taskId}` | Feladat adatainak (cím, leírás, felelős, határidő) módosítása | `200 OK` | Projekt admin (`ADMIN`) | FR-01, FR-03 |
| **DELETE** | `/api/tasks/{taskId}` | Feladat törlése | `204 No Content` | Projekt admin (`ADMIN`) | FR-01 |
| **GET** | `/api/tasks/{taskId}/comments` | Feladathoz tartozó megjegyzések listázása | `200 OK` | Projekt tag (`MEMBER`/`ADMIN`) | FR-04 |
| **POST** | `/api/tasks/{taskId}/comments` | Új visszajelzés / megjegyzés írása a feladathoz | `201 Created` | Projekt tag (`MEMBER`/`ADMIN`) | FR-04 |

---

## 3. Listázás, szűrés és lapozás szabályai (Pagination / Filter / Sort)
A túlzott komplexitás elkerülése érdekében csak a valódi felhasználói igényekhez szükséges query paramétereket támogatjuk:
- **`GET /api/projects/{projectId}/tasks`:**
    - **Szűrés (`filter`):** `?assigneeId={userId}` (felelős szerinti szűrés — *FR-03*) és `?status={TO_DO|IN_PROGRESS|REVIEW|DONE}` (oszlop szerinti szűrés).
    - **Rendezés (`sort`):** Alapértelmezetten prioritás és létrehozási idő szerint rendezve (`?sort=priority,desc`), külön bonyolult rendezési paraméterek nélkül.
    - **Lapozás (`pagination`):** Az *NFR-01* szerint maximum 500 aktív feladatra tervezünk, ezért az MVP-ben alapértelmezett `?page=0&size=50` lapozást alkalmazunk, hogy a válaszidő 1,5 másodperc alatt maradjon.

---

## 4. Idempotencia és fő HTTP státuszkódok

### Idempotens műveletek
- **Idempotens (`GET`, `DELETE`, `PATCH /status`):**
    - A `GET` lekérdezések nem módosítanak állapotot, bármennyiszer ismételhetők ugyanazzal az eredménnyel.
    - A `PATCH /api/tasks/{taskId}/status` (pl. `{"status": "IN_PROGRESS"}`) célállapotot állít be, így többszöri elküldés esetén is ugyanazt a státuszt eredményezi.
    - A `DELETE /api/tasks/{taskId}` többszöri meghívása után is ugyanaz a rendszerállapot (az erőforrás már nem létezik).
- **Nem idempotens (`POST`):**
    - A `POST /api/projects/{projectId}/tasks` és a `POST /api/tasks/{taskId}/comments` minden sikeres hívásnál új erőforrást hoz létre új azonosítóval (`id`).

### Várható hibakódok
- **`400 Bad Request`:** Hibás bemeneti adat vagy megsértett üzleti szabály (pl. üres feladatcím, tiltott `TO_DO` $\rightarrow$ `DONE` státuszugrás).
- **`401 Unauthorized`:** Hiányzó vagy érvénytelen hitelesítési token.
- **`403 Forbidden`:** A felhasználó be van jelentkezve, de nincs jogosultsága a művelethez (pl. nem tagja a projektnek, vagy `MEMBER`-ként próbál feladatot törölni).
- **`404 Not Found`:** A megadott `projectId` vagy `taskId` nem létezik.
