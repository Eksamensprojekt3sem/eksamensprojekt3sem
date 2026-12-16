import {fetchEvent} from "./event-api.js";
import {renderEventDetail, renderEventNotFound} from "./event-detail.js";

export function EventPage({id}) {
    const page = document.createElement("div");
    showEvent(page, id);

    return page;
}

async function showEvent(page, id) {
    try {
        const event = await fetchEvent(id);
        page.replaceChildren(renderEventDetail(event));
    }
    catch(error) {
        if (error.status === 404) {
            page.replaceChildren(renderEventNotFound());
        } else {
            const message = document.createElement("p");
            message.className = "error-msg";
            message.textContent = error.message;
            page.replaceChildren(message);
        }
    }
}