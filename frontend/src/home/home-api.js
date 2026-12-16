import {getJSON} from "../common/api.js";
import {fetchEvents} from "../event/event-api.js";

export async function fetchMe(){
    return getJSON("/api/me");
}

// Event-API'et henter én måned ad gangen, så vi henter denne og næste måned
// og sorterer og afkorter bagefter (se home-events.js)
export async function fetchEventsThisAndNextMonth() {
    const now = new Date();
    const thisYear = now.getFullYear();
    const thisMonth = now.getMonth() + 1; // getMonth() starter på 0

    // Efter december kommer januar i næste år
    const nextYear = thisMonth === 12 ? thisYear + 1 : thisYear;
    const nextMonth = thisMonth === 12 ? 1 : thisMonth + 1;

    const [thisList, nextList] = await Promise.all([
        fetchEvents(thisYear, thisMonth),
        fetchEvents(nextYear, nextMonth)
    ]);

    return [...thisList, ...nextList];
}
