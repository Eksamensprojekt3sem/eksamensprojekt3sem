import {getJSON} from "../common/api.js";

export function getGradings(memberId) {
    return getJSON("/api/members/" + memberId + "/gradings");
}