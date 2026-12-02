
import {fetchMembers} from "./member-api.js";

export function renderMemberList(container, members) {
    container.replaceChildren();

    if (members.length === 0) {
        const empty = document.createElement("p");
        empty.className = "empty";
        empty.textContent = "Ingen medlemmer fundet";
        container.append(empty);
        return;
    }

    for (const member of members) {
        const card = document.createElement("div");
        card.className = "member-card";

        const name = document.createElement("p");
        name.textContent = member.firstName + " " + member.lastName;

        const belt = document.createElement("span");
        belt.textContent = member.beltGrade;

        card.append(name, belt);
        container.append(card);
    }
}

    export async function showMembers(container) {
        try {
            const members = await fetchMembers();
            renderMemberList(container, members);
        } catch (error) {
            if (error.status === 401) {
                return;
            }

            container.replaceChildren();

            const errorText = document.createElement("p");
            errorText.className = "error";

            if (error.status === 403) {
                errorText.textContent = "Du har ikke adgang til medlemmerne";
            } else {
                errorText.textContent = error.message;
            }

            container.append(errorText);
        }

    }
