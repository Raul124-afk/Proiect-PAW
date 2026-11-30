# Securitate — resursă × rol

Roluri: `ROLE_ADMIN`, `ROLE_MEDIC`, `ROLE_PATIENT`. Înregistrarea publică creează exclusiv un cont de pacient și fișa lui nerepartizată. Doar administratorul poate crea sau schimba rolurile și repartiza fișele.

## Matricea permisiunilor

„Proprii” înseamnă pacienții repartizați medicului, respectiv fișa legată de contul pacientului. Restricțiile sunt aplicate pe server și la accesarea directă a ID-urilor.

| Resursă / operație | Anonim | Pacient | Medic | Administrator |
| --- | --- | --- | --- | --- |
| Login, înregistrare, token CSRF, fișiere statice | Da | Da | Da | Da |
| Dashboard și paginile de lucru ale personalului | Nu | Nu | Proprii | Toate |
| Lista pacienților, măsurători și alerte prin API | Nu | Numai propriile date | Proprii | Toate |
| Fișa și datele unui pacient prin API | Nu | Propria fișă | Proprii | Toate |
| Creare / editare / arhivare fișă | Nu | Nu | Proprii | Toate |
| Asociere cont și repartizare alt medic | Nu | Nu | Nu | Da |
| Înregistrare măsurători, observații, configurare praguri | Nu | Nu | Proprii, fișe active | Toate, fișe active |
| Citire medicație și instrucțiuni | Nu | Proprii | Proprii | Toate |
| Creare / editare / suspendare / încheiere tratament | Nu | Nu | Proprii, fișe active | Toate, fișe active |
| Revizuire / închidere alerte | Nu | Nu | Proprii | Toate |
| Citire programări | Nu | Proprii | Proprii | Toate |
| Solicitare programare | Nu | Proprii | Proprii | Toate |
| Editare programare | Nu | Numai anulare, propria fișă | Proprii | Toate |
| CSV măsurători | Nu | Numai propriile date prin API | Proprii | Toate |
| WebSocket live | Nu | Nu | Proprii | Toate |
| Pornire simulator | Nu | Nu | Proprii, doar fișe demo | Doar fișe demo |
| Oprire simulator | Nu | Nu | Sesiunea inițiată de el | Orice sesiune |
| Administrarea utilizatorilor | Nu | Nu | Nu | Da |

Pagina `/cont` prezintă fișa pacientului. Paginile `/medicatie` și `/programari` sunt disponibile tuturor conturilor autentificate. Pacientul nu primește meniurile de personal. Un medic nu devine administrator prin modificarea datelor unui formular.

## Sesiune pentru browser

Spring Security autentifică formularul și setează un cookie `HttpOnly`, `SameSite=Strict`, cu sesiune de 30 de minute. Profilurile principal și demo au nume de cookie diferite. Thymeleaf transmite tokenul CSRF în pagină; Fetch îl trimite în antet la fiecare modificare. Loginul și logoutul folosesc, de asemenea, CSRF. API-ul web anonim răspunde cu 401, iar paginile protejate redirecționează la login.

`AccessService` recitește contul și rolul din baza de date pentru operațiile portalului. Dezactivarea sau schimbarea rolului blochează și o sesiune deja deschisă. Arhivarea păstrează istoricul și împiedică înregistrările noi. Medicația verifică atât rolul prin `@PreAuthorize`, cât și accesul la pacient și versiunea contului în serviciu.

## JWT pentru clienți API

`POST /api/auth/login` emite un JWT HS256 valabil o oră. Clientul îl trimite explicit prin `Authorization: Bearer ...`. Lanțul `/api/**` este stateless și nu folosește cookie-ul pentru autentificare, de aceea CSRF este dezactivat exclusiv pentru acest lanț. `/api/vitals/**` cere medic sau administrator și verifică accesul curent la pacient. `/api/auth/eu` afișează identitatea și rolurile din token; nu trebuie folosit pentru a decide permisiuni actuale asupra datelor.

Logoutul web invalidează sesiunea, dar nu revocă un JWT emis anterior. Tokenul expiră după o oră; dezactivarea/rolul curent sunt verificate la operațiile asupra măsurătorilor. Dacă `JWT_SECRET` nu este configurat, cheia este temporară și se schimbă la repornire. Pentru o instanță cu tokenuri stabile se configurează un secret de minimum 32 de octeți în mediu.

## Parole, expunere și WebSocket

Parolele sunt salvate ca hash BCrypt, cu suport pentru hash-urile vechi fără prefix. Listele și DTO-urile nu expun hash-uri. Numai conturile demonstrative și parolele fictive de test sunt publice; conturile reale se configurează prin variabile de mediu. La servirea prin HTTPS se setează `server.servlet.session.cookie.secure=true`.

Conexiunea WebSocket este legată de sesiunea HTTP și verifică din nou contul și accesul la fiecare transmitere. Un medic nu primește datele altui medic. Logoutul, dezactivarea, schimbarea rolului și repartizarea pacientului sunt verificate și pentru conexiunile deja deschise.

Conținutul liber, inclusiv instrucțiunile tratamentului, este afișat cu escapare HTML. Exportul CSV neutralizează formulele și aplică aceleași limite de acces și filtre ca lista măsurătorilor.

## Dovezi automate

`MonitorizareMedicalaApplicationTests` verifică login, sesiuni, JWT, CSRF, validare și WebSocket. `PortalIntegrationTests` verifică separarea medicilor/pacienților, revocarea accesului, exportul, alertele, programările și medicația. Testele medicației includ citire neautorizată după ID, încercări de scriere ca pacient, CSRF lipsă, cont dezactivat, arhivare, repartizare și editări cu versiune depășită.
