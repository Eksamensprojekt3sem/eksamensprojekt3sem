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
| `GET` | `/api/events` | Lister events i en måned, evt. filtreret | `MEMBER`, `PARENT`, `INSTRUCTOR`, `ADMIN` |
| `POST` | `/api/events` | Opretter et event | `INSTRUCTOR`, `ADMIN` |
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

Der er ikke et rollehierarki. `ADMIN` har kun adgang til det, reglerne nævner `ADMIN` for.

## Fælles regler

### Login og session

Efter login holder serveren brugeren logget ind med en session-cookie (`JSESSIONID`). Browseren sender den automatisk. Der bruges ikke tokens eller `Authorization`-header.

### CSRF

Alle kald, der ændrer noget (`POST`, og fremover `PUT`/`PATCH`/`DELETE`), skal have headeren `X-XSRF-TOKEN` med værdien fra cookien `XSRF-TOKEN`. Det gælder også `/api/login`, `/api/register` og `/api/logout`. Mangler headeren, svarer serveren `403 Forbidden`. `GET` kræver den ikke. Frontendens `common/api.js` gør det automatisk.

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
  { "id": 1, "firstName": "Peter", "lastName": "Hansen", "beltGrade": "KYU_3", "age": 28 },
  { "id": 2, "firstName": "Peter", "lastName": "Larsen", "beltGrade": "DAN_1", "age": 31 }
]
```

| Felt | Beskrivelse |
|------|-------------|
| `id` | Medlemmets id |
| `firstName`, `lastName` | Navn |
| `beltGrade` | Bæltegrad: `KYU_10` (begynder) ned til `KYU_1`, derefter `DAN_1` til `DAN_10` |
| `age` | Alder i hele år. Regnes ud på serveren ved hvert kald |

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
{ "id": 4, "firstName": "Emma", "lastName": "Jensen", "beltGrade": "KYU_8", "age": 12 }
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

## `GET /api/events`

Henter events, der starter i en bestemt måned, sorteret efter starttidspunkt. Bruges af kalendersiden.

**Adgang:** `MEMBER`, `PARENT`, `INSTRUCTOR` og `ADMIN`, altså alle roller, men man skal være logget ind.

**Query-parametre**

| Parameter | Påkrævet | Beskrivelse |
|-----------|----------|-------------|
| `year` | Ja | Årstal, fx `2026` |
| `month` | Ja | Måned `1`–`12` |
| `type` | Nej | Kun events af denne type: `TRAINING`, `GATHERING`, `TOURNAMENT`, `GRADING` |
| `teamId` | Nej | Kun events for dette hold. Hold findes endnu ikke som funktion, så events har i dag `teamId: null` |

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
| `teamId` | tal | Valgfri. Frontenden sender `null` |
| `title` | tekst | Påkrævet, ikke tom, højst 100 tegn |
| `startsAt` | dato og tid | Påkrævet, fx `2026-12-19T18:00:00` |
| `endsAt` | dato og tid | Valgfri. Hvis angivet, skal det ligge efter `startsAt` |
| `registrationMode` | tekst | Påkrævet: `PRE_REGISTERED`, `SELF_SIGNUP` eller `INSTRUCTOR_SELECTED` |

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

- **Tilmelding og afmelding til events.** `registrationMode` gemmes på eventet, men der er endnu ingen endpoints til at tilmelde sig.
- **Rediger og slet event**, og **hold** (`teamId` bruges ikke endnu).
- **Forælder tilknytter børn.** Aftalt med kunden, men ikke bygget.
- **Gradueringshistorik, fremmøde og nyheder.**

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