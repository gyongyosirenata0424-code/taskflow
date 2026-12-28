# ADR-001: Moduláris Monolit architektúra választása a Mikroszolgáltatásokkal szemben

- **Státusz:** Elfogadva (Accepted)
- **Dátum:** 2026-03-15
- **Érintett driverek:** Csapatméret és időkeret, Megbízhatóság (NFR-03), Teljesítmény (NFR-01), Hordozhatóság (NFR-05)

## Kontextus
A TaskFlow egy kis csapat által, szűk féléves határidővel fejlesztett feladat- és Kanban-kezelő alkalmazás (legfeljebb 500 aktív feladattal és 20 egyidejű felhasználóval). El kell döntenünk, hogy a rendszert egyetlen telepíthető egységként (moduláris monolitként) vagy különálló mikroszolgáltatásokként valósítsuk meg.

## Opciók összehasonlítása (Trade-off táblázat)

| Szempont | Moduláris Monolit | Mikroszolgáltatások (Microservices) | TaskFlow-specifikus megjegyzés |
| :--- | :--- | :--- | :--- |
| **Team size (Csapatméret)** | Egy közös repó és kódbázis, alacsony koordinációs teher. | Szolgáltatásonként külön kód- és telepítési ciklus, magas kommunikációs igény. | Kis csapatméret mellett a mikroszolgáltatások szétapróznák a fejlesztési kapacitást a funkciók rovására. |
| **Deploy complexity (Telepítés)** | Egyetlen alkalmazáskonténer + egy adatbázis (`docker compose up`). | Szolgáltatásonként külön konténerek, API Gateway és hálózati útválasztás szükséges. | A 6. heti egyparancsos Docker indításhoz a monolit sokkal gyorsabban és kevesebb hibalehetőséggel üzembe helyezhető. |
| **Data consistency (Adatkonzisztencia)** | Egyszerű, helyi ACID adatbázis-tranzakciók a modulok között. | Elosztott tranzakciók vagy eseményvezérelt *eventual consistency* szükséges. | Egy feladat létrehozásakor vagy státuszváltásakor (NFR-03) azonnal konzisztens állapot kell a Kanban táblán. |
| **Scaling (Skálázhatóság)** | Csak a teljes alkalmazás skálázható együtt (vertikálisan vagy több példányban). | Az egyes modulok (pl. csak a keresés) egymástól függetlenül skálázhatók. | Az NFR-01 szerinti 20 egyidejű felhasználó és 500 feladat terhelését egyetlen példány is bőven kiszolgálja. |
| **Observability (Megfigyelhetőség)** | Egységes alkalmazásnapló (log) és könnyű hibakeresés egy folyamatban. | Elosztott nyomkövetés (distributed tracing) és központi loggyűjtés kell a hívási láncokhoz. | Fejlesztés és tesztelés közben a `docker compose logs app` paranccsal egyetlen helyen látjuk a teljes folyamatot. |

## Döntés és következtetés
Jelenleg a **Moduláris Monolit** architektúra illeszkedik sokkal jobban a TaskFlow projekthez, mert a kis csapatméret és a szűk határidő mellett ez teszi lehetővé a leggyorsabb funkciófejlesztést. A belső üzleti logikát (`Identity & Access`, `Projects`, `Tasks`, `Comments`) szigorú függőségi szabályokkal választjuk el egymástól, így a kód átlátható marad, miközben elkerüljük a hálózati késleltetéseket és az elosztott tranzakciók bonyolultságát. Emellett a teljes rendszer egyetlen alkalmazás- és egy adatbázis-konténerben futtatható, ami jelentősen leegyszerűsíti a tesztelést és a demózást.

## Újranyitási feltételek (Revisit Triggers)
A döntést akkor nyitjuk újra és mérlegeljük a mikroszolgáltatásokra való áttérést, ha:
1. Az aktív egyidejű felhasználók száma tartósan meghaladja a **500 főt**, és a feladatlista lekérdezései észrevehetően lassítják a többi modult.
2. Különálló, nagy erőforrás-igényű alrendszer (pl. valós idejű értesítési motor vagy külső webhook-feldolgozó) kerül be a scope-ba, amelyet függetlenül kell skálázni.
