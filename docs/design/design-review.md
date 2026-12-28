# TaskFlow — Tervezési Review (Inkonzisztencia, Security és Accessibility ellenőrzés)

## 1. End-to-End Traceability ellenőrzés: *Create a task (`FR-01`)*

Végigkövettük az **FR-01** történetet a teljes tervezési láncon (*Acceptance Criteria → ERD → OpenAPI → Wireframe*):

| Mező / Szabály | 2. hét (AC) | 4. hét (ERD: `TASKS`) | 4. hét (OpenAPI: `CreateTaskRequest` / `TaskResponse`) | 4. hét (Wireframe: `WF-02`) | Státusz |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Cím** | Kötelező, nem üres | `title` (`NOT NULL`) | `title` (`required`, `minLength: 1`, `maxLength: 120`) | `Cím *` (kötelező, max. 120) | ✅ Konzisztens |
| **Leírás** | Opcionális | `description` (`NULL` engedett) | `description` (opcionális, `maxLength: 2000`) | `Leírás (opcionális)` | ✅ Konzisztens |
| **Prioritás** | Kötelező | `priority` (`NOT NULL`, `LOW/MEDIUM/HIGH`) | `priority` (`required`, enum) | `Prioritás *` (`HIGH`) | ✅ Konzisztens |
| **Státusz** | Kezdőérték: `To Do` | `status` (`NOT NULL`, `TO_DO/...`) | `TaskResponse.status` (`TO_DO`) | `TO DO` oszlopba kerül | ✅ Konzisztens |
| **Felelős** | Opcionális | `assignee_id` (`NULL -> USERS.id`) | `assigneeId` (`nullable: true`) | `Felelős` választó | ⚠️ *Lásd Review #1* |
| **Határidő** | Opcionális | `due_date` (`NULL` engedett) | `dueDate` (`format: date`, `nullable: true`) | `Határidő` dátumválasztó | ✅ Konzisztens |

---

## 2. Object-Level Authorization (BOLA / IDOR) ellenőrzés

Minden ID-val címzett végpontnál ellenőrizni kell, hogy a bejelentkezett felhasználó valóban jogosult-e az adott erőforráshoz:
- **`POST /projects/{projectId}/tasks` & `GET /projects/{projectId}/tasks`:** Nem elég ellenőrizni, hogy a felhasználó be van-e jelentkezve — szerveroldalon ellenőrizni kell a `MEMBERSHIPS` táblában, hogy van-e aktív tagsága a `{projectId}` projekthez (`POST` esetén kifejezetten `ADMIN` szerepkörrel).
- **`PATCH /tasks/{taskId}/status` & `DELETE /tasks/{taskId}`:** A `{taskId}` alapján előbb le kell kérdezni a feladat `project_id` értékét, majd ellenőrizni, hogy a kérő felhasználó tagja-e (vagy `ADMIN`-ja-e) annak a projektnek, amelyhez a feladat tartozik.
- **`POST /tasks/{taskId}/comments`:** Ellenőrizni kell, hogy a hozzászóló tagja-e a `{taskId}` feladat projektjének (különben más projekt feladatára is tudna kommentelni ID találgatással).

---

## 3. UI Állapotok és Accessibility (Akadálymentesség) Review

### UI Állapotok lefedettsége (6-ból 5 tervezve)
- **Validation Error (`WF-03`):** ✅ Megtervezve (`400 Bad Request` inline üzenettel és adatmegőrzéssel).
- **Forbidden (`WF-01` / `WF-03`):** ✅ Megtervezve (`+ Új feladat` rejtése/tiltása `MEMBER` esetén, illetve `403` hibaüzenet).
- **Success (`WF-01`):** ✅ Megtervezve (zöld toast értesítés és kártya megjelenése).
- **Loading & Empty állapotok:** ⚠️ *Hiányzott a wireframe-ekből — lásd Review #3.*

### Accessibility (WCAG) ellenőrzés
- **Label és fókuszsorrend:** Minden beviteli mezőhöz (`Cím`, `Leírás`, `Prioritás`, `Határidő`, `Felelős`) explicit `<label for="...">` tartozik; a modális ablak megnyitásakor a fókusz automatikusan a `Cím` mezőre ugrik, és `Tab` billentyűvel logikus sorrendben halad a `Mentés` gombig (`Esc` zárja az ablakot).
- **Nem csak színnel közölt jelentés:** A hibákat nemcsak piros kerettel, hanem `[!]` ikonnal és szöveges hibaüzenettel (`aria-live="polite"`) is jelezzük; a prioritásokat szöveges címke (`[HIGH]`, `[MED]`, `[LOW]`) mutatja.
- **Mobil célméret (Touch target):** Keskeny nézetben minden gomb és űrlapmező legalább **44×44 px** érintési felületet kap.

---

## 4. Konkrét Review-megjegyzések és Javítások (Implementáció előtt)

1. **Review #1 (Inkonzisztencia — `assigneeId` tagsági validáció az OpenAPI-ban):**
    - *Probléma:* A `domain-model.md` kimondja, hogy `assigneeId` csak a projekt aktív tagja lehet, de az `openapi.yaml` `400`-as példája csak az üres címet említi.
    - *Javítás / Döntés:* Az implementáció során a `POST /projects/{projectId}/tasks` végpontnak `400 Bad Request` hibát kell visszaadnia akkor is, ha a megadott `assigneeId` nem tagja a `{projectId}` projektnek.
2. **Review #2 (Security — Hibaválasz információszivárgás):**
    - *Probléma:* Ha egy nem létező `projectId`-ra `404`-et, egy létező idegen `projectId`-ra pedig `403`-at adunk vissza, egy támadó végigpróbálhatja, milyen projekt ID-k léteznek.
    - *Open Question:* A projekthez nem tartozó felhasználóknak `403 Forbidden` helyett egységesen `404 Not Found` választ adjunk-e a projekt létezésének elfedésére? *(Rögzítve implementáció előtti döntésre.)*
3. **Review #3 (UI hiányosság — Empty és Loading állapotok pótlása):**
    - *Probléma:* A `WF-01` wireframe csak feltöltött kártyákat mutat, de nincs megtervezve, mit lát a felhasználó új, üres projektnél vagy lassú hálózatnál.
    - *Javítás:* **Empty state** esetén a tábla közepén *"Még nincsenek feladatok ebben a projektben — hozd létre az elsőt!"* üzenet és CTA gomb jelenik meg; **Loading state** esetén pedig szürke helyőrző kártyák (*skeleton*) láthatók az API válasz megérkezéséig.
4. **Review #4 (Traceability nyitott kérdés lezárása — Státuszugrás):**
    - *Döntés:* A `traceability.md`-ben szereplő nyitott kérdést lezárjuk a `domain-model.md` szabálya alapján: a `TO_DO` $\rightarrow$ `DONE` közvetlen ugrás tiltott, az API `400 Bad Request` hibát dob rá.
