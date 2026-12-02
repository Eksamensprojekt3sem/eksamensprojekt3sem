import { showMonth } from "./event-calendar.js";
import {createIcon} from "../common/router.js";
import {initEventFilter} from "./event-filter.js";
import {initMonthNavigation} from "./event-month-nav.js";

const EVENT_TYPES = [
    { value: "", label: "Alle typer" },
    { value: "TRAINING", label: "Træning" },
    { value: "GATHERING", label: "Arrangement" },
    { value: "TOURNAMENT", label: "Stævne" },
    { value: "GRADING", label: "Graduering" },
];

const WEEKDAYS = ["Man", "Tir", "Ons", "Tor", "Fre", "Lør", "Søn"];

function createEl(tag, className, text) {
    const el = document.createElement(tag);
    if (className) el.className = className;
    if (text !== undefined) el.textContent = text;
    return el;
}

function createNavButton(id, symbol) {
    const button = createEl("button", "btn btn--outline btn--icon", symbol);
    button.type = "button";
    button.id = id;
    return button;
}

function createFilter(id, labelText, options, disabled = false) {
    const field = createEl("div", "form-field");

    const label = createEl("label", "label", labelText);
    label.htmlFor = id;

    const select = createEl("select", "select");
    select.id = id;
    select.name = id;
    select.disabled = disabled;

    for (const option of options) {
        const optionEl = createEl("option", null, option.label);
        optionEl.value = option.value;
        select.appendChild(optionEl);
    }

    field.append(label, select);
    return field;
}

export function EventCalendarPage() {
    const page = createEl("section");

    const header = createEl("header", "page-header");
    const title = createEl("h1", null, "Kalender");

    const createLink = createEl("a", "btn btn--primary event-calendar-create");
    createLink.id = "event-calendar-create-link";
    createLink.href = "/events/new";
    createLink.hidden = true;
    createLink.append(createIcon("i-plus"), "Opret event");

    header.append(title);

    // Måned-navigation
    const head = createEl("div", "calendar__head");
    const prevButton = createNavButton("event-calendar-prev", "‹");
    const monthTitle = createEl("h2", "calendar__title");
    monthTitle.id = "event-calendar-month";
    const nextButton = createNavButton("event-calendar-next", "›");
    head.append(prevButton, monthTitle, nextButton);

    // Filtre
    const filters = createEl("div", "filters event-calendar-filters");
    filters.append(
        createFilter("event-calendar-type", "Eventtype", EVENT_TYPES),
        createFilter("event-calendar-team", "Hold", [{ value: "", label: "Kommer senere" }], true), createLink
    );

    // Fejlbesked
    const error = createEl("p", "error");
    error.id = "event-calendar-error";
    error.setAttribute("role", "alert");
    error.hidden = true;

    // Gitter: ugedage
    const card = createEl("section", "card card--flush event-calendar-card");

    const grid = createEl("div", "calendar__grid event-calendar-grid");
    grid.id = "event-calendar-grid";
    for (const name of WEEKDAYS) {
        grid.appendChild(createEl("div", "calendar__dow", name));
    }
    card.appendChild(grid);

    page.append(header, head, filters, error, card);

    const now = new Date();
    showMonth(now.getFullYear(), now.getMonth() + 1, null, null);

    initEventFilter(page);

    initMonthNavigation(page);

    return page;
}