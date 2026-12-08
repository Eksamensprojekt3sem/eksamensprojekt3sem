import {router} from "../common/router.js";
import {fetchMembers} from "./member-api.js";
import {formatBelt, getBeltColor} from "./member-belt.js";
import {fetchTeamNamesByMember, formatTeams} from "./member-teams.js";

export function renderMemberList(container, members, teamNames) {
    container.replaceChildren();

    if (members.length === 0) {
        const empty = document.createElement("p");
        empty.className = "empty";
        empty.textContent = "Ingen medlemmer fundet";
        container.append(empty);
        return;
    }

    const table = document.createElement("table");
    table.className = "table table--stack";

    const thead = document.createElement("thead");
    const headerRow = document.createElement("tr");

    for ( const heading of ["Navn", "Bæltegrad", "Hold"]) {
        const th = document.createElement("th");
        th.textContent = heading;
        th.scope = "col";
        headerRow.append(th);
    }

    thead.append(headerRow);

    const tbody = document.createElement("tbody");

    for (const member of members) {
        const row = document.createElement("tr");
        row.className = "member-card";

        const nameCell = document.createElement("td");
        nameCell.className = "cell-member";

        const memberInfo = document.createElement("div");
        memberInfo.className = "member";

        const avatar = document.createElement("span");
        avatar.className = "avatar";
        avatar.textContent = member.firstName.charAt(0) + member.lastName.charAt(0);
        avatar.setAttribute("aria-hidden", "true");

        const name = document.createElement("a");
        name.className = "member__name";
        name.textContent = member.firstName + " " + member.lastName;
        name.href = "/members/" + member.id;
        name.setAttribute("data-navigo", "");

        memberInfo.append(avatar, name);
        nameCell.append(memberInfo);

        const beltCell = document.createElement("td");
        beltCell.dataset.label = "Bæltegrad";

        const belt = document.createElement("span");
        belt.className = "badge belt";
        belt.classList.add(getBeltColor(member.beltGrade));
        belt.textContent = formatBelt(member.beltGrade);

        beltCell.append(belt);

        const teamCell = document.createElement("td");
        teamCell.dataset.label = "Hold";
        teamCell.textContent = formatTeams(teamNames.get(member.id));

        row.append(nameCell, beltCell, teamCell);
        tbody.append(row);
    }

    table.append(thead, tbody);
    container.append(table);
    router.updatePageLinks();
}

export async function showMembers(container) {
    try {
        const members = await fetchMembers();
        const teamNames = await fetchTeamNamesByMember();
        renderMemberList(container, members, teamNames);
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