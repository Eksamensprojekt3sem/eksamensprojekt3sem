# API-dokumentation

Her står alle backendens endpoints, hvad de gør, og hvem der har adgang.

Adgangsreglerne er samlet ét sted i [`SecurityConfig`](../../src/main/java/dk/ek/eksamensprojekt/security/SecurityConfig.java). Opdatér både den og denne fil, når et endpoint tilføjes.

## Oversigt

| Metode | Sti | Hvad den gør | Adgang |
|--------|-----|--------------|--------|
| `POST` | `/api/register` | Opretter en konto som medlem eller forælder | Alle (offentlig) |
| `POST` | `/api/login` | Logger ind og starter en session | Alle (offentlig) |
| `POST` | `/api/logout` | Logger ud og afslutter sessionen | Alle (ingen rolle kræves) |
| `GET` | `/api/me` | Viser hvem der er logget ind | Alle der er logget ind |
| `GET` | `/api/members` | Lister medlemmer, evt. filtreret på navn | `INSTRUCTOR`, `ADMIN` |
| `GET` | `/api/members/{id}` | Henter ét medlem | Alle roller; `MEMBER` og `PARENT` kun egne |
| `GET` | `/api/members/mine` | Henter den indloggede brugers eget medlem | `MEMBER`, `PARENT`, `INSTRUCTOR`, `ADMIN` |
| `POST` | `/api/members/children` | Opretter et barn på forældrens konto (starter som 10. kyu) | `PARENT` |
| `GET` | `/api/members/children` | Lister forældrens børn sorteret efter navn | `PARENT`|
| `GET` | `/api/events` | Lister events i en måned, evt. filtreret | `MEMBER`, `PARENT`, `INSTRUCTOR`, `ADMIN` |
| `POST` | `/api/events` | Opretter et event | `INSTRUCTOR`, `ADMIN` |
| `POST` | `/api/events/{eventId}/registrations` | Tilmelder et medlem til et event | Alle roller; kun medlemmer på ens egen konto |
| `DELETE` | `/api/events/{eventId}/registrations/{memberId}` | Afmelder et medlem fra et event | Alle roller; kun medlemmer på ens egen konto |
| `GET` | `/api/events/{eventId}/participants` | Lister de tilmeldte til et event | `MEMBER`, `PARENT`, `INSTRUCTOR`, `ADMIN` |
| `GET` | `/api/events/{eventId}/my-registrations` | Viser, hvilke af ens egne medlemmer der er tilmeldt | `MEMBER`, `PARENT`, `INSTRUCTOR`, `ADMIN` |
| `GET` | `/api/events/{id}` | Henter ét event med holdets navn | `MEMBER`, `PARENT`, `INSTRUCTOR`, `ADMIN` |
| `GET` | `/api/members/{memberId}/gradings` | Henter et medlems gradueringshistorik | Alle roller; `MEMBER` og `PARENT` kun egne |
| `POST` | `/api/members/{memberId}/gradings` | Registrerer en graduering og opdaterer evt. bæltegraden | `INSTRUCTOR`, `ADMIN` |
| `GET` | `/api/teams` | Lister alle hold | Alle der er logget ind |
| `POST` | `/api/teams` | Opretter et hold | `ADMIN` |
| `GET` | `/api/teams/{id}` | Henter ét hold med elever og instruktører | `INSTRUCTOR`, `ADMIN` |
| `GET` | `/api/teams/unassigned-members` | Lister medlemmer, der ikke er på noget hold | `INSTRUCTOR`, `ADMIN` |
| `GET` | `/api/teams/{id}/available-members` | Lister medlemmer, der ikke er på holdet | `INSTRUCTOR`, `ADMIN` |
| `GET` | `/api/teams/{id}/instructor-candidates` | Lister instruktør-medlemmer, der ikke er på holdet | `ADMIN` |
| `POST` | `/api/teams/{id}/members` | Tilføjer en elev til holdet | `INSTRUCTOR`, `ADMIN` |
| `DELETE` | `/api/teams/{id}/members/{memberId}` | Fjerner en elev fra holdet | `INSTRUCTOR`, `ADMIN` |
| `POST` | `/api/teams/{id}/instructors` | Tilføjer en instruktør til holdet | `ADMIN` |
| `DELETE` | `/api/teams/{id}/instructors/{memberId}` | Fjerner en instruktør fra holdet | `ADMIN` |
| `GET` | `/api/checkin/events` | Lister dagens træninger til tabletten | `TABLET` |
| `GET` | `/api/checkin/events/{eventId}/members` | Lister deltagerne på et event (navnelisten) | `TABLET` |
| `POST` | `/api/checkin/events/{eventId}/members/{memberId}` | Tjekker et medlem ind på et event | `TABLET` |
| `GET` | `/actuator/health` | Sundhedstjek af backenden | Alle (offentlig) |
| `GET` | `/api/greetings` | Eksempelendpoint fra opsætningen | Ingen (blokeret, se nedenfor) |

