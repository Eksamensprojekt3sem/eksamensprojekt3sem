function  buildField(labelText, id, name, tag, maxLength, required, placeholder) {
    const field = document.createElement("div");
    field.className = "form-field";

    const label = document.createElement("label");
    label.className = "label";
    if (required === true) {
        label.append(labelText, buildStar());
    } else {
        label.textContent = labelText;
    }
    label.htmlFor = id;

    const input = document.createElement(tag);
    input.className = tag;
    input.id = id;
    input.name = name;
    input.required = required;
    input.maxLength = maxLength;
    input.placeholder = placeholder;

    const error = document.createElement("div");
    error.className = "error-msg";
    error.hidden =true;
    field.append(label, input, error);

    return field;
}

export function renderTeamForm() {
    const form = document.createElement("form");
    form.className = "card";

    const header = document.createElement("div");
    header.className = "card__header";

    const title = document.createElement("h2");
    title.className = "card__title";
    title.textContent = "Opret hold";
    header.append(title);

    const body = document.createElement("div");
    body.className = "card__body stack";

    const formError = document.createElement("div");
    formError.className = "error-msg";
    formError.id = "team-form-error";
    formError.hidden = true;

    const nameField = buildField("Holdnavn", "team-name", "name", "input", 100, true, "Fx Børnehold 8–12");
    const descField = buildField("Beskrivelse", "team-desc", "description", "textarea", 200, false, "Kort beskrivelse af holdet");

    body.append(formError, nameField, descField);

    const footer = document.createElement("div");
    footer.className = "card__footer";

    const button = document.createElement("button");
    button.className = "btn btn--primary";
    button.type = "submit";
    button.textContent = "Opret hold";

    footer.append(button);

    form.append(header, body, footer);

    return form;
}

function buildStar() {
    const star = document.createElement("span");
    star.className = "req";
    star.setAttribute("aria-hidden", "true");
    star.textContent = " *";

    return star;
}

