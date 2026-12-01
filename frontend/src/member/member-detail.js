// KYU_5 -> "5. Kyu", DAN_1 -> "1. Dan"
import {fetchMember} from "./member-api.js";

function formatBelt(beltGrade) {
    const [type, number] = beltGrade.split("_")
    return number + ". " + (type === "KYU" ? "Kyu" : "Dan");
}

// Henter medlemmet og skriver navn og bæltegrad ind på medlemssiden
export async function showMember(container, id){
    const name = container.querySelector("h1");
    const belt = container.querySelector(".member-belt");

    try {
        const member = await fetchMember(id);
        name.textContent = member.firstName + " " + member.lastName;
        belt.textContent = formatBelt(member.beltGrade);
    } catch (error) {
        const message = document.createElement("p");
        message.className = "error";
        message.textContent = error.status === 404 ? "Medlemmet findes ikke" : error.message;
        const card = container.querySelector(".card");
        card.replaceChildren(message);
    }
}