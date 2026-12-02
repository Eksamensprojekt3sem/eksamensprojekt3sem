// KYU_5 -> "5. Kyu", DAN_1 -> "1. Dan"
import {fetchMember} from "./member-api.js";
import {formatBelt, beltColor} from "./member-belt.js";

// Henter medlemmet og skriver navn og bæltegrad ind på medlemssiden
export async function showMember(container, id){
    const name = container.querySelector("h1");
    const belt = container.querySelector(".member-belt");

    try {
        const member = await fetchMember(id);
        name.textContent = member.firstName + " " + member.lastName;
        belt.textContent = formatBelt(member.beltGrade);
        belt.classList.add("belt--" + beltColor(member.beltGrade));
    } catch (error) {
        const message = document.createElement("p");
        message.className = "error";
        message.textContent = error.status === 404 ? "Medlemmet findes ikke" : error.message;
        const card = container.querySelector(".card");
        card.replaceChildren(message);
    }
}