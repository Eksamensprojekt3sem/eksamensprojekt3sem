# Eksamensprojekt – medlemssystem til karateklub

Et nyt medlemssystem til en karateklub, som skal erstatte Holdsport. Klubben har brug for overblik over medlemmer og bæltegrader, events og tilmelding, fremmøde og nyheder. Projektet er vores eksamensprojekt på 3. semester (Datamatiker, EK).

Kunden er klubben, repræsenteret ved næstformanden. Se referatet fra det første møde i [`docs/process/møder/kundemøde-20-11-2026.md`](docs/process/møder/kundemøde-20-11-2026.md).

## Status efter sprint 2

| Funktion | Status |
|----------|--------|
| Opret konto som medlem eller forælder | Færdig |
| Log ind og log ud (session med cookie) | Færdig |
| Se hvem man er logget ind som | Færdig |
| Medlemsliste med søgning på navn (instruktør og admin) | Færdig |
| Medlemsside og "Min profil" med bæltegrad | Færdig |
| Kalender med events pr. måned, filtrering på type | Færdig |
| Oprette events (instruktør og admin) | Færdig |
| Hold: liste, opret (admin), holdside med elever og instruktører, tilføj og fjern medlemmer | Færdig |
| Hold vises på medlemslisten og medlemssiden, og et event kan knyttes til et hold | Færdig |
| Gradueringshistorik på medlemssiden | Færdig |
| Registrere graduering (backend, opdaterer bæltegrad ved bestået) | Færdig |
| Registrere graduering (formular på medlemssiden, instruktør og admin) | Færdig |
| Tilmelding til events, fremmøde, nyheder | Ikke startet |

## Teknologi

