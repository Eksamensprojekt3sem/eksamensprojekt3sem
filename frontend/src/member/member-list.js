import {router} from "../common/router.js";
import {fetchMembers} from "./member-api.js";
import {formatBelt, beltColor} from "./member-belt.js";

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
        const link = document.createElement("a");
        link.textContent = member.firstName + " " + member.lastName;
        link.href = "/members/" + member.id;
        link.setAttribute("data-navigo", "");
        name.append(link);

        const belt = document.createElement("span");
        belt.className = "badge belt";
        belt.textContent = formatBelt(member.beltGrade);
        belt.classList.add("belt--" + beltColor(member.beltGrade));

        card.append(name, belt);
        container.append(card);
    }
    router.updatePageLinks();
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
