# SQA-plan (kvalitetssikring)

## Formål
SQA-planen beskriver, hvordan vi sikrer kvaliteten gennem hele projektet. Kvalitetssikringen er en del af hvert sprint og styres af vores Definition of Done (se nedenfor). Den forebygger især disse risici fra `risikoanalyse.md`:

- **R8** Utilstrækkelig test medfører fejl i det færdige system
- **R4** Systemet bliver for kompliceret for klubbens medlemmer
- **R10** Adgangsstyring fejler, så brugere kan se data, de ikke må
- **R7** Tekniske problemer med integration, Docker eller CI/CD forsinker udviklingen (dækkes af, at CI sættes op tidligt)

## Kvalitetsmål
1. Alle stories, der flyttes til Done, opfylder deres acceptkriterier. Vi prioriterer få stories færdige og ordentligt testet frem for mange halve.
2. Ingen kritiske fejl er åbne ved aflevering.
3. Brugere kan kun se og gøre det, deres kontorolle giver adgang til. Rettigheder pr. hold er udskudt, så de er ikke omfattet.
4. Defect Removal Efficiency (DRE) er mindst 80 % pr. sprint.

## Definition of Done (kvalitetskrav)
En story er først Done, når:
- koden er skrevet efter vores coding standards,
- tests for ny logik er skrevet og består,
- pull requesten er reviewet og godkendt, og CI er grøn,
- en anden end udvikleren har gennemført accepttesten af storyens acceptkriterier.

## Standarder
- Vi følger vores coding standards (package by feature, navngivning, kode på engelsk, frontend i `frontend/`).
- Change control (branches, commits, PR-format, review- og merge-regler) følger SCM-planen, afsnit 2-4, og `CONTRIBUTING.md`. Det gentages ikke her.

## Reviews
- Reviewer bruger tjeklisten i PR-skabelonen.
- Mål: en PR får review inden for 24 timer.
- Flemming er vores eneste kontakt til klubben. Ved hvert sprint review viser vi systemet til ham og får feedback på, om det løser klubbens behov.
- Brugertest (R4): Flemming afprøver nye eller ændrede skærmbilleder ved sprint review. Kan han få en instruktør eller et medlem til at prøve dem, gør vi det, og feedbacken skrives som issues.

## Test
- **Unit tests** af service-laget, hvor forretningslogikken ligger, fx at bæltegraden opdateres ved en graduering. Inputvalidering ligger i service-metoden og testes der.
- **Repository-tests** med H2 for egne queries.
- **Controller-tests (integrationstests)** med Spring Boots testværktøjer for alle endpoints: succeskode, 400 ved ugyldigt input (valideringsfejl fra servicen oversættes af `ApiExceptionHandler`) og 404 ved ukendt id.
- **Adgangstests (R10):** Alle endpoints med adgangsstyring testes for tilladt rolle (200), forkert rolle (403) og ikke logget ind (401). Alle kontoroller testes, også `TABLET` (fx ved indtjekning). Fordi CSRF-beskyttelse er slået til, sendes skrivende kald i tests med CSRF-token (`csrf()`), så en 403 skyldes rollen og ikke manglende token.
- **Accepttest:** En anden end udvikleren tjekker storyens acceptkriterier, mens storyen står i In review, før den flyttes til Done.
- **Regressionstest:** Før hver baseline og før aflevering køres hele testsuiten, og de vigtigste brugerforløb gennemgås manuelt.
- **CI:** GitHub Actions kører `./mvnw verify` på hver pull request. Grønt resultat er krav for at merge (required status check i rulesettet, ud over kravet om ét approval). CI sættes op og afprøves tidligt i projektet.
- **Mobil og tablet:** Alle sider tjekkes i browserens enhedsvisning og på en rigtig telefon. Indtjekningen testes også på en tablet.
- **Testdata:** Kun opdigtede data, som lægges i `InitData`. Rigtige medlemsdata bruges aldrig i test.

## Fejlhåndtering
Fejl oprettes som issues på GitHub med labelen `bug`. Den, der opretter fejlen, foreslår en alvorlighed, og Product Owner bekræfter og prioriterer den i backloggen sammen med stories.

| Alvor | Betydning |
|---|---|
| Kritisk | Systemet virker ikke, eller data kan ses af uvedkommende |
| Høj | En story i sprintet virker ikke |
| Lav | Kosmetisk |

- Kritiske fejl og fejl, der blokerer sprint goal, rettes med det samme.
- Rettelsen laves på en `fix/`-branch, og hver rettet fejl får en test, så den ikke vender tilbage.
- Fejlen får enten labelen `found-by-team` eller `found-by-customer`, så vi kan tælle E og D i DRE.

## Metrikker
Vi følger antal fejl pr. sprint og beregner Defect Removal Efficiency:

DRE = E / (E + D)

E er fejl, vi finder før sprint review, og D er fejl, kunden finder ved sprint review eller bagefter. Målet er DRE på mindst 80 %.

Vi følger også:
- hvor lang tid en pull request venter på review (mål: højst 24 timer),
- testresultater i GitHub Actions og funktioner, der mangler tests eller gentagne gange fejler (overvågning af R8).

Tallene gennemgås ved hver retrospective. Ligger de under målene, aftaler vi en konkret forbedring.

## Ansvar
Hele teamet har ansvar for kvaliteten. Scrum Master sikrer, at Definition of Done og reviews overholdes. Product Owner bekræfter og prioriterer fejl.
