import {
    fetchEvent,
    fetchMyRegistrations,
    fetchParticipants,
    registerForEvent,
    cancelRegistration
} from "./event-api.js";

import {
    renderMyRegistration,
    renderParticipants
} from "./event-registration.js";
import {renderEventDetail, renderEventNotFound} from "./event-detail.js";


export function EventPage({id}) {
    const page = document.createElement("div");
    showEvent(page, id);

    return page;
}

async function showEvent(page, id) {
    try {
        const event = await fetchEvent(id);
        const detail = renderEventDetail(event);
        page.replaceChildren(detail);

        const registrationSection = document.createElement("div");
        registrationSection.className = "stack stack--lg";

        detail.querySelector(".grid--2").append(registrationSection);

        try {
            await showRegistrations(registrationSection, event);
        } catch (error) {
            const message = document.createElement("p");
            message.className = "error-msg";
            message.textContent = error.message;
            registrationSection.replaceChildren(message);
        }
    }
    catch(error) {
        if (error.status === 404) {
            page.replaceChildren(renderEventNotFound());
        } else {
            const message = document.createElement("p");
            message.className = "error-msg";
            message.textContent = error.message;
            page.replaceChildren(message);
        }
    }
}

async function showRegistrations(section, event) {
    const [registrations, participants] = await Promise.all([
        fetchMyRegistrations(event.id),
        fetchParticipants(event.id)
    ]);

    const onAction = async (member) => {
        if (member.registered) {
            await cancelRegistration(event.id, member.memberId);
        } else {
            await registerForEvent(event.id, member.memberId);
        }

        await showRegistrations(section, event);
    };

    const cards = [];

    if (registrations.members.length > 0) {
        cards.push(
            renderMyRegistration(event, registrations, onAction)
        );
    }

    cards.push(renderParticipants(participants));

    section.replaceChildren(...cards);
}