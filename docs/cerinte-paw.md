# Verificarea cerințelor PAW

Comparație realizată pe baza materialelor publice disponibile la 30 noiembrie 2026, indicate de [pagina laboratorului PAW](https://cti.ubm.ro/paw_lab/). Lista temelor publicată acolo poartă numele [ListaProiecte2024.pdf](https://cti.ubm.ro/paw_lab/files/ListaProiecte2024.pdf). Nu este o garanție că acestea sunt singurele cerințe ale unei grupe sau ale unei evaluări curente.

## Tema: aplicație pentru monitorizare medicală

| Cerință publicată | Implementare | Dovezi |
| --- | --- | --- |
| Monitorizarea pacientului | Fișe individuale, măsurători, observații și alerte | `Patient`, `VitalSign`, `PortalService`; teste de izolare a pacienților |
| Informații despre medicație | Medicament, doză, frecvență, instrucțiuni, perioadă și stare; citire de către pacient | `Medication`, `MedicationService`, `/medicatie`; cinci teste de medicație |
| Monitorizare în timp real prin grafic | Grafice SVG, WebSocket, simulator limitat la date demo | `VitalsBroadcaster`, `SimulationService`, `portal.js`; teste WebSocket și simulator |
| Integrare Spring Boot | Backend Java 21 / Spring Boot | POM Maven, clasa de pornire |
| Frontend la alegere | Thymeleaf + HTML/CSS/JavaScript | `frontend/`; README frontend |
| Bază de date relațională | PostgreSQL; H2 pentru demo/teste | Configurații, `compose.yaml`, migrări |
| JPA | Opt entități și repository-uri; relații `ManyToOne` la medicație | `model/`, `repository/` |
| Dependency Injection | Injecție prin constructor în servicii și controllere | Constructorii componentelor Spring |
| WebRTC sau WebSocket | WebSocket autentificat, cu filtrare pe pacient | `WebSocketConfig`, `VitalsBroadcaster` |
| Securitate prin sesiune sau JWT | Sesiune + CSRF pentru portal și JWT pentru API-ul măsurătorilor | `SecurityConfig`, `AccessService`, teste de securitate |

Thymeleaf este una dintre opțiunile permise explicit în lista temelor. [Laboratorul 5](https://cti.ubm.ro/paw_lab/files/Laborator5_PAW.pdf) folosește React ca exercițiu; lista generală nu îl impune tuturor proiectelor. Exemplele despre produse, licitații și timer din lista publică nu sunt funcționalități ale temei medicale.

## Cerințe ale etapelor

| Material | Cerință | Livrabil |
| --- | --- | --- |
| [Laboratorul 2](https://cti.ubm.ro/paw_lab/files/Laborator2_PAW.pdf), P2 | Model de date, relații și schema SQL inițială | [Model de date](model-date.md), V1–V3 în `backend/src/main/resources/db/migration/` |
| [Laboratorul 4](https://cti.ubm.ro/paw_lab/files/Laborator4_PAW.pdf), P4 | Alegere sesiune/JWT, roluri, tabel resursă × rol | [Securitate](securitate.md) |
| [Laboratorul 1](https://cti.ubm.ro/paw_lab/files/Laborator1_PAW.pdf) | Branch, Pull Request, descriere, verificare înainte de merge și declararea AI | Branch-ul de finalizare, PR-ul aferent și [Contribuția AI](contributie-ai.md) |
| Lista temelor | Documentație și prezentare | [Index documentație](README.md), [scenariu de prezentare](prezentare.md) |

Etapele inițiale ale acestui repository au fost publicate direct pe `main` înainte de această comparație. PR-ul de finalizare prezintă schimbările ulterioare; nu înlocuiește retroactiv PR-uri de etapă inexistente și nu rescrie istoricul. Acceptarea predărilor anterioare și evaluarea explicațiilor aparțin cadrului didactic. Profesorul trebuie adăugat ca reviewer folosind contul său GitHub cunoscut.

## Verificare

Comandă reproductibilă: `./mvnw package`, JDK 21. Suitele includ 30 de teste: 13 pentru aplicația inițială, 13 pentru portal (inclusiv cinci pentru medicație) și patru pentru migrări. Rezultatele unei rulări sunt în `backend/target/surefire-reports/`; acestea sunt generate și nu se salvează în Git.

Acoperirea tehnică și testele nu înlocuiesc susținerea. Înainte de predare, studentul trebuie să poată explica modelul de date, injecția dependențelor, securitatea, fluxul live și codul realizat cu AI.
