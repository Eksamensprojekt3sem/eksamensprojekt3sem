import {buildAlert} from "../auth/login-page.js";
import {initEventCreateForm} from "./event-create.js";
import {getTeams} from "../team/team-api.js";

const MAIN_FIELDS = [
    {
        kind: "select",
        name: "type",
        id: "event-type",
        label: "Type",
        className: "event-type-select",
        options: [
            {value: "TRAINING", text: "Træning"},
            {value: "GATHERING", text: "Arrangement"},
            {value: "TOURNAMENT", text: "Stævne"},
            {value: "GRADING", text: "Graduering"},
        ],
    },
    {
        kind: "select",
        name: "teamId",
        id: "event-team",
        label: "Hold",
        className: "event-team-select",
        required: false,
        options: [
            {value: "", text: "Intet hold (hele klubben)"}
        ],
    },
    {kind: "input", name: "title", id: "event-title", label: "Titel", type: "text", maxLength: 100},
];

const TIME_FIELDS = [
    {kind: "input", name: "date", id: "event-date", label: "Dato", type: "date"},
    {kind: "input", name: "startTime", id: "event-start-time", label: "Fra", type: "time"},
    {kind: "input", name: "endTime", id: "event-end-time", label: "Til (valgfri)", type: "time", required: false},
];

const EXTRA_FIELDS = [
    {kind: "textarea", name: "description", id: "event-description", label: "Beskrivelse (valgfri)", maxLength: 1000, required: false},
    {kind: "input", name: "registrationDeadline", id: "event-registration-deadline", label: "Tilmeldingsfrist (valgfri)", type: "datetime-local", required: false},
];

const REGISTRATION_FIELD =
    {
        kind: "radio",
        name: "registrationMode",
        id: "event-registration-mode",
        label: "Tilmeldingsform",
        options: [
            {value: "PRE_REGISTERED", text: "Tilmeldt fra start", description: "Deltagerne tilmeldes automatisk"},
            {value: "SELF_SIGNUP", text: "Selvtilmelding", description: "Medlemmer tilmelder sig selv"},
            {
                value: "INSTRUCTOR_SELECTED",
                text: "Instruktøren udvælger",
                description: "Medlemmer ansøger, instruktøren vælger."
            },

        ],
    };

function buildStar() {
    const star = document.createElement("span");
    star.className = "req";
    star.setAttribute("aria-hidden", "true");
    star.textContent = " *";
    return star;
}

function buildField(field) {
    const wrapper = document.createElement("div");
    wrapper.className = "field";

    const required = field.required !== false && !field.disabled;

    const label = document.createElement("label");
    label.className = "label";
    label.htmlFor = field.id;
    label.append(field.label);
    if (required) {
        label.append(buildStar());
    }

    let control;
    if (field.kind === "select") {
        control = document.createElement("select");
        control.className = "select";
        for (const option of field.options) {
            const element = document.createElement("option");
            element.value = option.value;
            element.text = option.text;
            control.append(element);
        }
    } else if (field.kind === "textarea") {
        control = document.createElement("textarea");
        control.className = "textarea";
    } else {
        control = document.createElement("input");
        control.className = "input";
        control.type = field.type;
    }
    control.id = field.id;
    if (field.maxLength) {
        control.maxLength = field.maxLength;
    }
    control.name = field.name;
    control.required = required;
    control.disabled = field.disabled ?? false;
    if (field.className) {
        control.classList.add(field.className);
    }

    const error = document.createElement("small");
    error.className = "error-msg";
    error.hidden = true;

    wrapper.append(label, control, error);
    return wrapper;
}

function buildTimeRow() {
    const row = document.createElement("div");
    row.className = "form-grid event-time-row";
    const dato = buildField(TIME_FIELDS[0]);
    const fra = buildField(TIME_FIELDS[1]);
    const til = buildField(TIME_FIELDS[2]);
    row.append(dato, fra, til);
    return row;
}

