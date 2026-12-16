import {getJSON, sendJSON} from "../common/api.js";

export function fetchCheckInEvents() {
    return getJSON("/api/checkin/events");
}

export function fetchCheckInMembers(eventId) {
    return getJSON(`/api/checkin/events/${eventId}/members`);
}

export function checkIn(eventId, memberId) {
    return sendJSON("POST", `/api/checkin/events/${eventId}/members/${memberId}`);
}