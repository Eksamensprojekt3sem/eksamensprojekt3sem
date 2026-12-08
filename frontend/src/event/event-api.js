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

export function createEvent(type, teamId, title, startsAt, endsAt, registrationMode) {
    return sendJSON("POST", "/api/events",
        {type: type, teamId: teamId, title: title, startsAt: startsAt, endsAt: endsAt, registrationMode: registrationMode});
}