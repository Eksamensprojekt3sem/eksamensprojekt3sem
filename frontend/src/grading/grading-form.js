import {formatBelt, getBeltColor, nextBelt} from "../member/member-belt.js";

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
    body.append(buildMemberRow(member));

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
    div.className = "member";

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
    formGrid.className = "form-grid";

    const formField = document.createElement("div");
    formField.className = "form-field";

    const label = document.createElement("div");
    label.className = "label";
    label.textContent = "Graduerer til";

    const input = document.createElement("div");
    input.className = "input";

    const next = nextBelt(member.beltGrade);

    const nextBadge = document.createElement("span");
    nextBadge.className = "badge belt " + getBeltColor(next);
    nextBadge.textContent = formatBelt(next);

    input.append(nextBadge, " Medlemmets")
}