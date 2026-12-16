import {fetchMember} from "../member/member-api.js";
import {formatBelt, getBeltColor, nextBelt} from "../member/member-belt.js";
import {router} from "../common/router.js";

// Fylder kortet "Din bæltegrad": nuværende grad, den næste og link til gradueringshistorikken
export async function fillBelt(body) {
    const status = document.createElement("p");
    status.className = "text-muted";
    status.textContent = "Henter din bæltegrad...";
    body.append(status);

    let member;

    try {
        // "mine" er det samme som på siden Min profil
        member = await fetchMember("mine");
    } catch (error) {
        status.className = "error";
        status.textContent = error.message;
        return;
    }

    status.remove();

    const belt = document.createElement("span");
    belt.className = "badge belt belt--lg " + getBeltColor(member.beltGrade);
    belt.textContent = formatBelt(member.beltGrade);

    const next = document.createElement("p");
    next.className = "text-muted";
    next.textContent = nextText(member.beltGrade);

    const link = document.createElement("a");
    link.href = "/members/mine";
    link.setAttribute("data-navigo", "");
    link.textContent = "Se din gradueringshistorik";

    body.append(belt, next, link);

    // Linket er lavet efter Navigo startede, så det skal gøres kendt
    router.updatePageLinks();
}

// "Næste grad: 6. Kyu", eller en tekst hvis medlemmet er på den højeste grad
function nextText(beltGrade) {
    const next = nextBelt(beltGrade);

    return next ? "Næste grad: " + formatBelt(next) : "Du har den højeste grad.";
}
