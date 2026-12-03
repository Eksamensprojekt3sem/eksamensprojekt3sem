export function renderTeamList(teams) {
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

        const span = document.createElement("span");
        span.className = "avatar";
        span.textContent = team.name[0];

        const div = document.createElement("div");
        div.className = "list__main";

        const strong = document.createElement("strong");
        strong.textContent = team.name;

        const small = document.createElement("small");
        small.className = "text-muted";
        small.textContent = team.description;
        div.append(strong, small);
        li.append(span, div);
        ul.append(li);
    }

    return ul;
}