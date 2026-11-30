import {router} from "../common/router.js";
import {fetchMe} from "./home-api.js";
import {mainRole, renderRoleActions, renderRoleSections, renderRoleSwitch, roleLabel, showCurrentUser} from "./home-menu.js";

export async function HomePage() {
    const page = document.createElement("div");
    page.className = "stack stack--lg";

    let me;

    try {
        me = await fetchMe();
    } catch (error) {
        // 401: api.js har allerede sendt brugeren til /login, så der vises ingen fejl
        if (error.status !== 401) {
            const message = document.createElement("p");
            message.className = "error";
            message.textContent = error.message;
            page.append(message);
        }

        return page;
    }

    showCurrentUser(document.querySelector(".sidebar__who"), me);

    const header = document.createElement("header");
    header.className = "page-header";

    const titleBox = document.createElement("div");
    const h1 = document.createElement("h1");
    h1.textContent = "Velkommen!";
    const p = document.createElement("p");
    titleBox.append(h1, p);

    // Knapper til at skifte rolle (tom, hvis brugeren kun har én)
    const switcher = document.createElement("div");
    switcher.className = "btn-group";

    // Genveje til den valgte rolle, fx "Opret event"
    const actions = document.createElement("div");

    header.append(titleBox, switcher, actions);

    // Kort til den valgte rolle. Alle viser "Kommer senere", indtil de bygges
    const sections = document.createElement("div");
    sections.className = "grid grid--2";

    // Den rolle, forsiden viser lige nu. Starter på den vigtigste
    let active = mainRole(me.roles);

    // Tegner alt, der afhænger af den valgte rolle
    function update() {
        p.textContent = "Oversigt for " + roleLabel([active]);

        renderRoleSwitch(switcher, me.roles, active, (role) => {
            active = role;
            update();
        });
        renderRoleActions(actions, [active]);
        renderRoleSections(sections, [active]);

        // Nye links skal også håndteres af Navigo
        router.updatePageLinks();
    }

    update();

    page.append(header, sections);
    return page;
}