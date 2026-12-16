import {fetchEventsThisAndNextMonth} from "./home-api.js";
import {fetchMember} from "../member/member-api.js";
import {getTeam, getTeams} from "../team/team-api.js";
import {formatWhen, pickUpcoming} from "./home-events.js";
import {router} from "../common/router.js";

// Fylder kortet "Næste træning": instruktørens næste træning, på et af instruktørens hold
// eller for hele klubben
export async function fillNextTraining(body) {
    const status = document.createElement("p");
    status.className = "text-muted";
    status.textContent = "Henter din næste træning...";
    body.append(status);

    let next;

    try {
        next = await findNextTraining();
    } catch (error) {
        status.className = "error";
        status.textContent = error.message;
        return;
    }

    if (!next) {
        status.textContent = "Ingen kommende træninger.";
        return;
    }

    status.remove();
    body.append(buildTraining(next.event, next.teamName));

    // Linket er lavet efter Navigo startede, så det skal gøres kendt
    router.updatePageLinks();
}

async function findNextTraining() {
    // "mine" er det samme som på siden Min profil
    const me = await fetchMember("mine");
    const myTeams = await fetchMyTeams(me.id);

    const events = await fetchEventsThisAndNextMonth();

    // Kun træninger, og kun for mine hold eller hele klubben (teamId er null)
    const trainings = events.filter((event) =>
        event.type === "TRAINING" && (event.teamId === null || myTeams.has(event.teamId))
    );

    const [event] = pickUpcoming(trainings, new Date(), 1);

    if (!event) {
        return null;
    }

    return {event, teamName: event.teamId === null ? "Hele klubben" : myTeams.get(event.teamId)};
}

// De hold, hvor medlemmet er instruktør, som et Map fra holdets id til holdets navn
async function fetchMyTeams(memberId) {
    const teams = await getTeams();
    const details = await Promise.all(teams.map((team) => getTeam(team.id)));

    const myTeams = new Map();

    for (const team of details) {
        if (team.instructors.some((instructor) => instructor.id === memberId)) {
            myTeams.set(team.id, team.name);
        }
    }

    return myTeams;
}

function buildTraining(event, teamName) {
    const box = document.createElement("div");
    box.className = "stack stack--sm";

    const link = document.createElement("a");
    link.className = "member__name";
    link.href = "/events/" + event.id;
    link.setAttribute("data-navigo", "");
    link.textContent = event.title;

    const when = document.createElement("div");
    when.className = "member__sub";
    when.textContent = formatWhen(event.startsAt);

    const team = document.createElement("span");
    team.className = "badge";
    team.textContent = teamName;

    const badges = document.createElement("div");
    badges.className = "btn-group";
    badges.append(team);

    box.append(link, when, badges);
    return box;
}
