import {showMember} from "./member-detail.js";
import {renderGradingHistory} from "../grading/grading-history.js";
import {getUser} from "../common/session.js";
import {getGradings} from "../grading/grading-api.js";

export function MemberPage({id}) {
    const element = document.createElement("section");
    element.className = "member-detail stack stack--lg";

    const a = document.createElement("a");
    a.href = "/members";
    a.className = "btn btn--ghost back-link";
    a.textContent = "← Tilbage til medlemmer";
    a.setAttribute("data-navigo", "");

    // Øverste række: tilbage-link til venstre, knapper (fx "Registrér graduering") til højre
    const nav = document.createElement("div");
    nav.className = "page-header";
    nav.append(a);

    const layout = document.createElement("div");
    layout.className = "grid grid--2";

    const left = document.createElement("div");
    left.className = "stack stack--lg";
    left.append(createProfileCard(), createDetailsCard());

    const right = document.createElement("div");

    layout.append(left, right);

    const placeholders = document.createElement("div");
    placeholders.className = "grid grid--2";
    placeholders.append(createPlaceholderCard("Fremmøde", "Her kommer fremmøde.", "member-attendance"),
        createPlaceholderCard("Events", "Her kommer events.", "member-events"));

    element.append(nav, layout, placeholders);

    showMember(element, id).then(member => {
        if (member) {
            showGradings(right, member.id);
            showGradingButton(nav, member);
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

    const link = document.createElement("a");
    link.className = "btn btn--primary";
    link.href = "/members/" + member.id + "/gradings/new";
    link.textContent = "Registrér graduering";
    link.setAttribute("data-navigo", "");

    container.append(link);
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

    const feeRow = createInfoRow("Kontingent", "member-fee");
    feeRow.classList.add("member-fee-row");

    list.append(
        createInfoRow("Alder", "member-age"),
        createInfoRow("Hold", "member-teams"),
        feeRow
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

function createPlaceholderCard(titleText, bodyText, className) {
    const card = document.createElement("section");
    card.className = "card " + className;

    const cardHeader = document.createElement("div");
    cardHeader.className = "card__header";

    const cardTitle = document.createElement("h2");
    cardTitle.className = "card__title";
    cardTitle.textContent = titleText;

    const badge = document.createElement("span");
    badge.className = "badge";
    badge.textContent = "Kommer snart";

    const cardbody = document.createElement("div");
    cardbody.className = "card__body";

    const empty = document.createElement("div");
    empty.className = "empty";
    empty.textContent = bodyText;
    cardHeader.append(cardTitle, badge);
    cardbody.append(empty);
    card.append(cardHeader, cardbody);

    return card;
}



