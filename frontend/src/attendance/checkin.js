import {createIcon} from "../common/router.js";
import {formatBelt, getBeltColor} from "../member/member-belt.js";

// De forskellige ikoner der bliver brugt hvis en træning ikke er OPEN
const statusIcons = {
    CLOSED: "i-lock",
    OPENS_LATER: "i-clock"
};

function formatTime(value) {
    return new Date(value).toLocaleTimeString("da-DK", {hour: "2-digit", minute: "2-digit"});
}

export function formatTimeRange(event) {
    if (!event.endsAt) {
        return formatTime(event.startsAt);
    }

    return formatTime(event.startsAt) + " – " + formatTime(event.endsAt);
}

function getStatus(event) {
    if (event.open) {
        return {name: "OPEN"};
    }

    const opensAt = new Date(new Date(event.startsAt).getTime() - 30 * 60 * 1000);

    if (opensAt > new Date()) {
        return {name: "OPENS_LATER", label: "Åbner " + formatTime(opensAt)};
    }

    return {name: "CLOSED", label: "Lukket"};
}

// Laver en tile for hver træning, hvis der ingen træning er viser den en besked
export function createTiles(events) {
    if (events.length === 0) {
        const empty = document.createElement("p");
        empty.className = "checkin-empty";
        empty.textContent = "Ingen træninger i dag";
        return empty;
    }

    const list = document.createElement("ul");
    list.className = "checkin-tiles";

    // Løber igennem alle træninger og laver én tile for hver
    for (const event of events) {
        const item = document.createElement("li");
        item.append(createTile(event));
        list.append(item);
    }

    return list;
}

// Hvert enkel tile, for en enkel træning
function createTile(event) {
    const status = getStatus(event);

    const card = document.createElement("div");
    card.className = "checkin-tile";

    if (status.name !== "OPEN") {
        card.classList.add("checkin-tile--off");
    }

    const time = document.createElement("span");
    time.className = "checkin-tile__time";
    time.textContent = formatTimeRange(event);

    const title = document.createElement("h2");
    title.className = "checkin-tile__name";
    title.textContent = event.title;

    const middle = document.createElement("div");
    middle.className = "checkin-tile__main";
    middle.append(title);

    card.append(time, middle, createStatus(event, status));
    return card;
}

// Højre side af kortet: knap hvis åbent, ellers en pille
function createStatus(event, status) {
    // Hvis den er OPEN så viser den en knap som linker hen til den specifikke træning
    if (status.name === "OPEN") {
        const button = document.createElement("a");
        button.className = "checkin-tile__go";

        button.href = "/checkin/" + event.id;
        button.setAttribute("data-navigo", "");
        button.append("Tjek ind", createIcon("i-arrow-right"));
        return button;
    }

    // Hvis den ikke er OPEN, så viser den en pille med ikonet der passer til statusen
    const pill = document.createElement("span");
    pill.className = "checkin-pill";
    pill.append(createIcon(statusIcons[status.name]), status.label);

    if (status.name === "OPENS_LATER") {
        pill.classList.add("checkin-pill--pending");
    }

    return pill;
}

// Bæltegrad som badge, fx "6. Kyu"
function createBelt(beltGrade) {
    const badge = document.createElement("span");
    badge.className = "badge belt " + getBeltColor(beltGrade);
    badge.textContent = formatBelt(beltGrade);
    return badge;
}

export function createBackLink() {
    const back = document.createElement("a");
    back.className = "checkin-back";
    back.href = "/checkin";
    back.setAttribute("data-navigo", "");
    back.append(createIcon("i-arrow-left"), "Træninger");
    return back;
}

// Øverste række: tilbage-knap, titel og tid, antal tjekket ind
export function createNamesHeader(event, members) {
    const title = document.createElement("h1");
    title.textContent = event.title;

    const lead = document.createElement("p");
    lead.className = "checkin-lead";
    lead.textContent = formatTimeRange(event);

    const text = document.createElement("div");
    text.className = "checkin-head__text";
    text.append(title, lead);

    const done = members.filter(member => member.checkedIn).length;
    const count = document.createElement("span");
    count.className = "checkin-pill checkin-pill--active";
    count.append(createIcon("i-check-circle"), done + " af " + members.length + " er tjekket ind");

    const head = document.createElement("div");
    head.className = "checkin-head";
    head.append(createBackLink(), text, count);
    return head;
}

