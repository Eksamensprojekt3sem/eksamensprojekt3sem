import {getJSON} from "../common/api.js";

export function getTeams() {
    return getJSON("/api/teams");
}

export function getTeam(id) {
    return getJSON(`/api/teams/${id}`);
}

export function getUnassignedMembers() {
    return getJSON("/api/teams/unassigned-members");
}

export function getInstructorCandidates(id) {
    return getJSON(`/api/teams/${id}/instructor-candidates`);
}