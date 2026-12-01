import {getJSON} from "../common/api.js";

// Henter ét medlem: { id, firstName, lastName, beltGrade }
export function fetchMember(id) {
    return getJSON("/api/members/" + id);
}