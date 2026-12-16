import {getJSON, sendJSON} from "../common/api.js";

export function fetchEvents(year, month, type, team) {
    const params = new URLSearchParams({ year, month });
    if(type) {
        params.set("type", type);
    }

    if(team) {
        params.set("teamId", team);
    }

    return getJSON(`/api/events?${params}`);
}

export function createEvent(newEvent) {
    return sendJSON("POST", "/api/events", newEvent);
}

export function fetchEvent(id) {
    return getJSON(`/api/events/${id}`);
}

export function fetchParticipants(eventId) {
    return getJSON(`/api/events/${eventId}/participants`);
}

export function registerForEvent(eventId, memberId) {
    return sendJSON("POST", `/api/events/${eventId}/registrations`, {
        memberId
    });
}

export function cancelRegistration(eventId, memberId) {
    return sendJSON("DELETE",
        `/api/events/${eventId}/registrations/${memberId}`);
}

// Svaret er {open, members: [{memberId, firstName, lastName, registered}]}
export function fetchMyRegistrations(eventId) {
    return getJSON(`/api/events/${eventId}/my-registrations`);
}
