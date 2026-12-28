# ADR-001: Moduláris Monolit architektúra választása a Mikroszolgáltatásokkal szemben

- **Title:** Moduláris Monolit architektúra alkalmazása a TaskFlow rendszerben
- **Status:** Proposed *(csapat-review után Accepted)*
- **Date:** 2026-03-15

## Context
A TaskFlow egy kis csapat által, szűk féléves határidővel fejlesztett feladat- és Kanban-kezelő webalkalmazás (legfeljebb 500 aktív feladattal és 20 egyidejű felhasználóval). A döntést az alábbi architektúra-meghatározó tényezők (drivers) vezérlik:
- **Csapatméret és fejlesztési időkeret:** Gyors, alacsony koordinációs terhű fejlesztésre van szükségünk.
- **Megbízhatóság és adatintegritás (NFR-03):** A feladatok létrehozása és státuszváltása során azonnali, tranzakcionális adatkonzisztenciát kell garantálnunk.
- **Hordozhatóság (NFR-05):** A rendszert egyetlen paranccsal (`docker compose up`) kell tudnunk elindítani.

## Considered Options

### 1. Opció: Moduláris Monolit (Választott)
Egyetlen telepíthető alkalmazás és egy közös relációs adatbázis, ahol az üzleti funkciók (`Identity & Access`, `Projects`, `Tasks`, `Comments`) belső modulokra és szigorú függőségi szabályokra vannak bontva.

### 2. Opció: Mikroszolgáltatások (Microservices)
Minden üzleti modul különálló szolgáltatásként, saját adatbázissal és hálózati REST API kommunikációval fut, egy API Gateway mögött.

### Összehasonlítás (Trade-offs)

| Szempont | Moduláris Monolit | Mikroszolgáltatások | TaskFlow-specifikus megjegyzés |
| :--- | :--- | :--- | :--- |
| **Team size** | Alacsony koordinációs igény, egy közös repó. | Szolgáltatásonként külön repó/pipeline és magas egyeztetési teher. | Kis csapatméret mellett a mikroszolgáltatások elvennék az időt az üzleti funkcióktól. |
| **Deploy complexity** | Egyetlen alkalmazás- és adatbázis-konténer. | Több konténer, API Gateway és szolgáltatás-felfedezés szükséges. | A 6. heti egyparancsos Docker indításhoz a monolit sokkal stabilabb. |
| **Data consistency** | Egyszerű helyi ACID tranzakciók. | Elosztott tranzakciók (*eventual consistency*) kellenek. | A Kanban táblán azonnali, konzisztens státuszváltásra van szükség (NFR-03). |
| **Scaling** | Csak a teljes alkalmazás skálázható együtt. | Modulonként független skálázhatóság. | Az NFR-01 szerinti 20 egyidejű felhasználót egyetlen példány is kiszolgálja. |
| **Observability** | Egységes alkalmazásnapló (log) és egyszerű hibakeresés. | Elosztott nyomkövetés (distributed tracing) és központi loggyűjtés kell. | Fejlesztéskor a `docker compose logs app` egy helyen mutatja a teljes futást. |

## Decision
A **Moduláris Monolit** architektúrát választjuk. Az alkalmazás egyetlen futtatható egységként épül fel, de a belső üzleti logikát jól elkülönített modulokba (`Identity & Access`, `Projects`, `Tasks`, `Comments`) szervezzük, amelyek kizárólag definiált belső interfészeken keresztül kommunikálnak egymással.

## Consequences

### Pozitív következmények
- **Gyorsabb fejlesztés és egyszerűbb tesztelés:** Nincs hálózati késleltetés a modulok között, az egység- és integrációs tesztek egyetlen környezetben gyorsan futtathatók.
- **Egyszerű üzemeltetés és adatkonzisztencia:** Egyetlen `docker-compose.yml` fájllal indítható a teljes rendszer, és a helyi ACID adatbázis-tranzakciók garantálják az adatok épségét.

### Negatív következmények
- **Csak egyben skálázható és telepíthető:** Ha a jövőben csak egyetlen modul (pl. a keresés) terhelése nő meg, az egész alkalmazást újra kell telepíteni vagy több példányban futtatni.
- **Fegyelmet igényel a modulhatárok megtartása:** Mivel minden modul egy kódbázisban van, Code Review során szigorúan ellenőrizni kell, hogy ne alakuljanak ki tiltott, közvetlen keresztfüggőségek.

## Revisit Triggers & Links
- **Újranyitási feltétel (Revisit Trigger):** A döntést újranyitjuk, ha az aktív egyidejű felhasználók száma meghaladja a **500 főt**, vagy ha olyan erőforrás-igényes alrendszer (pl. valós idejű értesítési motor) kerül be a scope-ba, amelyet függetlenül kell skálázni.
- **Kapcsolódó dokumentumok és diagramok:**
    - [Architecture Drivers](../drivers.md)
    - [C4 Container Diagram](../container.png)
    - [Komponens- és Modulvázlat](../components.md)
