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

// Svaret er {open, members: [{memberId, firstName, lastName, registered}]}
export function fetchMyRegistrations(eventId) {
    return getJSON(`/api/events/${eventId}/my-registrations`);
}
