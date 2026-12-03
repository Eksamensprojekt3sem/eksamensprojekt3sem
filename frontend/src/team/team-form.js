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
    form.className = "stack";

    const nameField = buildField("Holdnavn", "team-name", "name", "input", 100, true, "Fx Børnehold 8-12");
    const descField = buildField("Beskrivelse", "team-desc", "description", "textarea", 200, false, "Kort beskrivelse af holdet");

    const actions = document.createElement("div");


    const button = document.createElement("button");
    button.className = "btn btn--primary";
    button.type = "submit";
    button.textContent = "Opret hold";

    const cancel = document.createElement("button");
    cancel.className = "btn btn--ghost";
    cancel.type = "button";
    cancel.textContent = "Annullér";

    actions.append(button, cancel);
    form.append(nameField, descField, actions);

    return form;
}

function buildStar() {
    const star = document.createElement("span");
    star.className = "req";
    star.setAttribute("aria-hidden", "true");
    star.textContent = " *";

    return star;
}