Alt andet er lukket: **alle andre stier afvises som standard** (`denyAll`). Nye endpoints skal derfor altid have en regel i `SecurityConfig`.

## Roller

En konto har præcis én rolle.

| Rolle | Betydning | Hvordan man får den |
|-------|-----------|---------------------|
| `MEMBER` | Medlem af klubben | Opretter sig selv via `/api/register` |
| `PARENT` | Forælder, der senere kan tilknytte børn | Opretter sig selv via `/api/register` |
| `INSTRUCTOR` | Instruktør | Oprettes af systemet (testdata). Kan ikke oprette sig selv |
| `ADMIN` | Administrator | Oprettes af systemet (testdata). Kan ikke oprette sig selv |
| `TABLET` | Tabletten i klubben, som medlemmerne tjekker ind på | Oprettes af systemet (testdata). Kan ikke oprette sig selv |

Der er ikke et rollehierarki. `ADMIN` har kun adgang til det, reglerne nævner `ADMIN` for. `TABLET` er kun nævnt i reglerne for check-in, og check-in kan kun bruges af `TABLET`.

## Fælles regler

### Login og session

Efter login holder serveren brugeren logget ind med en session-cookie (`JSESSIONID`). Browseren sender den automatisk. Der bruges ikke tokens eller `Authorization`-header.

### CSRF

Alle kald, der ændrer noget (`POST`, `DELETE` og fremover `PUT`/`PATCH`), skal have headeren `X-XSRF-TOKEN` med værdien fra cookien `XSRF-TOKEN`. Det gælder også `/api/login`, `/api/register` og `/api/logout`. Mangler headeren, svarer serveren `403 Forbidden`. `GET` kræver den ikke. Frontendens `common/api.js` gør det automatisk.

### Fejlsvar

| Status | Hvornår |
|--------|---------|
| `400 Bad Request` | Ugyldigt input (valideringsfejl, manglende parameter eller `InvalidInputException`) |
| `401 Unauthorized` | Ikke logget ind, eller forkert e-mail/adgangskode ved login |
| `403 Forbidden` | Logget ind, men uden den rette rolle. Eller CSRF-header mangler |
| `404 Not Found` | `NotFoundException` |
| `409 Conflict` | `ConflictException`, fx e-mail der allerede findes |

