import {createIcon} from "../common/router.js";
import {formatEventType} from "./event-types.js";

const REGISTRATION_MODE_LABELS = {
    PRE_REGISTERED: "Tilmeldt fra start",
    SELF_SIGNUP: "Selvtilmelding",
    INSTRUCTOR_SELECTED: "Instruktøren udvælger"
};

export function renderEventDetail(event) {
    const page = document.createElement("div");
    page.className = "stack stack--lg";

    const layout = document.createElement("div");
    layout.className = "grid grid--2";
    layout.append(createInfoCard(event));

    page.append(createPageTop(event), layout);

    return page;
}

export function renderEventNotFound() {
    const page = document.createElement("div");
    page.className = "stack stack--lg";

    const message = document.createElement("p");
    message.className = "error-msg";
    message.textContent = "Eventet findes ikke";

    page.append(createBackLink(), message);

    return page;
}

function createPageTop(event) {

    const breadcrumbs = document.createElement("nav");
    breadcrumbs.className = "breadcrumbs";
    breadcrumbs.setAttribute("aria-label", "Brødkrummer");
    const crumbList = document.createElement("ol");

    const homeItem = document.createElement("li");
    const homeLink = document.createElement("a");
    homeLink.href = "/";
    homeLink.setAttribute("data-navigo", "");
    homeLink.textContent = "Oversigt";
    homeItem.append(homeLink);

    const calendarItem = document.createElement("li");
    const calendarLink = document.createElement("a");
    calendarLink.href = "/events";
    calendarLink.setAttribute("data-navigo", "");
    calendarLink.textContent = "Kalender";
    calendarItem.append(calendarLink);

    const currentItem = document.createElement("li");
    currentItem.setAttribute("aria-current", "page");
    currentItem.textContent = formatEventType(event.type);

    crumbList.append(homeItem, calendarItem, currentItem);
    breadcrumbs.append(crumbList);

    const header = document.createElement("header");
    header.className = "page-header";

    const heading = document.createElement("h1");
    heading.textContent = event.title;

    const badge = document.createElement("span");
    badge.className = "badge status--info";
    badge.textContent = formatEventType(event.type);

    const titleRow = document.createElement("div");
    titleRow.className = "event-title-row";
    titleRow.append(heading, badge);

    header.append(titleRow);

    const backLink = createBackLink();

    const top = document.createElement("div");
    top.append(breadcrumbs, backLink, header);

    return top;
}

function createInfoCard(event) {
    const card = document.createElement("div");
    card.className = "card";

    const header = document.createElement("div");
    header.className = "card__header";
    const title = document.createElement("h2");
    title.className = "card__title";
    title.textContent = "Om eventet";
    header.append(title);

    const body = document.createElement("div");
    body.className = "card__body stack";

    const list = document.createElement("dl");
    list.className = "meta-list";

    // Tidspunkt: start, og "- slut" hvis der er et sluttidspunkt
    let time = formatDateTime(event.startsAt);
    if (event.endsAt) {
        time = formatDateTime(event.startsAt) + " - " + formatTime(event.endsAt);
    }
    list.append(createInfoRow("Tidspunkt", time));

    // Hold: holdets navn, ellers "Hele klubben"
    let team = "Hele klubben";
    if (event.teamName) {
        team = event.teamName;
    }
    list.append(createInfoRow("Hold", team));

    list.append(createInfoRow("Timelding", REGISTRATION_MODE_LABELS[event.registrationMode]));

    // Tilmeldingsfrist: kun hvis den findes
    if (event.registrationDeadline) {
        list.append(createInfoRow("Tilmeldingsfrist", formatDateTime(event.registrationDeadline)));
    }

    body.append(list);

    // Beskrivelse: kun hvis den findes
    if (event.description) {
        const description = document.createElement("p");
        description.textContent = event.description;
        body.append(description);
    }

    card.append(header, body);
    return card;
}

function createInfoRow(label, value) {
    const row = document.createElement("div");

    const dt = document.createElement("dt");
    dt.textContent = label;

    const dd = document.createElement("dd");
    dd.textContent = value;

    row.append(dt, dd);
    return row;
}

function createBackLink() {
    const backLink = document.createElement("a");
    backLink.className = "btn btn--ghost btn--sm back-link";
    backLink.href = "/events";
    backLink.setAttribute("data-navigo", "");
    backLink.append(createIcon("i-arrow-left"), "Tilbage til kalender");
    return backLink;
}

function formatDateTime(value) {
    return new Date(value).toLocaleString("da-DK", {
        weekday: "long", day: "numeric", month: "long", hour: "2-digit", minute: "2-digit"
    });
}

function formatTime(value) {
    return new Date(value).toLocaleString("da-DK", {hour: "2-digit", minute: "2-digit"});
}