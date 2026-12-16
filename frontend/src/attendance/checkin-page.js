import {buildAlert, enterAuthLayout} from "../auth/login-page.js";
import {createTiles, createNamesHeader, createNames, createHelp, createFooter, showPick, hidePick, createConfirmation, createBackLink} from "./checkin.js";
import {fetchCheckInEvents, fetchCheckInMembers, checkIn} from "./attendance-api.js";
import {router} from "../common/router.js";

// Hvor tit listerne hentes igen. Så opdateres et vindue, der åbner eller lukker, uden at nogen rører tabletten
const REFRESH_SECONDS = 60;

// Kører load hvert minut, til elementet ikke er på siden mere
function refreshEveryMinutes(element, load) {
    const timer = setInterval(() => {
        if(!element.isConnected) {
            clearInterval(timer);
            return;
        }

        load();
    }, REFRESH_SECONDS * 1000);
}

function createError(message) {
    const alert = buildAlert("Noget gik galt", message);
    alert.box.hidden = false;
    return alert.box;
}

// Skærmen hvor man kan se dagens træninger
export async function CheckInPage() {
    enterAuthLayout();

    const title = document.createElement("h1");
    title.textContent = "Dagens træninger";

    const lead = document.createElement("p");
    lead.className = "checkin-lead";
    lead.textContent = "Tjek ind er åbent fra 30 minutter før start til 30 minutter efter slut.";

    const content = document.createElement("div");

    const main = document.createElement("main");
    main.className = "checkin-main";
    main.append(title, lead, content);

    const page = document.createElement("section");
    page.className = "checkin";
    page.append(createTopbar(), main);

    async function load() {
        try {
            content.replaceChildren(createTiles(await fetchCheckInEvents()));
            router.updatePageLinks();
        } catch (error) {
            if (error.status !== 401) {
                content.replaceChildren(createError(error.message));
            }
        }
    }

    await load();
    refreshEveryMinutes(content, load);

    return page;
}

// Skærmen hvor man kan vælge navn
export async function CheckInNamesPage({id}) {
    enterAuthLayout();

    let event = null;
    let picked = null;

    const page = document.createElement("section");
    page.className = "checkin";

    const failure = buildAlert("Kunne ikke tjekke ind", "");

    const content = document.createElement("div");

    const main = document.createElement("main");
    main.className = "checkin-main";
    main.append(failure.box, content);

    const footer = createFooter(confirm);

    page.append(createTopbar(), main, footer);

    function onPick(person) {
        picked = person;
        failure.box.hidden = true;

        if (person) {
            showPick(footer, person);
            page.classList.add("has-pick");
        } else {
            hidePick(footer);
            page.classList.remove("has-pick");
        }
    }

    async function load() {
        try {
            const events = await fetchCheckInEvents();
            const members = await fetchCheckInMembers(id);
            event = events.find(e => String(e.id) === id);

            if (!event) {
                content.replaceChildren(createBackLink(), createError("Træningen findes ikke i dag."));
                router.updatePageLinks();
                return;
            }

            onPick(null);
            content.replaceChildren(createNamesHeader(event, members), createNames(members, onPick), createHelp());
            router.updatePageLinks();
        } catch (error) {
            if (error.status !== 401) {
                content.replaceChildren(createBackLink(), createError(error.message));
                router.updatePageLinks();
            }
        }
    }

    async function confirm() {
        const button = footer.querySelector(".checkin-confirm");
        button.disabled = true;
        failure.box.hidden = true;

        try {
            await checkIn(id, picked.memberId);
            showDone(page, picked, event, async () => {
                page.replaceWith(await CheckInNamesPage({id}));
                router.updatePageLinks();
            });
        } catch (error) {
            if (error.status === 401) {
                return;
            }

            if (error.status === 409) {
                await load(); // personen står nu som tjekket ind
            }

            failure.text.textContent = error.status === 409 ? "Du er allerede tjekket ind" : error.message;
            failure.box.hidden = false;
            failure.box.scrollIntoView();
        } finally {
            button.disabled = false;
        }
    }

    await load();

    refreshEveryMinutes(content, () => {
        if (!picked) {
            load();
        }
    });

    return page;
}

function showDone(page, person, event, onDone) {
    const topbar = page.querySelector(".checkin-topbar");

    page.classList.remove("has-pick");
    page.classList.add("checkin--done");

    page.replaceChildren(topbar, createConfirmation(person, event, onDone));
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