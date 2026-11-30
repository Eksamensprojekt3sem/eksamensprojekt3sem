import { getJSON } from "../common/api.js";

export async function fetchMe(){
    return getJSON("/api/me");
}