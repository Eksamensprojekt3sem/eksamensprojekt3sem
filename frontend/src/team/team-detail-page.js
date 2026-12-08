import {getUser} from "../common/session.js";
import {
    addTeamMember,
    getAvailableMembers,
    getInstructorCandidates,
    getTeam,
    removeTeamMember,
    addInstructor,
    removeInstructor
} from "./team-api.js";
import {renderTeamDetail} from "./team-detail.js";

export function TeamDetailPage({id}) {
    const page = document.createElement("div");

    const errorMsg = document.createElement("div");
    errorMsg.className = "error-msg";
    errorMsg.hidden = true;

    const content = document.createElement("div");

    page.append(errorMsg, content);

    // Søgeteksten huskes her, fordi siden bygges om efter hver ændring
    const state = {search: ""};

    showTeam(content, errorMsg, id, state);

    return page;
}

async function showTeam(content, errorMsg, id, state) {
    try {
        const user = getUser();
        const isAdmin = user.roles.includes("ROLE_ADMIN");

        const team = await getTeam(id);
        const available = await getAvailableMembers(id);

        let candidates = [];
        if (isAdmin) {
            candidates = await getInstructorCandidates(id);
        }

        const actions = {
            onAdd: member => changeMembership(content, errorMsg, id, state, () => addTeamMember(id, member.id)),
            onRemove: member => changeMembership(content, errorMsg, id, state, () => removeTeamMember(id, member.id)),
            onAddInstructor: memberId => changeMembership(content, errorMsg, id, state, () => addInstructor(id, memberId)),
            onRemoveInstructor: member => changeMembership(content, errorMsg, id, state, () => removeInstructor(id, member.id)),
            search: state.search,
            onSearch: text => {
                state.search = text;
            }
        };

        content.replaceChildren(renderTeamDetail(team, available, candidates, isAdmin, actions));
    } catch (error) {
        showError(errorMsg, error);
    }
}

// Udfører ændringen og henter derefter holdet og listerne igen, også ved fejl,
// så siden altid viser det, der faktisk står i databasen (fx efter en 409).
async function changeMembership(content, errorMsg, id, state, change) {
    errorMsg.hidden = true;

    try {
        await change();
    } catch (error) {
        showError(errorMsg, error);
    }

    await showTeam(content, errorMsg, id, state);
}

function showError(errorMsg, error) {
    errorMsg.textContent = getErrorText(error);
    errorMsg.hidden = false;
}

function getErrorText(error) {
    if (error.status === 403) return "Du har ikke adgang til holdets medlemmer";
    if (error.status === 404) return "Holdet findes ikke";
    return error.message;
}