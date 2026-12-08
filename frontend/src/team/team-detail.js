import {formatBelt, getBeltColor} from "../member/member-belt.js";
import {createIcon} from "../common/router.js";

// actions: { onAdd(member), onRemove(member), search, onSearch(text) }
export function renderTeamDetail(team, available, candidates, isAdmin, actions) {
    const page = document.createElement("div");

    const layout = document.createElement("div");
    layout.className = "grid grid--2";

    const memberRows = team.students.map(member => createRow({
        initials: member.firstName.charAt(0) + member.lastName.charAt(0),
        name: member.firstName + " " + member.lastName,
        href: "/members/" + member.id,
        sub: member.age + " år",
        badge: createBeltBadge(member.beltGrade),
        button: createActionButton("Fjern", "btn btn--danger btn--sm", () => actions.onRemove(member))
    }));

    const instructorRows = team.instructors.map(instructor => createRow({
        initials: instructor.firstName.charAt(0) + instructor.lastName.charAt(0),
        name: instructor.firstName + " " + instructor.lastName,
        sub: "Instruktør",
        button: isAdmin
            ? createActionButton("Fjern", "btn btn--danger btn--sm", () => actions.onRemoveInstructor(instructor))
            : null
    }));

    const membersCard = createCard("Medlemmer på holdet", team.students.length, memberRows, "Ingen medlemmer på holdet");
    const instructorsCard = createCard("Instruktører", team.instructors.length, instructorRows, "Ingen instruktører på holdet");
    const availableCard = createAvailableCard(available, actions);

    if (isAdmin) {
        instructorsCard.append(createInstructorForm(candidates, actions));
    }

    const rightColumn = document.createElement("div");
    rightColumn.className = "stack";
    rightColumn.append(instructorsCard, availableCard);

    layout.append(membersCard, rightColumn);
    page.append(createPageTop(team), layout);

    return page;
}

function createPageTop(team) {
    const backLink = document.createElement("a");
    backLink.className = "btn btn--ghost btn--sm back-link";
    backLink.href = "/teams";
    backLink.setAttribute("data-navigo", "");
    backLink.append(createIcon("i-arrow-left"), "Tilbage til hold");

    const pageHeader = document.createElement("header");
    pageHeader.className = "page-header";

    const headerText = document.createElement("div");

    const heading = document.createElement("h1");
    heading.textContent = team.name;

    const description = document.createElement("p");
    description.textContent = team.description;

    headerText.append(heading, description);
    pageHeader.append(headerText);

    const top = document.createElement("div");
    top.append(backLink, pageHeader);

    return top;
}

function createCardHeader(title, count) {
    const cardHeader = document.createElement("div");
    cardHeader.className = "card__header";

    const heading = document.createElement("h2");
    heading.className = "card__title";
    heading.textContent = title;

    const countBadge = document.createElement("span");
    countBadge.className = "badge";
    countBadge.textContent = count;

    cardHeader.append(heading, countBadge);

    return cardHeader;
}

// Kortet "Tilføj medlem": alle medlemmer, der ikke er på holdet, med et søgefelt der filtrerer listen
function createAvailableCard(available, actions) {
    const card = document.createElement("section");
    card.className = "card card--flush";

    const searchSection = document.createElement("div");
    searchSection.className = "card__section";

    const formField = document.createElement("div");
    formField.className = "form-field";

    const label = document.createElement("label");
    label.className = "label";
    label.htmlFor = "team-member-search-input";
    label.textContent = "Søg efter navn";

    const input = document.createElement("input");
    input.className = "input";
    input.type = "search";
    input.id = "team-member-search-input";
    input.placeholder = "Søg efter navn";
    input.value = actions.search;

    formField.append(label, input);
    searchSection.append(formField);

    const listArea = document.createElement("div");

    function showList() {
        const query = input.value.trim().toLowerCase();

        const matches = available.filter(member =>
            (member.firstName + " " + member.lastName).toLowerCase().includes(query));

        const rows = matches.map(member => createRow({
            initials: member.firstName.charAt(0) + member.lastName.charAt(0),
            name: member.firstName + " " + member.lastName,
            href: "/members/" + member.id,
            sub: member.age + " år",
            button: createActionButton("Tilføj", "btn btn--outline btn--sm", () => actions.onAdd(member))
        }));

        const emptyText = available.length === 0
            ? "Alle medlemmer er allerede på holdet"
            : "Ingen medlemmer matcher søgningen";

        listArea.replaceChildren(...createListContent(rows, emptyText));
    }

    input.addEventListener("input", () => {
        actions.onSearch(input.value);
        showList();
    });

    showList();

    // Overskriften står øverst, derefter søgefeltet og listen
    card.append(createCardHeader("Tilføj medlem", available.length), searchSection, listArea);

    return card;
}

