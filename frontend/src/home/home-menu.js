import {createIcon} from "../common/router.js";

// Genveje i sidehovedet. Senere stories tilføjer en linje her
const MENU_ITEMS = [
    {label: "Opret event", path: "/events/new", icon: "i-plus", roles: ["ROLE_ADMIN", "ROLE_INSTRUCTOR"]},
];

// Kort på forsiden. Hver story, der bygger et kort, fjerner "Kommer senere" for det
const SECTIONS = [
    {title: "Afventer dig", roles: ["ROLE_ADMIN"]},
    {title: "Klubben i tal", roles: ["ROLE_ADMIN"]},
    {title: "Næste træning", roles: ["ROLE_INSTRUCTOR"]},
    {title: "Næste event", roles: ["ROLE_MEMBER"]},
    {title: "Din bæltegrad", roles: ["ROLE_MEMBER"]},
    {title: "Mine børn", roles: ["ROLE_PARENT"]},
    {title: "Kommende events", roles: ["ROLE_ADMIN", "ROLE_INSTRUCTOR", "ROLE_MEMBER", "ROLE_PARENT"]},
];

// Sorteret efter vigtighed: har brugeren flere roller, vises den første
const ROLE_LABELS = [
    {role: "ROLE_ADMIN", label: "Administrator"},
    {role: "ROLE_INSTRUCTOR", label: "Instruktør"},
    {role: "ROLE_PARENT", label: "Forælder"},
    {role: "ROLE_MEMBER", label: "Medlem"},
];

// Må brugeren se punktet? Ja, hvis mindst én af brugerens roller står på punktet
function maySee(item, userRoles) {
    return item.roles.some((role) => userRoles.includes(role));
}

export function roleLabel(roles) {
    const found = ROLE_LABELS.find((r) => roles.includes(r.role));
    return found ? found.label : "";
}

export function mainRole(roles) {
    const found = ROLE_LABELS.find((r) => roles.includes(r.role));
    return found ? found.role : null;
}

// Knapper til at skifte rolle. Vises kun, hvis brugeren har mere end én
export function renderRoleSwitch(container, roles, active, onChange) {
    container.replaceChildren();

    const myRoles = ROLE_LABELS.filter((r) => roles.includes(r.role));
    if (myRoles.length < 2) {
        return;
    }

    for (const r of myRoles) {
        const isActive = r.role === active;

        const button = document.createElement("button");
        button.type = "button";
        button.className = "btn btn--sm " + (isActive ? "btn--secondary" : "btn--outline");
        button.textContent = r.label;
        button.addEventListener("click", () => onChange(r.role));

        container.append(button);
    }
}

// Avatar, rolle og e-mail i øverste højre hjørne
export function showCurrentUser(container, me) {
    const avatar = document.createElement("span");
    avatar.className = "avatar";
    avatar.textContent = me.username[0].toUpperCase();

    const role = document.createElement("span");
    role.className = "sidebar__role";
    role.textContent = roleLabel(me.roles);

    const name = document.createElement("span");
    name.className = "sidebar__name";
    name.textContent = me.username;

    const text = document.createElement("span");
    text.append(role, name);

    container.replaceChildren(avatar, text);
}

// Genvejsknapper i sidehovedet, fx "Opret event"
export function renderRoleActions(container, roles) {
    container.replaceChildren();

    for (const item of MENU_ITEMS.filter((i) => maySee(i, roles))) {
        const a = document.createElement("a");
        a.className = "btn btn--primary";
        a.href = item.path;
        a.setAttribute("data-navigo", "");

        if (item.icon) {
            a.append(createIcon(item.icon));
        }
        a.append(item.label);

        container.append(a);
    }
}

// Kort på forsiden, alle med "Kommer senere" indtil de bygges
export function renderRoleSections(container, roles) {
    container.replaceChildren();

    for (const section of SECTIONS.filter((s) => maySee(s, roles))) {
        const card = document.createElement("section");
        card.className = "card";

        const body = document.createElement("div");
        body.className = "card__body stack stack--sm";

        const title = document.createElement("h2");
        title.className = "card__title";
        title.textContent = section.title;

        const text = document.createElement("p");
        text.className = "text-muted";
        text.textContent = "Kommer senere";

        body.append(title, text);
        card.append(body);
        container.append(card);
    }
}