import {getUser} from "../common/session.js";
import {getTeam, getUnassignedMembers, getInstructorCandidates} from "./team-api.js";
import {renderTeamDetail} from "./team-detail.js";

export function TeamDetailPage({id}) {
    const page = document.createElement("div");

    const errorMsg = document.createElement("div");
    errorMsg.className = "error-msg";
    errorMsg.hidden = true;
    page.append(errorMsg);

    showTeam(page, errorMsg, id);

    return page;
}

async function showTeam(page, errorMsg, id) {
    try {
        const user = getUser();
        const isAdmin = user.roles.includes("ROLE_ADMIN");

        const team = await getTeam(id);
        const unassigned = await getUnassignedMembers();

        let candidates = [];
        if (isAdmin) {
            candidates = await getInstructorCandidates(id);
        }

        page.append(renderTeamDetail(team, unassigned, candidates, isAdmin));
    } catch (error) {
        errorMsg.textContent = getErrorText(error);
        errorMsg.hidden = false;
    }
}

function getErrorText(error) {
    if (error.status === 403) return "Du har ikke adgang til holdets medlemmer";
    if (error.status === 404) return "Holdet findes ikke";
    return error.message;
}