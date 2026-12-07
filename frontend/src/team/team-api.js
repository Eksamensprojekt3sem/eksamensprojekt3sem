import {getJSON, sendJSON} from "../common/api.js";

export function getTeams() {
    return getJSON("/api/teams");
}

export function createTeam(data) {
    return sendJSON("POST", "/api/teams", data);
}