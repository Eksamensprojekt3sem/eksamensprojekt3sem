import {fetchEventsThisAndNextMonth} from "./home-api.js";
import {fetchMyRegistrations} from "../event/event-api.js";
import {formatEventType} from "../event/event-types.js";
import {formatWhen, pickUpcoming} from "./home-events.js";
import {router} from "../common/router.js";

// Så mange kommende events tjekkes for tilmelding, før vi giver op
const EVENTS_TO_CHECK = 10;

// Fylder kortet "Næste event": det første kommende event, brugeren er tilmeldt
export async function fillNextEvent(body) {
    const status = document.createElement("p");
    status.className = "text-muted";
    status.textContent = "Henter dit næste event...";
    body.append(status);

    let next;

    try {
        next = await findNextRegisteredEvent();
    } catch (error) {
        status.className = "error";
        status.textContent = error.message;
        return;
    }

    if (!next) {
        status.textContent = "Du er ikke tilmeldt nogen kommende events.";
        body.append(buildLink("/events", "Se kalenderen"));
        router.updatePageLinks();
        return;
    }

    status.remove();
    body.append(buildEvent(next));

    // Linkene er lavet efter Navigo startede, så de skal gøres kendt
    router.updatePageLinks();
}

// Går de kommende events igennem i rækkefølge og stopper ved det første med en tilmelding
async function findNextRegisteredEvent() {
    const events = await fetchEventsThisAndNextMonth();
    const upcoming = pickUpcoming(events, new Date(), EVENTS_TO_CHECK);

    // Alle spørgsmål sendes på én gang. En fejl på ét event bliver til null og springes over
    const answers = await Promise.all(
        upcoming.map((event) => fetchMyRegistrations(event.id).catch(() => null))
    );

    for (let i = 0; i < upcoming.length; i++) {
        const answer = answers[i];

        if (answer && answer.members.some((member) => member.registered)) {
            return upcoming[i];
        }
    }

    return null;
}

function buildEvent(event) {
    const box = document.createElement("div");
    box.className = "stack stack--sm";

    const link = buildLink("/events/" + event.id, event.title);
    link.className = "member__name";

    const when = document.createElement("div");
    when.className = "member__sub";
    when.textContent = formatWhen(event.startsAt);

    const badge = document.createElement("span");
    badge.className = "badge";
    badge.textContent = formatEventType(event.type);

    const registered = document.createElement("span");
    registered.className = "badge status--active";
    registered.textContent = "Tilmeldt";

    const badges = document.createElement("div");
    badges.className = "btn-group";
    badges.append(badge, registered);

    box.append(link, when, badges);
    return box;
}

function buildLink(path, text) {
    const link = document.createElement("a");
    link.href = path;
    link.setAttribute("data-navigo", "");
    link.textContent = text;
    return link;
}
