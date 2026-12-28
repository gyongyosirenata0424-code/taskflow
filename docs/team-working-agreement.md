# Team Working Agreement — TaskFlow

## 1. Kommunikáció és munkarend
- **Elsődleges csatorna:** MS Teams  (napi egyeztetések és gyors kérdések).
- **Válaszidő:** Munkanapokon legfeljebb 24 órán belül reagálunk az üzenetekre.
- **Megbeszélések:** Heti egy közös státuszegyeztetés a feladatok kiosztásához.

## 2. Git és Branching stratégia
- A `main` ág mindig működőképes, tiszta állapotban van — **közvetlenül a `main` ágra pusholni tilos!**
- Minden feladat egy GitHub Issue-ból induló saját branchen készül:
    - `docs/<issue-szam>-<rovid-leiras>` (dokumentáció)
    - `feature/<issue-szam>-<rovid-leiras>` (új funkció)
    - `fix/<issue-szam>-<rovid-leiras>` (hibajavítás)
    - `test/<issue-szam>-<rovid-leiras>` (tesztek)

## 3. Commit és Pull Request (PR) szabályok
- **Commit üzenetek:** Rövid, beszédes formátum (pl. `docs: team working agreement hozzaadasa`, `feat: ...`, `fix: ...`).
- **Pull Request:** Minden PR leírásában hivatkozunk a lezárandó feladatra (`Closes #<issue-szam>`).
- **Code Review:** Saját PR-t senki nem mergelhet jóváhagyás nélkül — legalább 1 csapattag `Approve`-ja szükséges.

## 4. Definition of Done (Kész definíció)
Egy feladat akkor tekinthető késznek, ha:
1. A kód/dokumentáció elkészült és megfelel az elfogadási kritériumoknak.
2. Az egységtesztek és a fordítás hiba nélkül lefutnak.
3. A Pull Request jóváhagyásra (`Approve`) került és beolvadt a `main` ágba.