// Griddet med navneknapper. onPick kaldes med den valgte person, eller null ved fravalg
export function createNames(members, onPick) {
    if (members.length === 0) {
        const empty = document.createElement("p");
        empty.className = "checkin-empty";
        empty.textContent = "Ingen er tilmeldt denne træning";
        return empty;
    }

    const list = document.createElement("ul");
    list.className = "checkin-names";

    let selected = null;

    for (const person of members) {
        const button = createName(person);

        if (!person.checkedIn) {
            button.addEventListener("click", () => {
                // Tryk på den, der allerede er valgt: fravælg
                if (selected === button) {
                    button.classList.remove("is-selected");
                    selected = null;
                    onPick(null);
                    return;
                }

                if (selected) {
                    selected.classList.remove("is-selected");
                }

                button.classList.add("is-selected");
                selected = button;

                onPick(person);
            });
        }

        const item = document.createElement("li");
        item.append(button);
        list.append(item);
    }

    return list;
}

function createName(person) {
    const button = document.createElement("button");
    button.className = "checkin-name";
    button.type = "button";
    button.append(person.displayName);

    if (person.checkedIn) {
        button.classList.add("checkin-name--done");

        const done = document.createElement("small");
        done.append(createIcon("i-check"), "Tjekket ind");
        button.append(done);
    } else {
        button.append(createBelt(person.beltGrade), createIcon("i-check-circle"));
    }

    return button;
}

export function createHelp() {
    const help = document.createElement("p");
    help.className = "checkin-help";
    help.append(
        createIcon("i-info"),
        "Kan du ikke finde dit navn? Du skal være tilmeldt træningen for at tjekke ind. Spørg en instruktør."
    );

    return help;
}

// Nederste bjælke: skjult, indtil nogen er valgt. onConfirm kører ved tryk på Tjek ind
export function createFooter(onConfirm) {
    const pick = document.createElement("div");
    pick.className = "checkin-pick";

    const button = document.createElement("button");
    button.className = "checkin-confirm";
    button.type = "button";
    button.textContent = "Tjek ind";
    button.addEventListener("click", onConfirm);

    const foot = document.createElement("footer");
    foot.className = "checkin-foot";
    foot.append(pick, button);

    return foot;
}

// Viser den valgte person i bjælken og får den til at glide frem
export function showPick(footer, person) {
    const label = document.createElement("span");
    label.textContent = "Du har valgt";

    const picked = document.createElement("b");
    picked.textContent = person.displayName;

    footer.querySelector(".checkin-pick").replaceChildren(label, picked, createBelt(person.beltGrade));
    footer.classList.add("is-visible");
}

// Skjuler bjælken igen, når ingen er valgt
export function hidePick(footer) {
    footer.classList.remove("is-visible");
}

// Antal sekunder bekræftelsen vises, før tabletten går tilbage
const CONFIRMATION_SECONDS = 2;

// Skærm 19: bekræftelse. onDone kører ved Færdig eller når nedtællingen er slut
export function createConfirmation(person, event, onDone) {
    const ring = document.createElement("div");
    ring.className = "checkin-ring";
    ring.append(createIcon("i-check"));

    const heading = document.createElement("h1");
    heading.textContent = "Du er tjekket ind";

    const name = document.createElement("p");
    name.className = "checkin-done__name";
    name.textContent = person.displayName;

    // Tidspunktet for check-in, fx "18.24"
    const now = new Date().toLocaleTimeString("da-DK", {hour: "2-digit", minute: "2-digit"});
    const where = document.createElement("p");
    where.className = "checkin-done__where";
    where.textContent = event.title + " · " + now;

    const button = document.createElement("button");
    button.className = "checkin-done__button";
    button.type = "button";
    button.textContent = "Færdig";

    // Nedtællingsbjælken: tømningen laver CSS, men varigheden sættes her
    const fill = document.createElement("span");
    fill.style.animationDuration = CONFIRMATION_SECONDS + "s";

    const countdown = document.createElement("div");
    countdown.className = "checkin-countdown";
    countdown.append(fill);

    const hint = document.createElement("p");
    hint.className = "checkin-done__hint";

    const main = document.createElement("main");
    main.className = "checkin-done";
    main.append(ring, heading, name, where, button, countdown, hint);

    // Nedtælling: viser hvor mange sekunder der er tilbage
    let remaining = CONFIRMATION_SECONDS;

    function updateHint() {
        hint.textContent = "Tabletten går tilbage til listen om " + remaining + (remaining === 1 ? " sekund." : " sekunder.");
    }

    updateHint();

    const timer = setInterval(() => {
        // Siden er forladt, så stop
        if (!main.isConnected) {
            clearInterval(timer);
            return;
        }

        remaining--;

        // Tiden er gået: stop og gå tilbage
        if (remaining === 0) {
            clearInterval(timer);
            onDone();
            return;
        }

        updateHint();
    }, 1000);

    button.addEventListener("click", () => {
        clearInterval(timer);
        onDone();
    });

    return main;
}