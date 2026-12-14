import {getJSON, sendJSON} from "../common/api.js";

// Henter ét medlem: { id, firstName, lastName, beltGrade }
export function fetchMember(id) {
    return getJSON("/api/members/" + id);
}

export function fetchMembers(name) {

    const params = new URLSearchParams();

    if (name && name.trim() !== "") {
        params.set("name", name.trim());
    }

    const query = params.toString();

    const url = query ? "/api/members?" + query : "/api/members";

    return getJSON(url);
}

export function fetchChildren() {
   return getJSON("/api/members/children");
}

export function createChild(data) {
    return sendJSON("POST", "/api/members/children", data);
}