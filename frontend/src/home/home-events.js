import {fetchEventsThisAndNextMonth} from "./home-api.js";
import {formatEventType} from "../event/event-types.js";
import {router} from "../common/router.js";

const MAX_EVENTS = 5;

// Fylder kortet "Kommende events": de næste events fra nu af
export async function fillUpcomingEvents(body) {
    const status = document.createElement("p");
    status.className = "text-muted";
    status.textContent = "Henter events...";
    body.append(status);

    let events;

    try {
        events = await fetchEventsThisAndNextMonth();
    } catch (error) {
        status.className = "error";
        status.textContent = error.message;
        return;
    }

    const upcoming = pickUpcoming(events, new Date());

    if (upcoming.length === 0) {
        status.textContent = "Ingen kommende events.";
        return;
    }

    status.remove();
    body.append(buildList(upcoming));

    // Linkene er lavet efter Navigo startede, så de skal gøres kendt
    router.updatePageLinks();
}

// Events der ikke er startet endnu, sorteret efter starttidspunkt, de første "max"
export function pickUpcoming(events, now, max = MAX_EVENTS) {
    return events
        .filter((event) => new Date(event.startsAt) >= now)
        .sort((a, b) => a.startsAt.localeCompare(b.startsAt))
        .slice(0, max);
}

// "tir. 16. dec. 17:00" ud fra "2026-12-16T17:00:00"
export function formatWhen(startsAt) {
    const date = new Date(startsAt);

    const day = date.toLocaleDateString("da-DK", {weekday: "short", day: "numeric", month: "short"});

    return day + " " + startsAt.slice(11, 16);
}

function buildList(events) {
    const list = document.createElement("ul");
    list.className = "list";

    for (const event of events) {
        const item = document.createElement("li");
        item.className = "list__item";

        const main = document.createElement("div");
        main.className = "list__main";

        const link = document.createElement("a");
        link.className = "member__name";
        link.href = "/events/" + event.id;
        link.setAttribute("data-navigo", "");
        link.textContent = event.title;

        const when = document.createElement("div");
        when.className = "member__sub";
        when.textContent = formatWhen(event.startsAt);

        main.append(link, when);

        const badge = document.createElement("span");
        badge.className = "badge";
        badge.textContent = formatEventType(event.type);

        item.append(main, badge);
        list.append(item);
    }

    return list;
}
