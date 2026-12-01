import {sendJSON} from "../common/api.js";


export function register(data) {
    return sendJSON("POST", "/api/register", data, false);
}