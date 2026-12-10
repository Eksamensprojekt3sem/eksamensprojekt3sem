import {createIcon} from "../common/router.js";
import {formatBelt, getBeltColor} from "../member/member-belt.js";

// Test træninger så man kan se hvordan de forskellige tilstande ser ud
const trainings = [
    {id: 1, title: "Børnetræning", sub: "Børn 8–12", time: "17.00–18.00", status: "CLOSED", label: "Lukket"},
    {id: 2, title: "Ungdomstræning", sub: "Træning for unge gutter og gutinder", time: "18.00–19.00", status: "OPEN"},
    {id: 3, title: "Voksentræning", sub: "Voksne", time: "19.30–21.00", status: "OPENS_LATER", label: "Åbner 19.00"}
];

// De forskellige ikoner der bliver brugt hvis en træning ikke er OPEN
const statusIcons = {
    CLOSED: "i-lock",
    OPENS_LATER: "i-clock"
};

// Test navne så man kan se hvordan griddet ser ud
const names = [
    {name: "Anna K.", beltGrade: "KYU_6", checkedIn: false},
    {name: "Emma J.", beltGrade: "KYU_7", checkedIn: false},
    {name: "Frida L.", beltGrade: "KYU_8", checkedIn: true},
    {name: "Ida H.", beltGrade: "KYU_7", checkedIn: false},
    {name: "Jonas B.", beltGrade: "KYU_5", checkedIn: false},
    {name: "Kasper D.", beltGrade: "KYU_6", checkedIn: false},
    {name: "Mads A.", beltGrade: "KYU_5", checkedIn: false},
    {name: "Noah B.", beltGrade: "KYU_6", checkedIn: false},
    {name: "Oskar P.", beltGrade: "KYU_9", checkedIn: true},
    {name: "Sara N.", beltGrade: "KYU_1", checkedIn: false},
    {name: "Sofie M.", beltGrade: "KYU_8", checkedIn: false},
    {name: "Victor R.", beltGrade: "KYU_4", checkedIn: false}
];

// Laver en tile for hver træning, hvis der ingen træning er viser den en besked
export function createTiles() {
    if (trainings.length === 0) {
        const empty = document.createElement("p");
        empty.className = "checkin-empty";
        empty.textContent = "Ingen træninger i dag";
        return empty;
    }

    const list = document.createElement("ul");
    list.className = "checkin-tiles";

    // Løber igennem alle træninger og laver én tile for hver
    for (const training of trainings) {
        const item = document.createElement("li");
        item.append(createTile(training));
        list.append(item);
    }

    return list;
}

// Hvert enkel tile, for en enkel træning
function createTile(training) {
    const card = document.createElement("div");
    card.className = "checkin-tile";

    // Hvis træningen ikke er åben får den et andet udseende
    if (training.status !== "OPEN") {
        card.classList.add("checkin-tile--off");
    }

    // Viser trænings tiden
    const time = document.createElement("span");
    time.className = "checkin-tile__time";
    time.textContent = training.time;

    // Viser titlen på træningen
    const title = document.createElement("h2");
    title.className = "checkin-tile__name";
    title.textContent = training.title;

    const sub = document.createElement("p");
    sub.className = "checkin-tile__sub";
    sub.textContent = training.sub;

    const middle = document.createElement("div");
    middle.className = "checkin-tile__main";
    middle.append(title, sub);

    card.append(time, middle, createStatus(training));
    return card;
}

// Højre side af kortet: knap hvis åbent, ellers en pille
function createStatus(training) {
    // Hvis den er OPEN så viser den en knap som linker hen til den specifikke træning
    if (training.status === "OPEN") {
        const button = document.createElement("a");
        button.className = "checkin-tile__go";

        // Test, så man kan se et preview af hvordan det skal se ud
        button.href = "/checkin/1";
        button.setAttribute("data-navigo", "");
        button.append("Tjek ind", createIcon("i-arrow-right"));
        return button;
    }

    // Hvis den ikke er OPEN, så viser den en pille med ikonet der passer til statusen
    const pill = document.createElement("span");
    pill.className = "checkin-pill";
    pill.append(createIcon(statusIcons[training.status]), training.label);

    if (training.status === "OPENS_LATER") {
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

// Øverste række: tilbage-knap, titel og tid, antal tjekket ind
export function createNamesHeader() {
    // Tilbage knappen
    const back = document.createElement("a");
    back.className = "checkin-back";
    back.href = "/checkin";
    back.setAttribute("data-navigo", "");
    back.append(createIcon("i-arrow-left"), "Træninger");

    const title = document.createElement("h1");
    title.textContent = "Ungdomstræning";

    const lead = document.createElement("p");
    lead.className = "checkin-lead";
    lead.textContent = "18.00 – 19.00";

    const text = document.createElement("div");
    text.className = "checkin-head__text";
    text.append(title, lead);

    const count = document.createElement("span");
    count.className = "checkin-pill checkin-pill--active";
    count.append(createIcon("i-check-circle"), "2 af 12 er tjekket ind");

    const head = document.createElement("div");
    head.className = "checkin-head";
    head.append(back, text, count);

    return head;
}

// Griddet med navneknapper. onPick kaldes med den valgte person, eller null ved fravalg
export function createNames(onPick) {
    const list = document.createElement("ul");
    list.className = "checkin-names";

    let selected = null;

    for (const person of names) {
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
    button.append(person.name);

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
    picked.textContent = person.name;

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
export function createConfirmation(person, onDone) {
    const ring = document.createElement("div");
    ring.className = "checkin-ring";
    ring.append(createIcon("i-check"));

    const heading = document.createElement("h1");
    heading.textContent = "Du er tjekket ind";

    const name = document.createElement("p");
    name.className = "checkin-done__name";
    name.textContent = person.name;

    // Tidspunktet for check-in, fx "18.24"
    const now = new Date().toLocaleTimeString("da-DK", {hour: "2-digit", minute: "2-digit"});
    const where = document.createElement("p");
    where.className = "checkin-done__where";
    where.textContent = "Ungdomstræning · " + now;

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