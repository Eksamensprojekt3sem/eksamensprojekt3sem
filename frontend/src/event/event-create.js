import {createEvent} from "./event-api.js";
import {router} from "../common/router.js";

const NO_ACCESS = "Du har ikke adgang til at oprette events";

const FIELD_NAMES = {startsAt: "startTime", endsAt: "endTime"};

export function initEventCreateForm(form, eventAlert) {
    const submitBtn = form.querySelector("button[type='submit']");

    function setLoading(isLoading) {
        submitBtn.disabled = isLoading;

        if (isLoading) {
            const spinner = document.createElement("span");
            spinner.className = "spinner";

            submitBtn.replaceChildren(spinner, "Opretter event…");
        } else {
            submitBtn.replaceChildren("Opret event");
        }
    }

// Skjuler fejlene fra sidste forsøg
    function hideEventErrors() {
        eventAlert.box.hidden = true;
        for (const small of form.querySelectorAll(".error-msg")) {
            small.hidden = true;
        }
    }

    // Viser en fejl under et bestemt felt. Giver false, hvis feltet ikke findes
    function showFieldError(name, message) {
        const input = form.querySelector(`[name="${FIELD_NAMES[name] ?? name}"]`);
        const small = input?.closest(".field")?.querySelector(".error-msg");
        if (!small) {
            return false;
        }
        small.textContent = message;
        small.hidden = false;
        return true;
    }

    // 403 er ingen adgang. 400 vises ved feltet, ellers øverst
    function showEventErrors(error) {
        if (error.status === 403) {
            eventAlert.text.textContent = NO_ACCESS;
            eventAlert.box.hidden = false;
            return;
        }

        let shownAtField = false;
        for (const [name, message] of Object.entries(error.fieldErrors)) {
            if (showFieldError(name, message)) {
                shownAtField = true;
            }
        }

        if (!shownAtField) {
            eventAlert.text.textContent = error.message;
            eventAlert.box.hidden = false;
        }
    }

    form.addEventListener("submit", async (event) => {
        event.preventDefault();
        hideEventErrors();

        const data = Object.fromEntries(new FormData(form));

        const startsAt = data.date + "T" + data.startTime;

        let endsAt = null;
        if (data.endTime) {
            endsAt = data.date + "T" + data.endTime;
        }

        let teamId = null;
        if (data.teamId) {
            teamId = Number(data.teamId);
        }

        let description = null;
        if (data.description) {
            description = data.description;
        }

        let registrationDeadline = null;
        if (data.registrationDeadline) {
            registrationDeadline = data.registrationDeadline;
        }

        setLoading(true);

        try {
            const newEvent = {
                type: data.type,
                teamId: teamId,
                title: data.title,
                startsAt: startsAt,
                endsAt: endsAt,
                registrationMode: data.registrationMode,
                description: description,
                registrationDeadline: registrationDeadline,
            };
            await createEvent(newEvent);
            router.navigate("/events");
        } catch (error) {
            setLoading(false);
            showEventErrors(error);
        }
    });
}