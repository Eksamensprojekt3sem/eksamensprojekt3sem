import {fetchMember} from "./member-api.js";
import {formatBelt, getBeltColor} from "./member-belt.js";
import {fetchTeamNamesByMember, formatTeams} from "./member-teams.js";

export async function showMember(container, id) {
    const name = container.querySelector("h1");
    const avatar = container.querySelector(".member-avatar");
    const belt = container.querySelector(".member-belt");
    const age = container.querySelector(".member-age");
    const fee = container.querySelector(".member-fee");

    try {
        const member = await fetchMember(id);

        name.textContent = member.firstName + " " + member.lastName;
        avatar.textContent = member.firstName.charAt(0) + member.lastName.charAt(0);
        age.textContent = member.age + " år";
        if (member.monthlyFee === null) {
            fee.textContent = "Ingen sats";
        } else {
            fee.textContent = member.monthlyFee + " kr. pr. måned";
        }
        belt.textContent = formatBelt(member.beltGrade);
        belt.classList.add(getBeltColor(member.beltGrade));

        await showTeams(container, member.id);

        return member;
    } catch (error) {
        const message = document.createElement("p");
        message.className = "error";
        message.textContent = error.status === 404 ? "Medlemmet findes ikke" : error.message;
        const card = container.querySelector(".card");
        card.replaceChildren(message);
    }
}

async function showTeams(container, memberId) {
    let text = "-";

    try {
        const teamNames = await fetchTeamNamesByMember();
        text = formatTeams(teamNames.get(memberId));
    } catch (error) {
        // Holdene er ekstra information. Siden skal virke, selvom de ikke kan hentes
    }

    for (const element of container.querySelectorAll(".member-teams")) {
        element.textContent = text;
    }
}
