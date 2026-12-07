export function renderTeamList(teams, canOpen) {
    if (teams.length === 0) {
        const empty = document.createElement("div");
        empty.className = "empty";
        empty.textContent = "Ingen hold endnu";
        return empty;
    }

    const ul = document.createElement("ul");
    ul.className = "list";

    for (const team of teams) {
        const li = document.createElement("li");
        li.className = "list__item";

        const div = document.createElement("div");
        div.className = "list__main";

        const name = document.createElement(canOpen ? "a" : "div");
        name.className = "member__name";
        name.textContent = team.name;
        if (canOpen) {
            name.href = "/teams/" + team.id;
            name.setAttribute("data-navigo", "");
        }

        const small = document.createElement("div");
        small.className = "member__sub";
        small.textContent = team.description;
        div.append(name, small);
        li.append(div);
        ul.append(li);
    }

    return ul;
}