- **Backend:** Java 25, Spring Boot (Web MVC, Data JPA, Security, Validation)
- **Database:** MySQL 8.4 i drift og lokal udvikling, H2 (i hukommelsen) i tests
- **Frontend:** Vanilla JavaScript som single-page app med [Navigo](https://github.com/krasimir/navigo) til routing, serveret af nginx
- **Reverse proxy:** Caddy samler frontend og backend på ét sted (`/api/*` går til backend, resten til frontend)
- **Build og CI/CD:** Maven wrapper, GitHub Actions (test og Docker-build på pull requests, udgivelse af Docker-images til GitHub Container Registry ved versions-tags)

Backenden er en **modulær monolit, pakket efter feature**: `account`, `member`, `registration`, `event`, `team`, `grading`, `security`, `hello` og `common`. Moduler bruger kun hinanden gennem deres offentlige `<Feature>Api`-interface. Se [`docs/guide/02-coding-standards.md`](docs/guide/02-coding-standards.md).

## Kom i gang

### Forudsætninger

- Java 25
- Docker med Docker Compose
- Git

### Opsætning

1. Kopiér miljøfilen og udfyld adgangskoderne:

   ```bash
   cp .env.example .env
   ```

   Du skal selv vælge værdier til `DB_PASSWORD`, `MYSQL_ROOT_PASSWORD`, `SEED_ADMIN_PASSWORD`, `SEED_INSTRUCTOR_PASSWORD`, `SEED_MEMBER_PASSWORD` og `SEED_TABLET_PASSWORD. `.env` må aldrig committes.

2. Start database, frontend og Caddy:

   ```bash
   docker compose -f docker-compose.dev.yaml up -d
   ```

3. Start backenden lokalt:

   ```bash
   ./mvnw spring-boot:run
   ```

4. Åbn <http://localhost:8088>.

Backenden lytter på port 8080, men gå gennem Caddy på port 8088, så frontend og API ligger på samme adresse (det kræves for session-cookie og CSRF).

### Testbrugere

Ved første opstart oprettes disse konti. Adgangskoderne er dem, du selv satte i `.env`.

| E-mail | Rolle | Adgangskode fra |
|--------|-------|-----------------|
| `admin@example.dk` | ADMIN | `SEED_ADMIN_PASSWORD` |
| `instructor@example.dk` | INSTRUCTOR | `SEED_INSTRUCTOR_PASSWORD` |
| `member1@example.dk`, `member2@example.dk` | MEMBER | `SEED_MEMBER_PASSWORD` |
| `parent1@example.dk`, `parent2@example.dk` | PARENT | `SEED_MEMBER_PASSWORD` |
| `tablet@example.dk` | TABLET | `SEED_TABLET_PASSWORD` |

Der oprettes også ti testmedlemmer, bl.a. børn knyttet til de to forældrekonti, samt fire hold, events omkring den aktuelle måned og et par gradueringer.

### Test af check-in

Ved opstart oprettes en træning med titlen "Check-in træning"
på holdet Øvede på dagens dato fra kl. 17:00 til 18:30.

Holdet har Peter Hansen og Oliver Jensen som elever i seed-data.

Log ind med tablet-kontoen (`tablet@example.dk`) og adgangskoden
fra `SEED_TABLET_PASSWORD` i `.env`.

Check-in kan kun testes inden for check-in-vinduet:

- Åbner kl. 16:30 (30 minutter før træningens start).
- Lukker kl. 19:00 (30 minutter efter træningens slut).

Hvis check-in testes uden for dette tidsrum, kan en instruktør
eller admin oprette en træning på et hold med elever via
opret-formularen med et starttidspunkt, der ligger om lidt.

Seed-data springer events over, hvis de allerede findes.
Start eventuelt med en ren udviklingsdatabase for at teste
initialiseringen fra bunden.

### Kør tests

```bash
./mvnw verify
```

Tests bruger H2 i hukommelsen og kræver hverken MySQL eller `.env`.

### Hele systemet i Docker

`docker-compose.full.yaml` bygger både backend og frontend som containere ud fra koden i mappen:

```bash
docker compose -f docker-compose.full.yaml up --build
```

Sørg for, at alle variabler i `.env` er udfyldt (også `SEED_*`), ellers afviser Docker Compose at starte. Systemet kan derefter åbnes på <http://localhost:8088>. Databasen er her ikke åben udadtil.

### Kør de færdigbyggede images fra GHCR

`docker-compose.ghcr.yaml` bruger de images, som GitHub Actions har bygget og udgivet (se næste afsnit), i stedet for at bygge selv:

```bash
docker compose -f docker-compose.ghcr.yaml up
```

### Sundhedstjek

`GET /actuator/health` svarer, om backenden kører. Den er åben for alle og bruges af CI-testen af containerne. Andre actuator-stier er ikke tilgængelige.

## API

Alle endpoints, hvad de gør, og hvem der har adgang, er beskrevet i [`docs/api/README.md`](docs/api/README.md).

## Projektstruktur

```
.
├── src/main/java/dk/ek/eksamensprojekt/
│   ├── account/        Konti, roller og login-opslag
│   ├── member/         Medlemmer og bæltegrader
│   ├── registration/   Opret konto (samler account og member)
│   ├── event/          Events og kalender
│   ├── team/           Hold, elever og instruktører
│   ├── grading/        Gradueringer og gradueringshistorik
│   ├── security/       Spring Security: hvem må hvad
│   ├── common/         Fælles fejlhåndtering og exceptions
│   └── hello/          Eksempelfeature fra opsætningen
├── src/test/           Tests (H2)
├── frontend/           Single-page app og nginx-konfiguration
├── caddy/              Reverse proxy
├── docs/
│   ├── api/            API-dokumentation
│   ├── guide/          Gruppens guides (git, commits, coding standards)
│   └── process/        Gruppekontrakt, udviklingsmodel, risikoanalyse, SCM-plan, referater
└── .github/            CI, issue- og PR-skabeloner
```

## Sådan arbejder vi

Vi arbejder i sprints med issues, én branch pr. issue og pull requests med mindst ét review. Kode og commits er på engelsk, issues og PR'er på dansk. Reglerne står i [`CONTRIBUTING.md`](CONTRIBUTING.md), og guiden starter i [`docs/guide/00-start-her.md`](docs/guide/00-start-her.md).

## CI/CD, tags og packages

| Hvad sker der | Hvornår |
|---------------|---------|
| `CI`: kører tests (`./mvnw verify`) og bygger og starter containerne med et tjek af `/actuator/health` | Pull request mod `main`, eller manuelt |
| `Push to GHCR`: kører samme tests, og bygger og udgiver **to Docker-images** | Når der pushes et tag, der ligner `v1.0.0`, eller manuelt |

De to images ligger som **packages** på GitHub (under *Packages* på repoet):

- `ghcr.io/eksamensprojekt3sem/eksamensprojekt3sem-backend`
- `ghcr.io/eksamensprojekt3sem/eksamensprojekt3sem-frontend`

Hvert image får to tags: versionen (fra git-tagget, uden `v`) og et kort commit-id.

```bash
git tag -a v0.2.0 -m "Sprint 2"
git push origin v0.2.0
```

### Kan man hente koden fra packages?

Kun delvist. Packages er byggede images, ikke repoet:

- **Backend-imaget** indeholder kun den kompilerede `app.jar`, ikke kildekoden.
- **Frontend-imaget** indeholder filerne fra `frontend/src`. Der er intet build-trin, så JavaScript og CSS ligger som skrevet, men det er ikke hele projektet.

Hele kildekoden for et tag hentes som **"Source code (zip)"** eller **"Source code (tar.gz)"**, som GitHub selv laver for hvert tag. Find dem under **Tags** på repoet, eller under **Releases**, hvis vi opretter en release ud fra tagget (`gh release create v0.2.0 --title "Sprint 2" --notes "Sprint 2 baseline"`).

### Sprint-baselines

[`CONTRIBUTING.md`](CONTRIBUTING.md) beskriver baselines som `sprint-<n>`-tags. De giver et frosset snapshot af koden, men udløser **ikke** udgivelse af images, fordi workflowet kun reagerer på tags som `v0.1.0`. Brug et versions-tag, hvis sprintet også skal have images.

## Gruppe

Adam, Jama, Marcus og Mathias.