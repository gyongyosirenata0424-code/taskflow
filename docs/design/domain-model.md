# TaskFlow — Domain Modell és Entitáskészlet

## 1. Domainfogalmak szűrése (Entitás vs. Attribútum / Value Object)

A User Story-kban felmerülő jelölteket az alapján vizsgáltuk meg, hogy van-e önálló identitásuk és életciklusuk:

| Jelölt | Döntés | Indoklás |
| :--- | :--- | :--- |
| **User** | **Entitás** | Önálló azonosítóval és életciklussal rendelkezik, több projekthez és feladathoz kapcsolódhat. |
| **Project** | **Entitás** | Önálló munkatér, amely összefogja a csapattagokat és a feladatokat. |
| **Membership** | **Entitás (Kapcsoló)** | A `User` és `Project` közötti tagságot és projekt-szintű szerepkört írja le saját életciklusával. |
| **Task** | **Entitás** | A rendszer központi munkaeleme, amely állapotváltozásokon megy keresztül és felelőshöz rendelhető. |
| **Comment** | **Entitás** | Önálló időbélyeggel és szerzővel rendelkező bejegyzés egy feladaton belül (*FR-04*). |
| **Priority / Status / Role** | **Value Object (Enum)** | Nincs önálló identitásuk; kötött értékkészletű állapotjelzők a `Task` és `Membership` entitásokon. |
| **Tag / Label (Címke)** | **Kizárva (Törölve)** | *Indok:* Bár az FR-03 említi, külön `Label` és `TaskLabel` tábla bevezetése most feleslegesen bonyolítaná az MVP-t; később egyszerű szöveges listaként vagy külön körben pótolható. |
| **AuditLog / Notification** | **Kizárva (Törölve)** | *Indok:* „Mert lehetne” alapon merültek fel, de az értesítések Out-of-Scope-ban vannak, az alap naplózást pedig a `createdAt` és `updatedAt` mezők fedezik. |

---

## 2. Entitások, Kulcsattribútumok és Üzleti Invariánsok

*(Megjegyzés: Az attribútumok szándékosan adatbázis-független, logikai szinten szerepelnek.)*

### 1. `User` (Felhasználó)
- **Kulcsattribútumok:** `id` (azonosító), `email`, `fullName`, `passwordHash`, `createdAt`
- **Üzleti invariánsok:**
    - Az `email` címnek egyedinek és érvényes formátumúnak kell lennie a rendszerben.
    - A jelszó soha nem tárolható nyílt szövegként, kizárólag hash formában.

### 2. `Project` (Projekt)
- **Kulcsattribútumok:** `id` (azonosító), `name`, `description`, `createdBy` (hivatkozás `User`-re), `createdAt`
- **Üzleti invariánsok:**
    - A projekt neve (`name`) nem lehet üres.
    - Minden projektnek rendelkeznie kell legalább egy `ADMIN` szerepkörű taggal.

### 3. `Membership` (Projekttagság)
- **Kulcsattribútumok:** `id` (azonosító), `userId`, `projectId`, `role`, `joinedAt`
- **Üzleti invariánsok:**
    - Egy felhasználó ugyanabban a projektben legfeljebb egyszer szerepelhet (`(userId, projectId)` egyedi pár).

### 4. `Task` (Feladat)
- **Kulcsattribútumok:** `id` (azonosító), `projectId`, `title`, `description`, `status`, `priority`, `assigneeId` (opcionális `User`), `dueDate`, `createdAt`, `updatedAt`
- **Üzleti invariánsok:**
    - A feladat címe (`title`) kötelező, nem lehet üres vagy csak szóközökből álló szöveg.
    - Az `assigneeId` csak olyan felhasználóra mutathat, akinek van aktív `Membership` kapcsolata a feladat projektjéhez.

### 5. `Comment` (Megjegyzés)
- **Kulcsattribútumok:** `id` (azonosító), `taskId`, `authorId`, `content`, `createdAt`
- **Üzleti invariánsok:**
    - A megjegyzés szövege (`content`) nem lehet üres.
    - Csak olyan felhasználó írhat megjegyzést, aki tagja a feladatot tartalmazó projektnek.

---

## 3. Engedélyezett értékek és állapotátmenetek (`Role` és `Status`)

### `Membership.role` (Szerepkör)
- **Engedélyezett értékek:** `ADMIN` (Projektadminisztrátor), `MEMBER` (Projekt tag)
- **Változás szabálya:**
    - Projekt létrehozásakor a készítő automatikusan `ADMIN` szerepkört kap.
    - Szerepkört kizárólag egy másik `ADMIN` módosíthat; az utolsó `ADMIN` nem fokozható le `MEMBER`-ré, hogy a projekt ne maradjon gazda nélkül.

### `Task.status` (Feladat státusza)
- **Engedélyezett értékek:** `TO_DO`, `IN_PROGRESS`, `REVIEW`, `DONE`
- **Változás szabálya (Állapotgép):**
    - Új feladat létrehozásakor a kezdőérték mindig **`TO_DO`**.
    - Engedélyezett átmenetek:
        - `TO_DO` $\rightarrow$ `IN_PROGRESS` (a fejlesztő megkezdi a munkát)
        - `IN_PROGRESS` $\rightarrow$ `REVIEW` (elkészült, ellenőrzésre vár)
        - `REVIEW` $\rightarrow$ `DONE` (jóváhagyva és lezárva)
        - `REVIEW` $\rightarrow$ `IN_PROGRESS` (visszaküldve javításra az FR-04 alapján)
        - `DONE` $\rightarrow$ `IN_PROGRESS` (újranyitás hiba esetén)
    - A `TO_DO` $\rightarrow$ `DONE` közvetlen ugrás tiltott, hogy a feladat ne kerülhesse meg a munkafázist és az ellenőrzést.
