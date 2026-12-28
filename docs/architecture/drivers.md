# TaskFlow — Architecture Drivers (Architektúra-meghatározó tényezők)

Az alábbi 5 kulcsfontosságú követelmény és megszorítás (driver) határozza meg a TaskFlow rendszer felépítését:

1. **Biztonság (Security — NFR-02):**
    - *Architekturális kérdés:* Hogyan válasszuk el a hitelesítési és jogosultságkezelési logikát az üzleti rétegtől úgy, hogy a jelszavak kizárólag erős hash formátumban tárolódjanak, és az érzékeny kulcsok ne kerüljenek a kódba?

2. **Teljesítmény és válaszidő (Performance — NFR-01):**
    - *Architekturális kérdés:* Milyen adatbázis-lekérdezési és indexelési stratégiát alkalmazzunk, hogy a Kanban tábla és a szűrések 500 aktív feladat és 20 egyidejű felhasználó mellett is 1,5 másodpercen belül betöltődjenek?

3. **Megbízhatóság és adatintegritás (Reliability — NFR-03):**
    - *Architekturális kérdés:* Hogyan biztosítsuk tranzakciókezeléssel a státuszváltások és módosítások atomicitását, hogy párhuzamos szerkesztés vagy hálózati hiba esetén se sérüljenek vagy vesszenek el adatok?

4. **Hordozhatóság és telepíthetőség (Portability — NFR-03 / NFR-05):**
    - *Architekturális kérdés:* Hogyan csomagoljuk be az alkalmazást és az adatbázist konténerekbe úgy, hogy egyetlen paranccsal, bármilyen fejlesztői operációs rendszeren azonos módon elindítható legyen?

5. **Csapatméret és fejlesztési időkeret (Team size / Time constraint):**
    - *Architekturális kérdés:* Milyen egyszerű, moduláris felépítést válasszunk, amely kis csapatméret és szűk határidő mellett is gyorsan fejleszthető, könnyen tesztelhető, és nem jár a mikroszolgáltatások üzemeltetési terhével?
