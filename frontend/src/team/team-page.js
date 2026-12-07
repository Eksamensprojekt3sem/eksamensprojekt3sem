import {createTeam, getTeams} from "./team-api.js";
import {renderTeamList} from "./team-list.js";
import {getUser} from "../common/session.js";
import {renderTeamForm} from "./team-form.js";

export function TeamPage() {
    const div = document.createElement("div");
    div.className = "team-page";

    const breadcrumbs = document.createElement("nav");
    breadcrumbs.className = "breadcrumbs";
    breadcrumbs.setAttribute("aria-label", "Brødkrummer");
    const crumbList = document.createElement("ol");

    const homeItem = document.createElement("li");
    const homeLink = document.createElement("a");
    homeLink.href = "/";
    homeLink.setAttribute("data-navigo", "");
    homeLink.textContent = "Oversigt";
    homeItem.appendChild(homeLink);

    const currentItem = document.createElement("li");
    currentItem.setAttribute("aria-current", "page");
    currentItem.textContent = "Hold";

    crumbList.append(homeItem, currentItem);
    breadcrumbs.append(crumbList);

    const header = document.createElement("header");
    header.className = "page-header";

    const h1 = document.createElement("h1");
    h1.textContent = "Hold";

    const headerText = document.createElement("div");

    const description = document.createElement("p");
    description.textContent = "Klubbens hold";

    headerText.append(h1, description);
    header.append(headerText);

    div.append(breadcrumbs, header);

    const card = document.createElement("section");
    card.className = "card card--flush";

    const cardHeader = document.createElement("div");
    cardHeader.className = "card__header";

    const heading = document.createElement("h2");
    heading.className = "card__title";
    heading.textContent = "Alle hold";

    const countBadge = document.createElement("span");
    countBadge.className = "badge";
    countBadge.hidden = true;

    cardHeader.append(heading, countBadge);
    card.append(cardHeader);

    const layout = document.createElement("div");
    layout.className = "grid grid--2";

    layout.append(card);

    const errorMessage = document.createElement("div");
    errorMessage.className = "error-msg";
    errorMessage.id = "team-error-message";
    errorMessage.hidden = true;

    const user = getUser();
    if (user.roles.includes("ROLE_ADMIN")) {
        const form = renderTeamForm();
        layout.append(form);
        initTeamForm(form, card, countBadge, errorMessage);
    }

    div.append(errorMessage, layout);

    showTeams(card, countBadge, errorMessage);

    return div;
}

async function showTeams(card, countBadge, errorMessage) {
    try {
        const oldList = card.querySelector(".list, .empty");
        if (oldList) {
            oldList.remove();
        }
        const teams = await getTeams();

        const user = getUser();
        const canOpen = user.roles.includes("ROLE_ADMIN") || user.roles.includes("ROLE_INSTRUCTOR");

        countBadge.textContent = teams.length;
        countBadge.hidden = false;
        card.append(renderTeamList(teams, canOpen));
    } catch (error) {
        errorMessage.textContent = error.message;
        errorMessage.hidden = false;
    }
}

function initTeamForm(form, card, countBadge, errorMessage) {
    const formError = form.querySelector("#team-form-error");

    form.addEventListener("submit", async (event) => {
        event.preventDefault();
        hideFormErrors(form);

        const data = Object.fromEntries(new FormData(form));

        try {
            await createTeam(data);
            form.reset();
            showTeams(card, countBadge, errorMessage);
        } catch (error) {
            if (error.status === 409) {
                showFieldError(form, "name", error.message);
            } else if (error.status === 400 && Object.keys(error.fieldErrors).length > 0) {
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
    const error = input.closest(".form-field").querySelector(".error-msg");
    error.textContent = message;
    error.hidden = false;
}