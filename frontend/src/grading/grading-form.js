import {formatBelt, getBeltColor, nextBelt} from "../member/member-belt.js";

function buildField(labelText, id, name, tag, maxLength, required, placeholder) {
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
    error.hidden = true;
    field.append(label, input, error);

    return field;
}

function buildStar() {
    const star = document.createElement("span");
    star.className = "req";
    star.setAttribute("aria-hidden", "true");
    star.textContent = " *";

    return star;
}

export function renderGradingForm(member) {
    const form = document.createElement("form");
    form.className = "card";

    const header = document.createElement("div");
    header.className = "card__header";

    const title = document.createElement("h2");
    title.className = "card__title";
    title.textContent = "Ny graduering";
    header.append(title);

    const body = document.createElement("div");
    body.className = "card__body stack";

    const error = document.createElement("div");
    error.className = "error-msg";
    error.id = "grading-form-error";
    error.hidden = true;
    body.append(error);

    body.append(buildMemberRow(member));
    body.append(buildGradeAndDate(member));
    body.append(buildResultOptions(member));
    body.append(buildComment());

    const footer = document.createElement("div");
    footer.className = "card__footer";

    const cancel = document.createElement("button");
    cancel.className = "btn btn--outline";
    cancel.type = "button";
    cancel.textContent = "Annullér";

    const save = document.createElement("button");
    save.className = "btn btn--primary";
    save.type = "submit";
    save.textContent = "Gem graduering";
    footer.append(cancel, save);
    form.append(header, body, footer);

    return form;
}

function buildMemberRow(member) {
    const div = document.createElement("div");
    div.className = "member grading-form__member";

    const avatar = document.createElement("span");
    avatar.className = "avatar";
    avatar.textContent = member.firstName[0] + member.lastName[0];

    const text = document.createElement("div");

    const memberName = document.createElement("div");
    memberName.className = "member__name";
    memberName.textContent = member.firstName + " " + member.lastName;

    const memberSub = document.createElement("div");
    memberSub.className = "member__sub";
    memberSub.textContent = "Nuværende grad ";

    const belt = document.createElement("span");
    belt.className = "badge belt " + getBeltColor(member.beltGrade);
    belt.textContent = formatBelt(member.beltGrade);
    memberSub.append(belt);
    text.append(memberName, memberSub);
    div.append(avatar, text);

    return div;
}

function buildGradeAndDate(member) {
    const formGrid = document.createElement("div");
    formGrid.className = "form-grid form-grid--2";

    const formField = document.createElement("div");
    formField.className = "form-field";

    const label = document.createElement("div");
    label.className = "label";
    label.textContent = "Graduerer til";

    const input = document.createElement("div");
    input.className = "input grading-form__locked";

    const next = nextBelt(member.beltGrade);

    const gradeInput = document.createElement("input");
    gradeInput.type = "hidden";
    gradeInput.name = "grade";
    gradeInput.value = next;
    formField.append(gradeInput);

    const nextBadge = document.createElement("span");
    nextBadge.className = "badge belt " + getBeltColor(next);
    nextBadge.textContent = formatBelt(next);
    input.append(nextBadge, " Medlemmets næste grad");

    const hint = document.createElement("div");
    hint.className = "hint";
    hint.textContent = "Sættes automatisk.";
    formField.append(label, input, hint);

    const dateField = buildField("Dato", "grading-date", "gradedOn", "input", 10, true, "");

    const dateInput = dateField.querySelector("input");
    dateInput.type = "date";
    dateInput.max = new Date().toISOString().slice(0, 10);

    const hintTwo = document.createElement("div");
    hintTwo.className = "hint";
    hintTwo.textContent = "Højst i dag.";
    dateField.append(hintTwo);
    formGrid.append(formField, dateField);

    return formGrid;
}

function buildResultOptions(member) {
    const fieldset = document.createElement("fieldset");
    fieldset.className = "fieldset";

    const legend = document.createElement("legend");
    legend.className = "legend";
    legend.append("Resultat ", buildStar());
    fieldset.append(legend);

    const next = formatBelt(nextBelt(member.beltGrade));
    fieldset.append(buildOption("PASSED", "Bestået", "Medlemmet rykker op til " + next + "."));
    fieldset.append(buildOption("PASSED_KALI", "Bestået med Kali-grad", "Rykker op til " + next + ". Kan gives flere gange i træk."));
    fieldset.append(buildOption("FAILED", "Ikke bestået", "Medlemmet bliver på nuværende grad."));

    const error = document.createElement("div");
    error.className = "error-msg";
    error.hidden = true;
    fieldset.append(error);

    return fieldset;


}

function buildOption(value, title, text) {
    const label = document.createElement("label");
    label.className = "check option";

    const input = document.createElement("input");
    input.type = "radio";
    input.name = "result";
    input.value = value;
    input.required = true;

    const span = document.createElement("span");
    span.className = "option__text";

    const strong = document.createElement("strong");
    strong.textContent = title;

    const hint = document.createElement("div");
    hint.className = "hint";
    hint.textContent = text;

    span.append(strong, hint);
    label.append(input, span);

    return label;
}

function buildComment() {
    const field = buildField("Kommentar", "grading-comment", "comment", "textarea", 1000, false, "fx hvilke teknikker der ikke sad skarpt");

    const textArea = field.querySelector("textarea");

    const hint = document.createElement("div");
    hint.className = "hint";
    hint.textContent = "Valgfri.";

    const count = document.createElement("div");
    count.className = "hint";
    count.textContent = "0 / 1000";

    textArea.addEventListener("input", () => {
        count.textContent = textArea.value.length + " / 1000";
    });

    const footer = document.createElement("div");
    footer.className = "flex justify-between";
    footer.append(hint, count);

    field.append(footer);

    return field;
}