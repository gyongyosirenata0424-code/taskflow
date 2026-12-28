# TaskFlow — Rendszerarchitektúra Áttekintés

Ez a mappa tartalmazza a **TaskFlow** alkalmazás 3. heti rendszertervezési dokumentációját, C4 / UML diagramjait és az architektúra-döntési rekordokat (ADR).

## Dokumentumok és Diagramok Indexe

### 1. Architektúra-meghatározó tényezők (Drivers)
- [Architecture Drivers (drivers.md)](drivers.md) — Az 5 fő minőségi és projekt-szintű követelmény, amelyek meghatározzák a rendszer felépítését.

### 2. C4 és Dinamikus Diagramok
- **System Context (C4 Level 1):**
    - Kép: [context.png](context.png)
    - Forrás: [context.mmd](context.mmd)
    - *Tartalom:* A TaskFlow rendszer határa, a két szerepkör (*Projekt tag*, *Projektadminisztrátor*) és a külső GitHub kapcsolat.
- **Container Diagram (C4 Level 2):**
    - Kép: [container.png](container.png)
    - Forrás: [container.mmd](container.mmd)
    - *Tartalom:* A rendszer belső felépítése (*Web UI*, *Application / API*, *Relational Database*) és a kommunikációs protokollok (*HTTPS/JSON*, *SQL/JDBC*).
- **Komponens- és Modulvázlat (C4 Level 3):**
    - Leírás: [components.md](components.md)
    - *Tartalom:* Az *Application / API* konténeren belüli 4 modul (*Identity & Access*, *Projects*, *Tasks*, *Comments*) felelősségei és függőségi szabályai.
- **Dinamikus nézet / Sequence Diagram:**
    - Kép: [dynamic-create-task.png](dynamic-create-task.png)
    - Forrás: [dynamic-create-task.mmd](dynamic-create-task.mmd)
    - *Tartalom:* Az új feladat létrehozásának (`Create a task`) folyamata, beleértve a jogosultság-ellenőrzést (*Happy Path* vs. *403 Forbidden*).

### 3. Architektúra Döntési Rekordok (ADR)
- [ADR-001: Moduláris Monolit architektúra választása](adr/0001-modular-monolith.md) — **Státusz:** *Accepted* (Összhangban a C4 Container és Komponens nézettel: egyetlen alkalmazáskonténer belső modulokra bontva).
