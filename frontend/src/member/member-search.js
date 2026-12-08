import {fetchMembers} from "./member-api.js";
import {renderMemberList} from "./member-list.js";
import {fetchTeamNamesByMember} from "./member-teams.js";

const DEBOUNCE_MS = 300;

export function initMemberSearch(input, container) {
    let timeoutId;
    let latestSearch = 0;

    input.addEventListener("input", () => {
        clearTimeout(timeoutId);

        const name = input.value.trim();
        const searchId = ++latestSearch;

        timeoutId = setTimeout(async () => {
            try {
                const members = await fetchMembers(name);
                const teamNames = await fetchTeamNamesByMember();

                if (searchId !== latestSearch) {
                    return;
                }

                renderMemberList(container, members, teamNames);

            } catch (error) {
                if (searchId !== latestSearch || error.status === 401) {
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
        }, DEBOUNCE_MS);
    });
}