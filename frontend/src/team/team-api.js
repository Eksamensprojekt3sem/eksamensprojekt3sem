import {getJSON, sendJSON} from "../common/api.js";

export function getTeams() {
    return getJSON("/api/teams");
}

export function getTeam(id) {
    return getJSON(`/api/teams/${id}`);
}

export function getAvailableMembers(id) {
    return getJSON(`/api/teams/${id}/available-members`);
}

export function getInstructorCandidates(id) {
    return getJSON(`/api/teams/${id}/instructor-candidates`);
}

export function createTeam(data) {
    return sendJSON("POST", "/api/teams", data);
}

export function addTeamMember(teamId, memberId) {
    return sendJSON("POST", "/api/teams/" + teamId + "/members", {memberId});
}

export function removeTeamMember(teamId, memberId) {
    return sendJSON("DELETE", "/api/teams/" + teamId + "/members/" + memberId);
}

export function addInstructor(teamId, memberId) {
    return sendJSON("POST", "/api/teams/" + teamId + "/instructors", {memberId});
}

export function removeInstructor(teamId, memberId) {
    return sendJSON("DELETE", "/api/teams/" + teamId + "/instructors/" + memberId);
}
