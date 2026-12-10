import {enterAuthLayout} from "../auth/login-page.js";
import {createTiles, createNamesHeader, createNames, createHelp, createFooter, showPick, hidePick, createConfirmation} from "./checkin.js";
import {router} from "../common/router.js";

// Skærmen hvor man kan se dagens træninger
export function CheckInPage() {
    enterAuthLayout();

    const title = document.createElement("h1");
    title.textContent = "Dagens træninger";

    const lead = document.createElement("p");
    lead.className = "checkin-lead";
    lead.textContent = "Tjek ind er åbent fra 30 minutter før start til 30 minutter efter slut.";

    const main = document.createElement("main");
    main.className = "checkin-main";
    main.append(title, lead, createTiles());

    const page = document.createElement("section");
    page.className = "checkin";
    page.append(createTopbar(), main);

    return page;
}

// Skærmen hvor man kan vælge navn
export function CheckInNamesPage() {
    enterAuthLayout();

    let picked = null;

    const footer = createFooter(() => showDone(page, picked));

    const page = document.createElement("section");
    page.className = "checkin";

    const main = document.createElement("main");
    main.className = "checkin-main";
    main.append(
        createNamesHeader(),
        createNames(person => {
            picked = person;

            // hvis en person er valgt, sæt klassen has-pick på, så personen bliver markeret, og den viser footer
            if (person) {
                showPick(footer, person);
                page.classList.add("has-pick");
            } else {
                // den fjerner footer og klassen has-pick
                hidePick(footer);
                page.classList.remove("has-pick");
            }
        }),
        // hjælpe sætningen
        createHelp()
    );

    page.append(createTopbar(), main, footer);
    return page;
}

function showDone(page, person) {
    const topbar = page.querySelector(".checkin-topbar");

    page.classList.remove("has-pick");
    page.classList.add("checkin--done");

    page.replaceChildren(topbar, createConfirmation(person, () => {
        page.replaceWith(CheckInNamesPage());
        router.updatePageLinks();
    }));
}

// Topbaren
function createTopbar() {
    const logo = document.createElement("img");
    logo.className = "brand-mark";
    logo.src = "/img/hokuto-kai-maerke.svg";
    logo.alt = "";

    const sub = document.createElement("span");
    sub.className = "brand-sub";
    sub.textContent = "Tjek ind";

    const name = document.createElement("span");
    name.className = "brand-name";
    name.append("Hokuto-Kai", sub);

    const brand = document.createElement("div");
    brand.className = "checkin-brand";
    brand.append(logo, name);

    const header = document.createElement("header");
    header.className = "checkin-topbar";
    header.append(brand, createClock());

    return header;
}

function createClock() {
    const time = document.createElement("span");
    time.className = "checkin-time";

    const date = document.createElement("span");
    date.className = "checkin-date";

    function update() {
        const now = new Date();
        // viser klokken som TT:MM
        time.textContent = now.toLocaleTimeString("da-DK", {hour: "2-digit", minute: "2-digit"});

        // viser dagen som fx "Torsdag 10. december"
        const text = now.toLocaleDateString("da-DK", {weekday: "long", day: "numeric", month: "long"});
        date.textContent = text.charAt(0).toUpperCase() + text.slice(1);
    }

    update();

    // opdatere hvad klokken er, funktionen bliver kørt hvert sekund (1000ms)
    const timer = setInterval(() => {
        // hvis uret ikke er på siden mere, så stopper den, så den ikke kører mere
        if (!time.isConnected) {
            clearInterval(timer);
            return;
        }
        update();
    }, 1000);

    const clock = document.createElement("div");
    clock.className = "checkin-clock";
    clock.append(time, date);

    return clock;
}