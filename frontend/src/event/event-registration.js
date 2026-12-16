import {createIcon} from "../common/router.js";

function createHeader(id, title) {
    const header = document.createElement("div");
    header.className = "card__header";

    const h2 = document.createElement("h2");
    h2.className = "card__title";
    h2.id = id;
    h2.textContent = title;

    header.append(h2);
    return header;
}

// event: eventet fra siden. registrations: svaret fra my-registrations, altså {open, members}
export function renderMyRegistration(event, registrations, onAction) {
    const section = document.createElement("section");
    section.className = "card card--flush";

    if (event.registrationMode === "INSTRUCTOR_SELECTED") {
        const hint = document.createElement("p");
        hint.className = "hint";
        hint.textContent = "Instruktøren udvælger deltagerne";

        const cardSection = document.createElement("div");
        cardSection.className = "card__section";
        cardSection.append(hint);

        section.append(createHeader("my-registration", "Din tilmelding"), cardSection);
        return section;
    }

    const list = document.createElement("ul");
    list.className = "list";

    for (const member of registrations.members) {
        list.append(renderMemberRow(member, registrations.open, onAction));
    }

    const body = document.createElement("div");
    if (registrations.open) {
        body.className = "card__footer";
        body.append(renderHint(event));
    } else {
        body.className = "card__section";
        body.append(renderLockedNote());
    }

    section.append(createHeader("my-registration", "Din tilmelding"), list, body);
    return section;
}

function renderMemberRow(member, open, onAction) {
    const li = document.createElement("li");
    li.className = "list__item";

    const avatar = document.createElement("span");
    avatar.className = "avatar";
    avatar.textContent = member.firstName[0] + member.lastName[0];

    const name = document.createElement("span");
    name.className = "member__name";
    name.textContent = member.firstName + " " + member.lastName;

    const badge = document.createElement("span");
    if (member.registered) {
        badge.className = "badge status--active";
        badge.append(createIcon("i-check"), " Tilmeldt");
    } else {
        badge.className = "badge";
        badge.textContent = "Ikke tilmeldt";
    }

    const sub = document.createElement("div");
    sub.className = "member__sub";
    sub.append(badge);

    const text = document.createElement("div");
    text.append(name, sub);

    const main = document.createElement("main");
    main.className = "member list__main";
    main.append(avatar, text);

    li.append(main);

    // Er tilmeldingen lukket, vises forklaringen under listen i stedet for knappen
    if (open) {
        li.append(createActionButton(member, onAction));
    }

    return li;
}

function createActionButton(member, onAction) {
    const action = member.registered ? "Afmeld" : "Tilmeld";

    const button = document.createElement("button");
    button.type = "button";
    button.className = "btn btn--sm " + (member.registered ? "btn--danger" : "btn--primary");
    button.textContent = action;

    button.addEventListener("click", async () => {
        const row = button.closest(".list__item");
        const section = button.closest("section");
        const buttons = section.querySelectorAll("button");

        row.querySelector(".error-msg")?.remove();

        buttons.forEach(button => button.disabled = true);

        try {
            await onAction(member);
        } catch (error) {
            const message = document.createElement("p");
            message.className = "error-msg";
            message.textContent = error.message;
            row.append(message);
        } finally {
            buttons.forEach(button => button.disabled = false);
        }
    });

    return button;
}

function formatDateTime(value) {
    return new Date(value).toLocaleString("da-DK", {
        weekday: "long", day: "numeric", month: "long", hour: "2-digit", minute: "2-digit"
    });
}

function renderHint(event) {
    const hint = document.createElement("p");
    hint.className = "hint";
    const until = event.registrationDeadline ?? event.startsAt;
    hint.textContent = "Du kan til- og afmelde frem til " + formatDateTime(until) + ".";
    return hint;
}

function renderLockedNote() {
    const alert = document.createElement("div");
    alert.className = "alert alert--warning";

    const icon = document.createElement("span");
    icon.className = "alert__icon";
    icon.append(createIcon("i-lock"));

    const title = document.createElement("p");
    title.className = "alert__title";
    title.textContent = "Tilmeldingen er låst";

    const text = document.createElement("p");
    text.className = "alert__text";
    text.textContent = "Efter fristen og efter eventets start kan tilmeldingen ikke ændres.";

    const content = document.createElement("div");
    content.append(title, text);

    alert.append(icon, content);
    return alert;
}

// participants: svaret fra participants, altså en liste af {displayName}
export function renderParticipants(participants) {
    const section = document.createElement("section");
    section.className = "card card--flush";

    const header = createHeader("participants", "Deltagere");

    const count = document.createElement("span");
    count.className = "badge";
    count.textContent = participants.length;
    header.append(count);

    section.append(header);

    if (participants.length === 0) {
        const empty = document.createElement("p");
        empty.className = "empty";
        empty.textContent = "Ingen deltagere endnu";
        section.append(empty);
        return section;
    }

    const list = document.createElement("ul");
    list.className = "list";
    for (const participant of participants) {
        list.append(renderParticipantRow(participant));
    }

    section.append(list);
    return section;
}

function renderParticipantRow(participant) {
    const li = document.createElement("li");
    li.className = "list__item";

    const avatar = document.createElement("span");
    avatar.className = "avatar";
    // "Emil H." giver "EH": første bogstav i hvert ord
    avatar.textContent = participant.displayName.split(" ").map(part => part[0]).join("");

    const name = document.createElement("span");
    name.className = "member__name";
    name.textContent = participant.displayName;

    const main = document.createElement("div");
    main.className = "member list__main";
    main.append(avatar, name);

    li.append(main);
    return li;
}