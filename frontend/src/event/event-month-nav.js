import {getCurrentView, showMonth} from "./event-calendar.js";

export function initMonthNavigation(page) {
    const prevBtn = page.querySelector("#event-calendar-prev");
    const nextBtn = page.querySelector("#event-calendar-next");

    async function changeMonth(step) {
        const view = getCurrentView();

        let year = view.year;
        let month = view.month + step;

        if (month === 0) {
            month = 12;
            year = year - 1;
        } else if (month === 13) {
            month = 1;
            year = year + 1;
        }

        try {
            prevBtn.disabled = true;
            nextBtn.disabled = true;
            await showMonth(year, month, view.type, view.team);
        } finally {
            prevBtn.disabled = false;
            nextBtn.disabled = false;
        }
    }

    prevBtn.addEventListener("click", () => changeMonth(-1));
    nextBtn.addEventListener("click", () => changeMonth(1));
}