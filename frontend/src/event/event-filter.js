import {getCurrentView, showMonth} from "./event-calendar.js";

export function initEventFilter(page) {
    const typeSelect = page.querySelector("#event-calendar-type");
    const teamSelect = page.querySelector("#event-calendar-team");

    async function applyFilter() {
        const view = getCurrentView();

        await showMonth(
            view.year,
            view.month,
            typeSelect.value || null,
            teamSelect.value || null
        );
    }

    typeSelect.addEventListener("change", applyFilter);
    teamSelect.addEventListener("change", applyFilter);
}