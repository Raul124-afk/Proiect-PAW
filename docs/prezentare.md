# Scenariu de prezentare

Durată orientativă: 7–10 minute. Folosește profilul demo și datele fictive, la `http://localhost:18080`. Pregătește două ferestre private sau browsere diferite pentru conturi simultane.

1. **Structura în IntelliJ.** Arată `backend/` și `frontend/`, POM-ul și configurația DEMO. Explică faptul că sunt directoare distincte, dar se livrează într-o singură aplicație Spring Boot. Frontend: Thymeleaf, HTML5, CSS3, JavaScript, Fetch, WebSocket și SVG.
2. **Autentificare și roluri.** Intră ca `medic`. Arată dashboardul și lista pacienților repartizați. Intră separat ca `pacient_demo`: sunt disponibile propria fișă, medicația și programările. Arată tabelul din `docs/securitate.md`.
3. **Fișa pacientului.** Deschide Ana Ionescu, explică datele de contact, valorile recente, graficul și istoricul paginat. Schimbă indicatorul și intervalul. Adaugă o observație fictivă.
4. **Medicație.** Arată tratamentul demonstrativ, apoi creează o înregistrare fictivă cu doză, frecvență, instrucțiuni și perioadă. Verifică afișarea din contul pacientului. Editează starea în Suspendată și apoi Încheiată; înregistrarea rămâne în listă și poate fi filtrată. Încearcă o dată finală înaintea începerii pentru a demonstra validarea.
5. **Timp real.** În Simulator selectează o fișă demonstrativă și scenariul Variabil. În a doua fereastră de medic deschide fișa aceleiași persoane. Urmărește valorile, graficul și alertele, apoi oprește simularea. Explică faptul că sunt date fictive persistate prin același flux ca măsurătorile manuale.
6. **Programări și administrare.** Creează o programare viitoare, apoi încearcă o suprapunere. Ca `admin_demo`, arată rolurile, starea conturilor și repartizarea medicului. Nu afișa date reale sau parole personale.
7. **Baza de date și teste.** Arată diagrama din `docs/model-date.md`, V1–V3 și `ddl-auto=validate`. Explică diferența dintre o bază goală și baseline-ul explicit al uneia existente. Rulează `./mvnw test` sau arată raportul ultimei rulări complete.
8. **Predare.** Arată PR-ul, descrierea schimbării, verificările și declarația AI. Merge-ul se face după verificarea cadrului didactic, conform materialelor cursului.

## Explicații de pregătit

- De ce injecție prin constructor: Spring furnizează dependențele și permite izolarea componentelor.
- Controller versus service versus repository: HTTP, reguli/tranzacții, acces la date.
- De ce Flyway și `validate`: schema are istoric și este verificată, fără schimbări Hibernate implicite.
- Cum sunt legate entitățile: chei străine, relații 1–N și asocierea opțională fișă–cont.
- Sesiune versus JWT: cookie și CSRF în browser; Bearer explicit, stateless, pentru API.
- De ce ascunderea meniului nu este suficientă: orice ID și operație sunt verificate și pe server.
- Cum ajunge o măsurătoare în grafic și de ce un medic nu primește datele altui medic.
- Cum previn `version` și blocarea pe medic pierderea unei editări, respectiv suprapunerea programărilor.
- Ce face simulatorul și ce date rămân în bază după oprire.
- Ce a fost generat cu AI și cum au fost verificate schimbările.

Această aplicație prezintă o evidență educațională. Nu include integrare cu senzori reali, notificări SMS/email, prescriere automată, audit complet al versiunilor tratamentelor sau infrastructură de producție cu mai multe instanțe.