function createCard(title, count, rows, emptyText) {
    const card = document.createElement("section");
    card.className = "card card--flush";

    card.append(createCardHeader(title, count), ...createListContent(rows, emptyText));

    return card;
}

// Selve listen, eller en tekst hvis der ingen rækker er
function createListContent(rows, emptyText) {
    if (rows.length === 0) {
        const emptyMessage = document.createElement("p");
        emptyMessage.className = "empty";
        emptyMessage.textContent = emptyText;
        return [emptyMessage];
    }

    const list = document.createElement("ul");
    list.className = "list";
    list.append(...rows);
    return [list];
}

function createRow({initials, name, href, sub, badge, button}) {
    const row = document.createElement("li");
    row.className = "list__item";

    const mainArea = document.createElement("div");
    mainArea.className = "member list__main";

    const avatar = document.createElement("span");
    avatar.className = "avatar";
    avatar.textContent = initials;

    // Link hvis der er en href, ellers bare tekst
    const nameLabel = document.createElement(href ? "a" : "span");
    nameLabel.className = "member__name";
    nameLabel.textContent = name;
    if (href) {
        nameLabel.href = href;
        nameLabel.setAttribute("data-navigo", "");
    }

    const subText = document.createElement("div");
    subText.className = "member__sub";
    subText.textContent = sub;

    const textBlock = document.createElement("div");
    textBlock.append(nameLabel, subText);

    mainArea.append(avatar, textBlock);
    row.append(mainArea);

    if (badge) {
        row.append(badge);
    }
    if (button) {
        row.append(button);
    }

    return row;
}

function createBeltBadge(beltGrade) {
    const badge = document.createElement("span");
    badge.className = "badge belt";
    badge.classList.add(getBeltColor(beltGrade));
    badge.textContent = formatBelt(beltGrade);

    return badge;
}

function createButton(text, className) {
    const button = document.createElement("button");
    button.type = "button";
    button.className = className;
    button.textContent = text;
    return button;
}

// Knap der er deaktiveret, mens kaldet kører. Ved succes bygges siden om, så knappen forsvinder.
// Fejl vises af siden (.error-msg), så knappen skal bare aktiveres igen.
function createActionButton(text, className, action) {
    const button = createButton(text, className);

    button.addEventListener("click", async () => {
        button.disabled = true;

        try {
            await action();
        } finally {
            button.disabled = false;
        }
    });

    return button;
}

function createInstructorForm(candidates, actions) {
    const form = document.createElement("form");
    form.className = "card__section stack";

    const field = document.createElement("div");
    field.className = "form-field";

    const label = document.createElement("label");
    label.className = "label";
    label.htmlFor = "new-instructor";
    label.textContent = "Tilføj instruktør";

    const select = document.createElement("select");
    select.className = "select";
    select.id = "new-instructor";

    const placeholder = document.createElement("option");
    placeholder.value = "";
    placeholder.textContent = "Vælg instruktør…";
    select.append(placeholder);

    for (const candidate of candidates) {
        const option = document.createElement("option");
        option.value = candidate.id;
        option.textContent = candidate.firstName + " " + candidate.lastName;
        select.append(option);
    }

    field.append(label, select);

    const submit = document.createElement("button");
    submit.type = "submit";
    submit.className = "btn btn--primary";
    submit.textContent = "Tilføj instruktør";

    // Knappen er deaktiveret, til der er valgt en instruktør
    submit.disabled = true;

    select.addEventListener("change", () => {
        submit.disabled = select.value === "";
    });

    form.addEventListener("submit", async (event) => {
        event.preventDefault();

        if (select.value === "") {
            return;
        }

        submit.disabled = true;

        try {
            await actions.onAddInstructor(Number(select.value));
        } finally {
            submit.disabled = select.value === "";
        }
    });

    form.append(field, submit);

    return form;
}