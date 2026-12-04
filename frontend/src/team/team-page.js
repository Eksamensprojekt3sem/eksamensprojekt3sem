import {getTeams} from "./team-api.js";
import {renderTeamList} from "./team-list.js";

export function TeamPage() {
    const div = document.createElement("div");
    div.className = "team-page stack stack--lg";

    const header = document.createElement("header");
    header.className = "page-header";

    const h1 = document.createElement("h1");
    h1.textContent = "Hold";

    header.append(h1);

    div.append(header);

    const errorMessage = document.createElement("div");
    errorMessage.className = "error-msg";
    errorMessage.id = "team-error-message";
    errorMessage.hidden = true;

    div.append(errorMessage);

    showTeams(div, errorMessage);

    return div;
}

async function showTeams(container, errorMessage) {
    try {
        const teams = await getTeams();
        container.append(renderTeamList(teams));
    } catch (error) {
        errorMessage.textContent = error.message;
        errorMessage.hidden = false;
    }
}