function buildRadioOption(option, index) {
    const label = document.createElement("label");
    label.className = "check option";

    const input = document.createElement("input");
    input.type = "radio";
    input.name = REGISTRATION_FIELD.name;
    input.value = option.value;
    input.required = true;
    if (index === 0) {
        input.checked = true;
    }

    const span = document.createElement("span");
    span.className = "option__text";

    const bigTitle = document.createElement("strong");
    bigTitle.textContent = option.text;

    const littleTitle = document.createElement("small");
    littleTitle.className = "text-muted";
    littleTitle.textContent = option.description;
    span.append(bigTitle, littleTitle);
    label.append(input, span);

    return label;
}

function buildRegistrationField() {
    const fieldset = document.createElement("fieldset");
    fieldset.className = "fieldset stack stack--sm";

    const legend = document.createElement("legend");
    legend.className = "label";
    legend.append(REGISTRATION_FIELD.label, buildStar());

    const options = REGISTRATION_FIELD.options.map(buildRadioOption);

    const error = document.createElement("small");
    error.className = "error-msg";
    error.hidden = true;
    fieldset.append(legend, ...options, error);

    return fieldset;

}

function buildFooter() {
    const div = document.createElement("div");
    div.className = "card__footer";

    const button = document.createElement("button");
    button.className = "btn btn--primary";
    button.type = "submit";
    button.textContent = "Opret event";

    const a = document.createElement("a");
    a.className = "btn btn--outline";
    a.href = "/";
    a.textContent = "Annuller";
    a.setAttribute("data-navigo", "");
    div.append(button, a);

    return div;
}

async function loadTeamOptions(select) {
    try {
        const teams = await getTeams();
        for (const team of teams) {
            const option = document.createElement("option");
            option.value = team.id;
            option.text = team.name;
            select.append(option);
        }
    } catch (error) {
        const errorText = select.closest(".field").querySelector(".error-msg");
        errorText.textContent = "Kunne ikke hente hold. Du kan stadig oprette et event for hele klubben.";
        errorText.hidden = false;
    }
}

export function EventCreatePage() {
    const section = document.createElement("section");
    section.className = "event-create";

    const goBack = document.createElement("a");
    goBack.className = "btn btn--ghost back-link";
    goBack.href = "/";
    goBack.setAttribute("data-navigo", "");
    goBack.textContent = "← Tilbage til kalender";

    const pageHeader = document.createElement("header");
    pageHeader.className = "page-header";
    const h1 = document.createElement("h1");
    h1.textContent = "Opret event";
    pageHeader.append(h1);

    const form = document.createElement("form");
    form.className = "card event-create-form";

    const header = document.createElement("div");
    header.className = "card__header";

    const title = document.createElement("h2");
    title.className = "card__title";
    title.textContent = "Nyt event";
    header.append(title);

    const body = document.createElement("div");
    body.className = "card__body stack";
    const eventAlert = buildAlert("Kunne ikke oprette event", "Noget gik galt. Prøv igen.");
    body.append(eventAlert.box, ...MAIN_FIELDS.map(buildField), buildTimeRow(), buildField(EXTRA_FIELDS[0]), buildRegistrationField(), buildField(EXTRA_FIELDS[1]));

    const dateInput = body.querySelector("#event-date");
    const startInput = body.querySelector("#event-start-time");
    const endInput = body.querySelector("#event-end-time");

// Ingen dato i fortiden
    const today = new Date().toLocaleDateString("sv-SE");
    dateInput.min = today;

// Hvis datoen er i dag, må Fra ikke være tidligere end nu
    dateInput.addEventListener("change", () => {
        if (dateInput.value === today) {
            startInput.min = new Date().toTimeString().slice(0, 5);
        } else {
            startInput.min = "";
        }
    });

// Til må ikke være før Fra
    startInput.addEventListener("change", () => {
        endInput.min = startInput.value;
    });

    const teamSelect = body.querySelector("#event-team");
    loadTeamOptions(teamSelect);

    form.append(header, body, buildFooter());
    section.append(goBack, pageHeader, form);
    initEventCreateForm(form, eventAlert);
    return section;
}