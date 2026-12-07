import {getTeams} from "./team-api.js";
import {renderTeamList} from "./team-list.js";
import {getUser} from "../common/session.js";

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

    div.append(errorMessage, layout);

    showTeams(card, countBadge, errorMessage);

    return div;
}

async function showTeams(card, countBadge, errorMessage) {
    try {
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