Fejl fra `NotFoundException`, `ConflictException` og `InvalidInputException` returneres som [ProblemDetail](https://datatracker.ietf.org/doc/html/rfc9457), hvor `detail` er en tekst, brugeren kan se:

```json
{
  "type": "about:blank",
  "title": "Conflict",
  "status": 409,
  "detail": "Emailen findes allerede"
}
```

---

## `POST /api/register`

Opretter en ny konto. Et medlem får samtidig oprettet sin medlemsprofil med bæltegrad `KYU_10`. Kontoen og medlemmet oprettes i én transaktion, så begge lykkes eller ingen af dem.

**Adgang:** Alle, også uden login.

**Request** (`application/json`)

| Felt | Type | Krav |
|------|------|------|
| `firstName` | tekst | Påkrævet, ikke tom, højst 255 tegn |
| `lastName` | tekst | Påkrævet, ikke tom, højst 255 tegn |
| `email` | tekst | Påkrævet, gyldig e-mail, højst 255 tegn. Gemmes med små bogstaver |
| `password` | tekst | Påkrævet, 8–72 tegn |
| `role` | tekst | Påkrævet. Kun `MEMBER` eller `PARENT` er tilladt |
| `member` | objekt | Påkrævet for `MEMBER`. Skal udelades for `PARENT` |

`member`:

| Felt | Type | Krav |
|------|------|------|
| `birthDate` | dato (`ÅÅÅÅ-MM-DD`) | Påkrævet, skal ligge i fortiden |
| `address` | tekst | Påkrævet, ikke tom, højst 255 tegn |
| `postalCode` | tekst | Påkrævet, præcis 4 cifre |
| `city` | tekst | Påkrævet, ikke tom, højst 255 tegn |
| `cpr` | tekst | Valgfri. Tom eller 10 cifre, med eller uden bindestreg (`010180-0001`). Gemmes uden bindestreg |

**Eksempel – medlem**

```json
{
  "firstName": "Anna",
  "lastName": "Andersen",
  "email": "anna@example.com",
  "password": "kodeord123",
  "role": "MEMBER",
  "member": {
    "birthDate": "1980-01-01",
    "address": "Testvej 1",
    "postalCode": "2500",
    "city": "Valby",
    "cpr": "010180-0001"
  }
}
```

**Eksempel – forælder** (uden `member`)

```json
{
  "firstName": "Peter",
  "lastName": "Forælder",
  "email": "peter@example.com",
  "password": "kodeord123",
  "role": "PARENT"
}
```

**Svar**

| Status | Betydning |
|--------|-----------|
| `201 Created` | Kontoen er oprettet. Ingen body |
| `400 Bad Request` | Valideringsfejl, `role` er `ADMIN`/`INSTRUCTOR`, `MEMBER` mangler `member`, eller `PARENT` har `member` |
| `403 Forbidden` | CSRF-header mangler |
| `409 Conflict` | E-mailen findes allerede |

Efter oprettelse er brugeren **ikke** logget ind. Kald `/api/login` bagefter.

---

## `POST /api/login`

Logger en bruger ind. Bruger Spring Securitys formular-login, så body er **formularfelter** og ikke JSON.

**Adgang:** Alle, også uden login.

**Request** (`application/x-www-form-urlencoded`)

| Felt | Beskrivelse |
|------|-------------|
| `email` | Kontoens e-mail (store/små bogstaver er ligegyldigt) |
| `password` | Adgangskode |

**Svar**

| Status | Betydning |
|--------|-----------|
| `204 No Content` | Logget ind. Session-cookien sættes |
| `401 Unauthorized` | Forkert e-mail eller adgangskode. Svaret afslører ikke, hvilken af dem der er forkert |
| `403 Forbidden` | CSRF-header mangler |

Hent bagefter `/api/me` for at få brugerens roller.

---

## `POST /api/logout`

Afslutter sessionen.

**Adgang:** Ingen rolle kræves. Spring Securitys logout-filter håndterer kaldet, og uden session sker der ikke noget. CSRF-headeren kræves stadig.

**Svar**

| Status | Betydning |
|--------|-----------|
| `204 No Content` | Logget ud |
| `403 Forbidden` | CSRF-header mangler |

---

## `GET /api/me`

Fortæller, hvem der er logget ind. Frontenden kalder den ved opstart og efter login for at vise den rigtige menu.

**Adgang:** Alle der er logget ind, uanset rolle.

**Svar `200 OK`**

```json
{
  "username": "instructor@example.dk",
  "roles": ["ROLE_INSTRUCTOR"]
}
```

| Felt | Beskrivelse |
|------|-------------|
| `username` | Kontoens e-mail |
| `roles` | Kontoens rolle med præfikset `ROLE_` |

| Status | Betydning |
|--------|-----------|
| `200 OK` | Brugeren er logget ind |
| `401 Unauthorized` | Ikke logget ind |

---

## `GET /api/members`

Henter medlemmer sorteret efter efternavn og derefter fornavn.

**Adgang:** `INSTRUCTOR` og `ADMIN`. Almindelige medlemmer og forældre får `403`.

**Query-parametre**

| Parameter | Påkrævet | Beskrivelse |
|-----------|----------|-------------|
| `name` | Nej | Returnerer medlemmer, hvor fornavn **eller** efternavn indeholder teksten (store/små bogstaver er ligegyldigt). Tom eller manglende værdi giver alle medlemmer |

**Eksempel:** `GET /api/members?name=pet`

**Svar `200 OK`**

```json
[
  { "id": 1, "firstName": "Peter", "lastName": "Hansen", "beltGrade": "KYU_3", "age": 28, "monthlyFee": 235 },
  { "id": 2, "firstName": "Peter", "lastName": "Larsen", "beltGrade": "DAN_1", "age": 31, "monthlyFee": 235 }
]
```

| Felt | Beskrivelse |
|------|-------------|
| `id` | Medlemmets id |
| `firstName`, `lastName` | Navn |
| `beltGrade` | Bæltegrad: `KYU_10` (begynder) ned til `KYU_1`, derefter `DAN_1` til `DAN_10` |
| `age` | Alder i hele år. Regnes ud på serveren ved hvert kald |
| `monthlyFee` | Månedligt kontingent i hele kroner ud fra alderen. `null` under 6 år |

Adresse, fødselsdato og CPR returneres ikke. Alderen regnes ud på serveren, så fødselsdatoen ikke sendes til frontend. En søgning uden match giver en tom liste (`[]`), ikke en fejl.

| Status | Betydning |
|--------|-----------|
| `200 OK` | Liste (kan være tom) |
| `401 Unauthorized` | Ikke logget ind |
| `403 Forbidden` | Logget ind uden rollen `INSTRUCTOR` eller `ADMIN` |

---

## `GET /api/members/{id}`

Henter ét medlem.

**Adgang:** Alle roller, men med forskel på, hvilke medlemmer man må se:

| Rolle | Må se |
|-------|-------|
| `INSTRUCTOR`, `ADMIN` | Alle medlemmer |
| `MEMBER`, `PARENT` | Kun medlemmer, der hører til ens egen konto (for en forælder: egne børn og sig selv) |

Forsøger man at hente et medlem, man ikke må se, får man `404` og ikke `403`, så svaret ikke afslører, om medlemmet findes.

**Svar `200 OK`**

```json
{ "id": 4, "firstName": "Emma", "lastName": "Jensen", "beltGrade": "KYU_8", "age": 12, "monthlyFee": 185 }
```

Felterne er de samme som i `GET /api/members`.

| Status | Betydning |
|--------|-----------|
| `200 OK` | Medlemmet |
| `400 Bad Request` | `id` er ikke et tal |
| `401 Unauthorized` | Ikke logget ind |
| `404 Not Found` | Medlemmet findes ikke, eller det må ikke ses |

---

## `GET /api/members/mine`

Henter medlemmet, der hører til den indloggede konto. Bruges af menupunktet "Min profil".

**Adgang:** Alle roller i `SecurityConfig`. I praksis giver kaldet kun mening for `MEMBER`. Har kontoen ingen medlemmer (fx `ADMIN` og `INSTRUCTOR`), svarer den `404`. Har kontoen flere (en forælder med børn), returneres det første.

**Svar:** Samme format som `GET /api/members/{id}`.

| Status | Betydning |
|--------|-----------|
| `200 OK` | Medlemmet |
| `401 Unauthorized` | Ikke logget ind |
| `404 Not Found` | Kontoen har intet medlem |

---

## `POST /api/members/children`

Opretter et barn og knytter det til den indloggede forælders konto. Barnet starter som `KYU_10`.

**Adgang:** Kun `PARENT`. Andre roller får `403`.

**Request (`application/json`)**

```json
{
  "firstName": "Emma",
  "lastName": "Pedal",
  "birthDate": "2016-05-01",
  "address": "Testvej 1",
  "postalCode": "2500",
  "city": "Valby",
  "cpr": null
}
```

Felterne har samme krav som `member` i `POST /api/register`. `cpr` er valgfri.

| Status | Betydning |
|--------|-----------|
| `201 Created` | Barnet er oprettet. Body er barnet i samme format som `GET /api/members/{id}` |
| `400 Bad Request` | Ugyldigt input |
| `401 Unauthorized` | Ikke logget ind |
| `403 Forbidden` | Forkert rolle, eller CSRF-header mangler |

---

## `GET /api/members/children`

Henter den indloggede forælders børn, sorteret efter fornavn og derefter efternavn.

**Adgang:** Kun `PARENT`. Andre roller får `403`.

**Svar:** En liste i samme format som `GET /api/members`.

| Status | Betydning |
|--------|-----------|
| `200 OK` | Liste (kan være tom) |
| `401 Unauthorized` | Ikke logget ind |
| `403 Forbidden` | Forkert rolle |

---


## `GET /api/events`

Henter events, der starter i en bestemt måned, sorteret efter starttidspunkt. Bruges af kalendersiden.

**Adgang:** `MEMBER`, `PARENT`, `INSTRUCTOR` og `ADMIN`, altså alle roller, men man skal være logget ind.

**Query-parametre**

| Parameter | Påkrævet | Beskrivelse |
|-----------|----------|-------------|
| `year` | Ja | Årstal, fx `2026` |
| `month` | Ja | Måned `1`–`12` |
| `type` | Nej | Kun events af denne type: `TRAINING`, `GATHERING`, `TOURNAMENT`, `GRADING` |
| `teamId` | Nej | Kun events for dette hold. Events uden hold (`teamId: null`) gælder hele klubben |

**Eksempel:** `GET /api/events?year=2026&month=12&type=GRADING`

**Svar `200 OK`**

```json
[
  {
    "id": 17,
    "type": "GRADING",
    "teamId": null,
    "title": "Bæltegraduering for øvede",
    "startsAt": "2026-12-19T10:00:00",
    "endsAt": "2026-12-19T13:00:00",
    "registrationMode": "INSTRUCTOR_SELECTED"
  }
]
```

| Felt | Beskrivelse |
|------|-------------|
| `type` | `TRAINING` (træning), `GATHERING` (socialt arrangement), `TOURNAMENT` (stævne), `GRADING` (graduering) |
| `startsAt`, `endsAt` | Tidspunkt uden tidszone (`ÅÅÅÅ-MM-DDTtt:mm:ss`). `endsAt` kan være `null` |
| `registrationMode` | `PRE_REGISTERED` (tilmeldt fra start), `SELF_SIGNUP` (medlemmet tilmelder sig selv), `INSTRUCTOR_SELECTED` (instruktøren udvælger) |

| Status | Betydning |
|--------|-----------|
| `200 OK` | Liste (kan være tom) |
| `400 Bad Request` | `year` eller `month` mangler eller er ikke et tal, `month` er ikke 1–12, eller `type` er ukendt |
| `401 Unauthorized` | Ikke logget ind |
| `403 Forbidden` | Aldrig i dag, da alle roller har adgang |

---

## `POST /api/events`

Opretter et event.

**Adgang:** `INSTRUCTOR` og `ADMIN`. Andre roller får `403`.

**Request** (`application/json`)

| Felt | Type | Krav |
|------|------|------|
| `type` | tekst | Påkrævet: `TRAINING`, `GATHERING`, `TOURNAMENT` eller `GRADING` |
| `teamId` | tal | Valgfri. `null` betyder hele klubben. Holdet skal findes, ellers `400` |
| `title` | tekst | Påkrævet, ikke tom, højst 100 tegn |
| `startsAt` | dato og tid | Påkrævet, fx `2026-12-19T18:00:00` |
| `endsAt` | dato og tid | Valgfri. Hvis angivet, skal det ligge efter `startsAt` |
| `registrationMode` | tekst | Påkrævet: `PRE_REGISTERED`, `SELF_SIGNUP` eller `INSTRUCTOR_SELECTED` |
| `description` | tekst | Valgfri, højst 1000 tegn. En tom eller blank tekst gemmes som `null` | 
| `registrationDeadline` | dato og tid | Valgfri. Må ikke ligge efter `startsAt` |

**Eksempel**

```json
{
  "type": "GATHERING",
  "teamId": null,
  "title": "Julefrokost",
  "startsAt": "2026-12-19T18:00:00",
  "endsAt": null,
  "registrationMode": "SELF_SIGNUP"
}
```

**Svar**

| Status | Betydning |
|--------|-----------|
| `201 Created` | Eventet er oprettet. Body er det oprettede event i samme format som i `GET /api/events` |
| `400 Bad Request` | Ugyldigt input, fx tom titel, ukendt type eller `endsAt` før `startsAt` |
| `401 Unauthorized` | Ikke logget ind |
| `403 Forbidden` | Forkert rolle, eller CSRF-header mangler |

---

## Tilmelding til events

Kun events med `registrationMode` = `SELF_SIGNUP` kan tilmeldes via disse endpoints. Et medlem kan tilmelde sig, indtil eventet starter, eller indtil eventets tilmeldingsfrist er udløbet, hvis der er en. Afmelder man sig, kan man tilmelde sig igen, så længe tilmeldingen er åben.

Alle fire stier kræver en af rollerne `MEMBER`, `PARENT`, `INSTRUCTOR` eller `ADMIN`.

### `POST /api/events/{eventId}/registrations`

Tilmelder et medlem til et event.

**Adgang:** Alle roller, men `memberId` skal høre til den indloggede konto. En forælder kan tilmelde sine børn og sig selv.

**Request** (`application/json`): `{ "memberId": 5 }` (`memberId` er påkrævet).

| Status | Betydning |
|--------|-----------|
| `201 Created` | Medlemmet er tilmeldt. Ingen body |
| `400 Bad Request` | `memberId` mangler, eventet har ikke selvtilmelding, eller tilmeldingen er lukket |
| `401 Unauthorized` | Ikke logget ind |
| `403 Forbidden` | CSRF-header mangler |
| `404 Not Found` | Eventet findes ikke, eller medlemmet findes ikke eller hører ikke til ens egen konto |
| `409 Conflict` | Medlemmet er allerede tilmeldt |

### `DELETE /api/events/{eventId}/registrations/{memberId}`

Afmelder et medlem fra et event. Samme adgang og tjek som ved tilmelding.

| Status | Betydning |
|--------|-----------|
| `204 No Content` | Medlemmet er afmeldt |
| `400 Bad Request` | Eventet har ikke selvtilmelding, eller tilmeldingen er lukket |
| `401 Unauthorized` | Ikke logget ind |
| `403 Forbidden` | CSRF-header mangler |
| `404 Not Found` | Eventet findes ikke, medlemmet findes ikke eller hører ikke til ens egen konto, eller medlemmet er ikke tilmeldt |

### `GET /api/events/{eventId}/participants`

Lister de tilmeldte til et event, sorteret efter visningsnavn. Navnet vises som fornavn og første bogstav i efternavn. Er der ikke selvtilmelding på eventet, er listen tom.

**Svar `200 OK`**

```json
[
  { "displayName": "Anna A." },
  { "displayName": "Peter H." }
]
```

| Status | Betydning |
|--------|-----------|
| `200 OK` | Liste (kan være tom) |
| `401 Unauthorized` | Ikke logget ind |
| `404 Not Found` | Eventet findes ikke |

### `GET /api/events/{eventId}/my-registrations`

Viser alle medlemmer på den indloggede konto og for hvert af dem, om det er tilmeldt eventet. `open` fortæller, om tilmeldingen stadig er åben. Er der ikke selvtilmelding på eventet, er `open` `false`, og `members` er tom.

**Svar `200 OK`**

```json
{
  "open": true,
  "members": [
    { "memberId": 5, "firstName": "Anna", "lastName": "Andersen", "registered": true }
  ]
}
```

| Status | Betydning |
|--------|-----------|
| `200 OK` | Svar som ovenfor |
| `401 Unauthorized` | Ikke logget ind |
| `404 Not Found` | Eventet findes ikke |

---

## `GET /api/events/{id}`

Henter ét event med alle detaljer og holdets navn. Bruges af eventsiden.

**Adgang:** `MEMBER`, `PARENT`, `INSTRUCTOR` og `ADMIN`.

**Svar `200 OK`**

```json
{ "id": 17, "type": "TRAINING", "teamId": 2, "teamName": "Begynderhold", "title": "Begyndertræning", "description": "Husk vandflaske", "startsAt": "2026-12-03T18:00:00", "endsAt": "2026-12-03T19:30:00", "registrationDeadline": null, "registrationMode": "PRE_REGISTERED" }
```

| Felt | Beskrivelse |
|------|-------------|
| `teamName` | Holdets navn. `null` hvis eventet gælder hele klubben |
| `description` | Beskrivelse, eller `null` |
| `registrationDeadline` | Sidste frist for tilmelding, eller `null` |

De øvrige felter er de samme som i `GET /api/events`.

| Status | Betydning |
|--------|-----------|
| `200 OK` | Eventet |
| `400 Bad Request` | `id` er ikke et tal |
| `401 Unauthorized` | Ikke logget ind |
| `404 Not Found` | Eventet findes ikke |

---

## `GET /api/members/{memberId}/gradings`

Henter et medlems gradueringshistorik, nyeste først (sorteret på `gradedOn` og derefter `id`, begge faldende). Vises på medlemssiden.

**Adgang:** Alle der er logget ind, men med forskel på, hvilke medlemmer man må se:

| Rolle | Må se |
|-------|-------|
| `INSTRUCTOR`, `ADMIN` | Alle medlemmers historik |
| `MEMBER`, `PARENT` | Kun medlemmer, der hører til ens egen konto |

Forsøger man at hente historikken for et medlem, man ikke må se, får man `404` og ikke `403`, så svaret ikke afslører, om medlemmet findes.

**Svar `200 OK`**

```json
[
  { "id": 3, "grade": "KYU_3", "gradedOn": "2026-08-20", "result": "PASSED_KALI", "comment": "Flot teknisk udvikling." },
  { "id": 1, "grade": "KYU_4", "gradedOn": "2026-01-10", "result": "PASSED", "comment": null }
]
```

| Felt | Beskrivelse |
|------|-------------|
| `grade` | Den grad, graduering gjaldt (`KYU_10` … `KYU_1`, `DAN_1` … `DAN_10`) |
| `gradedOn` | Dato (`ÅÅÅÅ-MM-DD`) |
| `result` | `PASSED` (bestået), `PASSED_KALI` (bestået med Kali-grad) eller `FAILED` (ikke bestået) |
| `comment` | Kommentar fra instruktøren, eller `null` |

| Status | Betydning |
|--------|-----------|
| `200 OK` | Liste (kan være tom) |
| `401 Unauthorized` | Ikke logget ind |
| `404 Not Found` | Medlemmet findes ikke, eller det må ikke ses |

---

## `POST /api/members/{memberId}/gradings`

Registrerer en graduering for et medlem. Er resultatet `PASSED` eller `PASSED_KALI`, opdateres medlemmets bæltegrad til den nye grad i samme transaktion. Ved `FAILED` ændres bæltegraden ikke.

**Adgang:** `INSTRUCTOR` og `ADMIN`. Andre roller får `403`.

**Request** (`application/json`)

| Felt | Type | Krav |
|------|------|------|
| `grade` | tekst | Påkrævet. Skal være **højere** end medlemmets nuværende bæltegrad (gælder også ved `FAILED`), ellers `400` |
| `gradedOn` | dato | Påkrævet. Må ikke ligge i fremtiden |
| `result` | tekst | Påkrævet: `PASSED`, `PASSED_KALI` eller `FAILED` |
| `comment` | tekst | Valgfri, højst 1000 tegn. En tom eller blank tekst gemmes som `null` |

**Eksempel**

```json
{
  "grade": "KYU_3",
  "gradedOn": "2026-12-08",
  "result": "PASSED",
  "comment": "God kata."
}
```

**Svar**

| Status | Betydning |
|--------|-----------|
| `201 Created` | Graduering oprettet. Body er den oprettede graduering i samme format som i `GET`-listen |
| `400 Bad Request` | Ugyldigt input, graden er ikke højere end den nuværende, eller datoen ligger i fremtiden |
| `401 Unauthorized` | Ikke logget ind |
| `403 Forbidden` | Forkert rolle, eller CSRF-header mangler |
| `404 Not Found` | Medlemmet findes ikke |

---

## Hold

Et hold har et navn og en valgfri beskrivelse. Medlemmer er tilknyttet et hold som enten **elev** (`students`) eller **instruktør** (`instructors`). Et medlem kan være på flere hold, men kun én gang pr. hold. Kun medlemmer, hvis konto har rollen `INSTRUCTOR`, kan sættes på som instruktør.

Medlemmer i svarene fra hold-endpoints har samme format:

```json
{ "id": 4, "firstName": "Emma", "lastName": "Jensen", "age": 12, "beltGrade": "KYU_8" }
```

### `GET /api/teams`

Lister alle hold sorteret efter navn (store/små bogstaver er ligegyldigt).

**Adgang:** Alle der er logget ind.

**Svar `200 OK`**

```json
[
  { "id": 2, "name": "Begynderhold", "description": "For nye medlemmer uanset alder" }
]
```

| Status | Betydning |
|--------|-----------|
| `200 OK` | Liste (kan være tom) |
| `401 Unauthorized` | Ikke logget ind |

### `POST /api/teams`

Opretter et hold.

**Adgang:** Kun `ADMIN`.

**Request** (`application/json`)

| Felt | Type | Krav |
|------|------|------|
| `name` | tekst | Påkrævet, ikke tom, højst 100 tegn. Skal være unikt (store/små bogstaver er ligegyldigt) |
| `description` | tekst | Valgfri, højst 200 tegn |

**Svar**

| Status | Betydning |
|--------|-----------|
| `201 Created` | Holdet er oprettet. Body er `{ "id", "name", "description" }` |
| `400 Bad Request` | Ugyldigt input |
| `401 Unauthorized` | Ikke logget ind |
| `403 Forbidden` | Forkert rolle, eller CSRF-header mangler |
| `409 Conflict` | Der findes allerede et hold med det navn |

### `GET /api/teams/{id}`

Henter ét hold med elever og instruktører, begge sorteret efter fornavn og derefter efternavn.

**Adgang:** `INSTRUCTOR` og `ADMIN`.

**Svar `200 OK`**

```json
{
  "id": 2,
  "name": "Begynderhold",
  "description": "For nye medlemmer uanset alder",
  "students":    [ { "id": 3, "firstName": "Petra", "lastName": "Jensen", "age": 49, "beltGrade": "KYU_10" } ],
  "instructors": [ { "id": 11, "firstName": "Ida", "lastName": "Instruktør", "age": 36, "beltGrade": "DAN_1" } ]
}
```

| Status | Betydning |
|--------|-----------|
| `200 OK` | Holdet |
| `401 Unauthorized` | Ikke logget ind |
| `403 Forbidden` | Forkert rolle |
| `404 Not Found` | Holdet findes ikke |

### Lister til at tilføje medlemmer

Alle tre returnerer en liste af medlemmer (format som ovenfor) sorteret efter fornavn og derefter efternavn.

| Endpoint | Indhold | Adgang | Fejl |
|----------|---------|--------|------|
| `GET /api/teams/unassigned-members` | Medlemmer, der ikke er på noget hold | `INSTRUCTOR`, `ADMIN` | `401`, `403` |
| `GET /api/teams/{id}/available-members` | Medlemmer, der ikke er på holdet (hverken som elev eller instruktør) | `INSTRUCTOR`, `ADMIN` | `401`, `403`, `404` hvis holdet ikke findes |
| `GET /api/teams/{id}/instructor-candidates` | Medlemmer med en `INSTRUCTOR`-konto, som ikke er på holdet | Kun `ADMIN` | `401`, `403`, `404` hvis holdet ikke findes |

### `POST /api/teams/{id}/members`

Tilføjer et medlem som elev på holdet.

**Adgang:** `INSTRUCTOR` og `ADMIN`.

**Request** (`application/json`): `{ "memberId": 4 }` (`memberId` er påkrævet).

| Status | Betydning |
|--------|-----------|
| `201 Created` | Medlemmet er på holdet. Ingen body |
| `400 Bad Request` | `memberId` mangler |
| `401 Unauthorized` / `403 Forbidden` | Ikke logget ind, forkert rolle eller CSRF-header mangler |
| `404 Not Found` | Holdet eller medlemmet findes ikke |
| `409 Conflict` | Medlemmet er allerede på holdet |

### `DELETE /api/teams/{id}/members/{memberId}`

Fjerner en elev fra holdet. Virker kun for elever. En instruktør fjernes med endpointet nedenfor.

**Adgang:** `INSTRUCTOR` og `ADMIN`.

| Status | Betydning |
|--------|-----------|
| `204 No Content` | Eleven er fjernet |
| `401 Unauthorized` / `403 Forbidden` | Ikke logget ind, forkert rolle eller CSRF-header mangler |
| `404 Not Found` | Holdet findes ikke, eller medlemmet er ikke elev på holdet |

### `POST /api/teams/{id}/instructors`

Tilføjer et medlem som instruktør på holdet.

**Adgang:** Kun `ADMIN`.

**Request** (`application/json`): `{ "memberId": 11 }` (`memberId` er påkrævet).

| Status | Betydning |
|--------|-----------|
| `201 Created` | Instruktøren er på holdet. Ingen body |
| `400 Bad Request` | `memberId` mangler, eller medlemmet har ikke en `INSTRUCTOR`-konto |
| `401 Unauthorized` / `403 Forbidden` | Ikke logget ind, forkert rolle eller CSRF-header mangler |
| `404 Not Found` | Holdet findes ikke |
| `409 Conflict` | Medlemmet er allerede på holdet |

### `DELETE /api/teams/{id}/instructors/{memberId}`

Fjerner en instruktør fra holdet. Virker kun for instruktører.

**Adgang:** Kun `ADMIN`.

| Status | Betydning |
|--------|-----------|
| `204 No Content` | Instruktøren er fjernet |
| `401 Unauthorized` / `403 Forbidden` | Ikke logget ind, forkert rolle eller CSRF-header mangler |
| `404 Not Found` | Holdet findes ikke, eller medlemmet er ikke instruktør på holdet |

---

## Check-in

Bruges af tabletten i klubben, som er logget ind med en fast `TABLET`-konto. **Kun `TABLET` har adgang**. Alle andre roller får `403`, og er man ikke logget ind, får man `401`.

Et medlem kan kun tjekkes ind, mens eventets check-in-vindue er åbent: fra 30 minutter før eventet starter til 30 minutter efter, det slutter. Har eventet ikke et sluttidspunkt, bruges starttidspunktet. Medlemmet skal være tilmeldt eventet. Tidspunktet er serverens tid.

### `GET /api/checkin/events`

Lister dagens events af typen `TRAINING`. `open` fortæller, om check-in-vinduet er åbent lige nu.

**Svar `200 OK`**

```json
[
  { "id": 17, "title": "Begyndertræning", "startsAt": "2026-12-03T18:00:00", "endsAt": "2026-12-03T19:30:00", "open": true }
]
```

| Status | Betydning |
|--------|-----------|
| `200 OK` | Liste (kan være tom) |
| `401 Unauthorized` | Ikke logget ind |
| `403 Forbidden` | Forkert rolle |

### `GET /api/checkin/events/{eventId}/members`

Lister deltagerne på eventet, sorteret efter visningsnavn. Navnet vises som fornavn og første bogstav i efternavn. `checkedIn` fortæller, om medlemmet allerede er tjekket ind. Er der ingen tilmeldte, er listen tom. Svarer kun, mens check-in-vinduet er åbent.

**Svar `200 OK`**

```json
[
  { "memberId": 5, "displayName": "Anna A.", "beltGrade": "KYU_10", "checkedIn": false },
  { "memberId": 6, "displayName": "Peter H.", "beltGrade": "KYU_5", "checkedIn": true }
]
```

| Status | Betydning |
|--------|-----------|
| `200 OK` | Liste (kan være tom) |
| `400 Bad Request` | Check-in er ikke åben |
| `401 Unauthorized` | Ikke logget ind |
| `403 Forbidden` | Forkert rolle |
| `404 Not Found` | Eventet findes ikke |

### `POST /api/checkin/events/{eventId}/members/{memberId}`

Tjekker et medlem ind på eventet. Ingen request-body.

| Status | Betydning |
|--------|-----------|
| `201 Created` | Medlemmet er tjekket ind. Ingen body |
| `400 Bad Request` | Check-in er ikke åben, eller medlemmet er ikke tilmeldt eventet |
| `401 Unauthorized` | Ikke logget ind |
| `403 Forbidden` | Forkert rolle, eller CSRF-header mangler |
| `404 Not Found` | Eventet findes ikke |
| `409 Conflict` | Medlemmet er allerede tjekket ind |

---

## `GET /actuator/health`

Sundhedstjek, som bruges af CI-testen af containerne. Andre actuator-stier er ikke åbne.

**Adgang:** Alle, også uden login. Er også tilgængelig gennem Caddy.

**Svar:** `200 OK` med fx `{"status":"UP"}`.

---

## `GET /api/greetings`

Eksempelendpoint fra projektets opsætning, som returnerer hilsner fra databasen (`[{ "id": 1, "message": "Hej fra databasen!" }]`).

**Adgang:** I dag **ingen**. Stien står ikke i `SecurityConfig`, så den rammes af `denyAll`: ikke logget ind giver `401`, logget ind giver `403`. Frontendens `hello/hello-api.js` kalder den, men ikke fra en side i menuen. Enten tilføjes en regel i `SecurityConfig`, eller også fjernes eksemplet.

---

## Ikke endnu implementeret

- **Tilmelding til events uden selvtilmelding.** `PRE_REGISTERED` og `INSTRUCTOR_SELECTED` kan ikke tilmeldes via API'et.
- **Rediger og slet event**.
- **Rediger og slet hold.**
- **Visning af fremmøde og nyheder.** Selve check-in findes, se `/api/checkin`.

## Test med curl

Eksemplet bruger en cookie-fil, så session og CSRF følger med. Kør det mod Caddy på port 8088.

```bash
# 1. Hent CSRF-cookie (frontenden får den ved første kald til /api/me; tjek at XSRF-TOKEN står i cookies.txt)
curl -s -c cookies.txt http://localhost:8088/api/me

# 2. Log ind som instruktør
TOKEN=$(grep XSRF-TOKEN cookies.txt | awk '{print $7}')
curl -s -b cookies.txt -c cookies.txt -X POST http://localhost:8088/api/login \
  -H "X-XSRF-TOKEN: $TOKEN" \
  --data-urlencode "email=instructor@example.dk" \
  --data-urlencode "password=<SEED_INSTRUCTOR_PASSWORD>"

# 3. Hent medlemmer (CSRF-cookien skifter efter login, men GET kræver den ikke)
curl -s -b cookies.txt "http://localhost:8088/api/members?name=pet"
```