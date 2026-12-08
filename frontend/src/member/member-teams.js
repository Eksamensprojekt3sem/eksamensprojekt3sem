import {getTeam, getTeams} from "../team/team-api.js";

export async function fetchTeamNamesByMember() {
    const teams = await getTeams();
    const namesByMember = new Map();

    for (const team of teams) {
        const details = await getTeam(team.id);

        for (const student of details.students) {
            addTeamName(namesByMember, student.id, details.name);
        }

        for (const instructor of details.instructors) {
            addTeamName(namesByMember, instructor.id, details.name);
        }
    }

    return namesByMember;
}

function addTeamName(namesByMember, memberId, teamName) {
    if (!namesByMember.has(memberId)) {
        namesByMember.set(memberId, []);
    }

    namesByMember.get(memberId).push(teamName);
}

export function formatTeams(names) {
    return names && names.length > 0 ? names.join(", ") : "Ingen hold";
}