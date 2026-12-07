import {getJSON} from "../common/api.js";

export function getTeams() {
    return getJSON("/api/teams");
}