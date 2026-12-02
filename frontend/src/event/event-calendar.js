import {fetchEvents} from "./event-api.js";
import {router} from "../common/router.js";
import {getUser} from "../common/session.js";

const MONTH_NAMES = ["Januar", "Februar", "Marts", "April", "Maj", "Juni", "Juli", "August", "September", "Oktober", "November", "December"];

let currentView = {year: null, month: null, type: null, team: null};

export function getCurrentView() {
    return {...currentView};
}

export async function showMonth(year, month, type, team) {
    try {
        const events = await fetchEvents(year, month, type, team);
        currentView = {year, month, type, team};

        hideError();
        showCreateLink();
        renderCalendar(year, month, events);
    } catch (error) {
        showError(error.message);
    }
}

function renderCalendar(year, month, events) {
    const grid = document.querySelector(".event-calendar-grid");
    const title = document.querySelector(".calendar__title");

    title.textContent = MONTH_NAMES[month - 1] + " " + year;

    grid.querySelectorAll(".calendar__day").forEach(el => el.remove());

    const firstWeekday = new Date(year, month - 1, 1).getDay();
    const emptyCells = (firstWeekday + 6) % 7;

    for (let i = 0; i < emptyCells; i++) {
        const div = document.createElement("div");
        div.className = "calendar__day calendar__day--out";
        grid.append(div);
    }

    const daysInMonth = new Date(year, month, 0).getDate();

    const eventsByDay = {};

    for (const event of events) {
        const day = Number(event.startsAt.slice(8, 10));

        if (!eventsByDay[day]) {
            eventsByDay[day] = [];
        }
        eventsByDay[day].push(event);
    }

    for (let day = 1; day <= daysInMonth; day++) {
        const cell = document.createElement("div");
        cell.className = "calendar__day";

        const num = document.createElement("span");
        num.className = "calendar__num";
        num.textContent = day.toString();

        cell.appendChild(num);
        const dayEvents = eventsByDay[day] ?? [];

        for (const event of dayEvents) {
            cell.appendChild(createEventLink(event));
        }
        grid.appendChild(cell);
    }

    const filledCells = emptyCells + daysInMonth;
    const trailingCells = (7 - (filledCells % 7)) % 7;

    for (let i = 0; i < trailingCells; i++) {
        const div = document.createElement("div");
        div.className = "calendar__day calendar__day--out";
        grid.append(div);
    }

    router.updatePageLinks();
}

function hideError() {
    const errorEl = document.querySelector("#event-calendar-error");
    errorEl.hidden = true;
}

function showError(error) {
    const errorEl = document.querySelector("#event-calendar-error");
    errorEl.textContent = error;
    errorEl.hidden = false;
}

function showCreateLink() {
    const link = document.querySelector("#event-calendar-create-link");

    const user = getUser();
    const roles = user ? user.roles : [];

    const mayCreate = roles.includes("ROLE_ADMIN") || roles.includes("ROLE_INSTRUCTOR");
    link.hidden = !mayCreate;
    if (mayCreate) {
        link.setAttribute("data-navigo", "");
    }
}

function createEventLink(event) {
    const a = document.createElement("a");
    a.className = "calendar__event calendar__event--" + event.type.toLowerCase();
    a.href = "/events/" + event.id;
    a.setAttribute("data-navigo", "");

    const title = document.createElement("div");
    title.textContent = event.title;

    const time = document.createElement("div");
    if (!event.endsAt) {
        time.textContent = event.startsAt.slice(11, 16);
    } else {
        time.textContent = event.startsAt.slice(11, 16) + " - " + event.endsAt.slice(11, 16);
    }

    a.append(title, time);
    return a;
}