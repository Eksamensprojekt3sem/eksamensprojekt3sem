import {showMember} from "./member-detail.js";
import {renderGradingHistory} from "../grading/grading-history.js";
import {getUser} from "../common/session.js";
import {renderGradingForm} from "../grading/grading-form.js";
import {createGrading, getGradings} from "../grading/grading-api.js";

export function MemberPage({id}) {
    const element = document.createElement("section");
    element.className = "member-detail stack stack--lg";

    const a = document.createElement("a");
    a.href = "/members";
    a.className = "btn btn--ghost back-link";
    a.textContent = "← Tilbage til medlemmer";
    a.setAttribute("data-navigo", "");

    const nav = document.createElement("div");
    nav.append(a);

    const layout = document.createElement("div");
    layout.className = "grid grid--2";

    const left = document.createElement("div");
    left.className = "stack stack--lg";
    left.append(createProfileCard(), createDetailsCard());

    const right = document.createElement("div");

    layout.append(left, right);
    element.append(nav, layout);

    showMember(element, id).then(member => {
        if (member) {
            showGradings(right, member.id);
            showGradingButton(right, member);
        }
    });

    return element;
}

async function showGradings(container, id) {

    try {
        const response = await getGradings(id);

        const gradingHistory = renderGradingHistory(response);

        container.append(gradingHistory);
    } catch (error) {
        if (error.status === 401) {
            return
        }
        const message = document.createElement("p");
        message.className = "error-msg";
        message.textContent = error.message;

        container.append(message);
    }
}

function showGradingButton(container, member) {
    const user = getUser();
    const canGrade = user.roles.includes("ROLE_ADMIN") || user.roles.includes("ROLE_INSTRUCTOR");

    if (!canGrade) {
        return;
    }

    const button = document.createElement("button");
    button.className = "btn btn--primary";
    button.type = "button";
    button.textContent = "Registrér graduering";

    button.addEventListener("click", () => {
        const form = renderGradingForm(member);
        container.prepend(form);
        initGradingForm(form, member, container, button);
        button.hidden = true;
    });

    container.prepend(button);
}

function createProfileCard() {
    const card = document.createElement("div");
    card.className = "card";

    const body = document.createElement("div");
    body.className = "card__body stack";

    const member = document.createElement("div");
    member.className = "member";

    const avatar = document.createElement("span");
    avatar.className = "avatar avatar--lg avatar--ink member-avatar";

    const text = document.createElement("div");

    const h1 = document.createElement("h1");
    h1.textContent = "";

    const teams = document.createElement("p");
    teams.className = "card__meta member-teams";

    text.append(h1, teams);
    member.append(avatar, text);

    const title = document.createElement("h2");
    title.className = "card__title";
    title.textContent = "Nuværende bæltegrad";

    const belt = document.createElement("span");
    belt.className = "badge belt belt--lg member-belt";
    belt.textContent = "-";

    body.append(member, title, belt);
    card.append(body);

    return card;
}

function createDetailsCard() {
    const card = document.createElement("section");
    card.className = "card";

    const header = document.createElement("div");
    header.className = "card__header";

    const title = document.createElement("h2");
    title.className = "card__title";
    title.textContent = "Oplysninger";

    header.append(title);

    const body = document.createElement("div");
    body.className = "card__body";

    const list = document.createElement("dl");
    list.className = "meta-list";

    list.append(
        createInfoRow("Alder", "member-age"),
        createInfoRow("Hold", "member-teams")
    );

    body.append(list);
    card.append(header, body);

    return card;
}

function createInfoRow(label, valueClass) {
    const row = document.createElement("div");

    const dt = document.createElement("dt");
    dt.textContent = label;

    const dd = document.createElement("dd");
    dd.className = valueClass;
    dd.textContent = "-";

    row.append(dt, dd);

    return row;
}

function initGradingForm(form, member, container, button) {
    const formError = form.querySelector("#grading-form-error");

    const cancelButton = form.querySelector(".btn--outline");
    cancelButton.addEventListener("click", () => {
        form.remove();
        button.hidden = false;
    });

    form.addEventListener("submit", async (event) => {
        event.preventDefault();
        hideFormErrors(form);

        const data = Object.fromEntries(new FormData(form));

        try {
            await createGrading(member.id, data);
            if (data.result !== "FAILED") {
                member.beltGrade = data.grade;
            }
            form.remove();
            button.hidden = false;
            container.querySelector(".grading-history").remove();
            showGradings(container, member.id);
        } catch (error) {
            if (error.status === 400 && Object.keys(error.fieldErrors).length > 0) {
                for (const [name, message] of Object.entries(error.fieldErrors)) {
                    showFieldError(form, name, message);
                }
            } else {
                formError.textContent = error.message;
                formError.hidden = false;
            }
        }
    });
}

function hideFormErrors(form) {
    for (const error of form.querySelectorAll(".error-msg")) {
        error.hidden = true;
    }
}

function showFieldError(form, name, message) {
    const input = form.querySelector(`[name="${name}"]`);
    const error = input?.closest(".form-field, .fieldset")?.querySelector(".error-msg");
    if (!error) {
        return;
    }
    error.textContent = message;
    error.hidden = false;
}

