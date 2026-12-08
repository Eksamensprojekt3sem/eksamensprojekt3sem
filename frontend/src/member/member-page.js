import {showMember} from "./member-detail.js";
import {getGradings} from "../grading/grading-api.js";
import {renderGradingHistory} from "../grading/grading-history.js";
import {getUser} from "../common/session.js";
import {renderGradingForm} from "../grading/grading-form.js";

export function MemberPage({id}) {
    const element = document.createElement("section");
    element.className = "member-detail";

    const a = document.createElement("a");
    a.href = "/members";
    a.className = "btn btn--ghost back-link";
    a.textContent = "← Tilbage til medlemmer";
    a.setAttribute("data-navigo", "")

    const card = document.createElement("div");
    card.className = "card";

    const body = document.createElement("div");
    body.className = "card__body stack stack--sm";

    const h1 = document.createElement("h1");
    h1.textContent = "Medlem";

    const label = document.createElement("p");
    label.className = "text-muted text-sm";
    label.textContent = "Nuværende bæltegrad";

    const belt = document.createElement("span");
    belt.className = "badge belt belt--lg member-belt";
    belt.textContent = "-";

    body.append(h1, label, belt);
    card.append(body);
    element.append(a, card);
    showMember(element, id).then(member => {
        if (member) {
            showGradings(element, member.id);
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

    function showGradingButton(container, member) {
        const user = member.querySelector(getUser());

        if (!user.role.includes("ROLE_ADMIN") || !user.includes("ROLE_INSTRUCTOR")) {
            return;
        }

        const button = document.createElement("button");
        button.className = "btn btn--primary";
        button.type = "button";
        button.textContent = "Registrér graduering";
        button.addEventListener("click");
        button.hidden = true;
        container.prepend(button);

        const form = renderGradingForm(member);
        container.prepend(form);


    }
}