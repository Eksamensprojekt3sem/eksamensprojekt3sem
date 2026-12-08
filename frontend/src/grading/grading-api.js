import {getJSON, sendJSON} from "../common/api.js";

export function getGradings(memberId) {
    return getJSON("/api/members/" + memberId + "/gradings");
}

export function createGrading(memberId, data) {
    return sendJSON("POST", "/api/members/" + memberId + "/gradings", data);
}