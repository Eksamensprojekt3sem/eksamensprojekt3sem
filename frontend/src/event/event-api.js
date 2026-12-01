import {getJSON} from "../common/api.js";

export function fetchEvents(year, month, type, team) {
    const params = new URLSearchParams({ year, month });
    if(type) {
        params.set("type", type);
    }

    if(team) {
        params.set("team", team);
    }

    return getJSON(`/api/events?${params}`);
}