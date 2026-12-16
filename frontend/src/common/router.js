import {pages, NotFoundPage} from "./pages.js";
import {leaveAuthLayout} from "../auth/login-page.js";
import {getUser, loadUser} from "./session.js";

// Routeren bruger Navigo, som er indlæst som script i index.html.
// Eksporteres, så andre filer (fx shell.js og api.js) kan skifte side.
export const router = new Navigo("/");

// Bygger menuen i sidebaren ud fra listen over sider i pages.js
function renderNav() {
    const list = document.querySelector("#nav");
    list.replaceChildren(); // tøm listen, så menuen ikke bliver dobbelt

    const user = getUser();

    for (const page of pages) {
        // Sider med nav: false skal ikke vises i menuen
        if (!page.nav) {
            continue;
        }

        if (page.roles && (!user || !page.roles.some(role => user.roles.includes(role)))) {
            continue;
        }


        const a = document.createElement("a");
        a.className = "nav__link";
        a.href = page.path;
        a.append(createIcon(page.icon), page.label); // ikon efterfulgt af teksten
        a.setAttribute("data-navigo", ""); // får Navigo til at håndtere klikket uden at genindlæse siden

        const li = document.createElement("li");
        li.append(a);
        list.append(li);
    }
}

const roleNames = {
    ROLE_ADMIN: "Administrator",
    ROLE_INSTRUCTOR: "Instruktør",
    ROLE_MEMBER: "Medlem",
    ROLE_PARENT: "Forælder",
    ROLE_TABLET: "Tablet"
};

// Viser rolle og e-mail på den bruger, der er logget ind, ved siden af Log ud-knappen
function renderCurrentUser() {
    const container = document.querySelector("#current-user");
    container.replaceChildren();

    const user = getUser();

    if (!user) {
        return;
    }

    const avatar = document.createElement("span");
    avatar.className = "avatar";
    avatar.textContent = user.username.slice(0, 2).toUpperCase();

    const role = document.createElement("span");
    role.className = "sidebar__role";
    role.textContent = user.roles.map(key => roleNames[key] ?? key).join(", ");

    const name = document.createElement("span");
    name.className = "sidebar__name";
    name.textContent = user.username;

    const text = document.createElement("span");
    text.append(role, name);

    container.append(avatar, text);
}

// Giver det menupunkt, der svarer til den aktuelle side, klassen is-active
function markActiveLink() {
    const links = document.querySelectorAll(".nav__link");

    for (const a of links) {
        a.classList.toggle("is-active", a.pathname === location.pathname);
    }
}

// Laver et ikon fra filen img/icons.svg, fx createIcon("i-home")
export function createIcon(name) {
    // SVG-elementer skal laves med createElementNS, ellers vises de ikke
    const svg = document.createElementNS("http://www.w3.org/2000/svg", "svg");
    svg.setAttribute("class", "icon");

    const use = document.createElementNS("http://www.w3.org/2000/svg", "use");
    use.setAttribute("href", "/img/icons.svg#" + name);

    svg.append(use);
    return svg;
}

// Viser en side i #app
async function render(pageComponent, data) {
    const app = document.querySelector("#app");

    leaveAuthLayout();
    const el = await pageComponent(data); // siden bygges (nogle venter på data) --- siden får fx { id: "1" }

    // Menuen bygges, før routeren starter, så linkene er med, når siden vises første gang
    renderNav();
    renderCurrentUser();

    app.replaceChildren(el); // erstat det gamle indhold med den nye side

    // Links på den nye side skal også håndteres af Navigo
    router.updatePageLinks();
    markActiveLink();
}

// Må brugeren se siden? Ikke logget ind sendes til login, og logget ind skal man ikke se login igen
// Returnerer false, hvis brugeren er sendt et andet sted hen
function allowed(page) {
    if (!getUser() && !page.public) {
        router.navigate("/login");
        return false;
    }

    if (isTablet(getUser()) && !page.path.startsWith("/checkin")) {
        router.navigate("/checkin");
        return false;
    }

    if (getUser() && page.path === "/login") {
        router.navigate(homePath(getUser()));
        return false;
    }

    const user = getUser();

    if (page.roles && (!user || !page.roles.some(role => user.roles.includes(role)))) {
        router.navigate("/");
        return false;
    }

    return true;
}

export function isTablet(user) {
    return Boolean(user?.roles.includes("ROLE_TABLET"));
}

export function homePath(user) {
    return isTablet(user) ? "/checkin" : "/";
}

// En rute for hver side i listen. Vagten tjekker, før siden vises
for (const page of pages) {
    router.on(page.path, ({data}) => {
        if (allowed(page)) {
            render(page.render, data);
        }
    });
}

// Adresser, der ikke findes, viser "Siden findes ikke". Uden login går man til login i stedet
router.notFound(() => {
    const user = getUser();

    if (isTablet(user)) {
        router.navigate("/checkin");
    } else if (user) {
        render(NotFoundPage);
    } else {
        router.navigate("/login");
    }
});

// Find ud af, om der allerede er en session, før routeren starter.
// Hent brugeren først, så allowed ved, om man er logget ind
await loadUser();

// Find ud af, hvilken side adressen i browseren hører til, og vis den
router.resolve();