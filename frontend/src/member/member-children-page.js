import {renderChildren} from "./member-children.js";
import {createIcon} from "../common/router.js";
import {fetchChildren, createChild} from "./member-api.js";

export function MemberChildrenPage() {

    const stack = document.createElement("div");
    stack.className = "stack stack--lg";

    const breadcrumbs = document.createElement("nav");
    breadcrumbs.className = "breadcrumbs";
    breadcrumbs.setAttribute("aria-label", "Brødkrummer");
    const crumbList = document.createElement("ol");

    const homeItem = document.createElement("li");
    const homeLink = document.createElement("a");
    homeLink.href = "/";
    homeLink.setAttribute("data-navigo", "");
    homeLink.textContent = "Oversigt";
    homeItem.appendChild(homeLink);

    const currentItem = document.createElement("li");
    currentItem.setAttribute("aria-current", "page");
    currentItem.textContent = "Mine børn";

    crumbList.append(homeItem, currentItem);
    breadcrumbs.append(crumbList);

    const header = document.createElement("header");
    header.className = "page-header";

    const headerText = document.createElement("div");

    const hHeader = document.createElement("h1");
    hHeader.textContent = "Mine børn";

    const pHeader = document.createElement("p");
    pHeader.textContent = "Børn knyttet til din konto";
    headerText.append(hHeader, pHeader);
    header.append(headerText);

    const grid = document.createElement("div");
    grid.className = "grid grid--sidebar";

    const cardFlush = document.createElement("section");
    cardFlush.className = "card card--flush";

    const cardHeader = document.createElement("div");
    cardHeader.className = "card__header";

    const title = document.createElement("h2");
    title.className = "card__title";
    title.textContent = "Mine børn";

    const badge = document.createElement("span");
    badge.className = "badge";
    badge.textContent = "0";
    cardHeader.append(title, badge);
    cardFlush.append(cardHeader);

    const formCard = document.createElement("section");
    formCard.className = "card";

    const formHeader = document.createElement("div");
    formHeader.className = "card__header";

    const cardTitle = document.createElement("h2");
    cardTitle.className = "card__title";
    cardTitle.textContent = "Tilføj barn";
    formHeader.append(cardTitle);

    const cardBody = document.createElement("div");
    cardBody.className = "card__body";

    const form = document.createElement("form");
    form.className = "stack";

    const nameRow = document.createElement("div");
    nameRow.className = "form-grid form-grid--2";
    nameRow.append(createField("Fornavn", "firstName", "text", true, 100, "Fx Emil"),
        createField("Efternavn", "lastName", "text", true, 100, "Fx Holm"));

    const postRow = document.createElement("div");
    postRow.className = "form-grid form-grid--2";
    postRow.append(createField("Postnummer", "postalCode", "text", true, 4, "Fx 8000"),
        createField("By", "city", "text", true, 255, "Fx Aarhus C"));

    const birthDateField = createField("Fødselsdato", "birthDate", "date", true);

    const addressField = createField("Adresse", "address", "text", true, 255, "Fx Vestergade 12");

    const cprField = createField("CPR-nummer (valgfrit)", "cpr", "text", false, 11, "ddmmåå-xxxx");

    const alert = document.createElement("div");
    alert.className = "alert";

    const alertContent = document.createElement("div");

    const alertTitle = document.createElement("div");
    alertTitle.className = "alert__title";
    alertTitle.textContent = "Startgrad: 10. Kyu";

    const alertText = document.createElement("div");
    alertText.className = "alert__text";
    alertText.textContent = "Alle nye børn starter som 10. Kyu. Instruktøren registrerer en graduering bagefter.";
    alertContent.append(alertTitle, alertText);
    alert.append(alertContent);

    const errorMessage = document.createElement("p");
    errorMessage.className = "error-msg";
    errorMessage.hidden = true;

    const button = document.createElement("button");
    button.className = "btn btn--primary";
    button.type = "submit";
    button.append(createIcon("i-plus"), "Tilføj barn");
    form.append(nameRow, birthDateField, addressField, postRow, cprField, alert, errorMessage, button);
    cardBody.append(form);
    formCard.append(formHeader, cardBody);
    grid.append(cardFlush, formCard);

    stack.append(breadcrumbs, header, grid);

    showChildren(cardFlush, badge);
    initChildrenForm(form, cardFlush, badge, errorMessage);

    return stack;
}

function createField(labelText, name, type, required, maxLength, placeholder) {
    const formField = document.createElement("div");
    formField.className = "form-field";

    const label = document.createElement("label");
    label.className = "label";
    label.htmlFor = "child-" + name;
    label.append(labelText);

    if (required) {
        const star = document.createElement("span");
        star.className = "req";
        star.textContent = " *";
        label.append(star);
    }

    const input = document.createElement("input");
    input.className = "input";
    input.id = "child-" + name;
    input.name = name;
    input.type = type;
    input.required = required;
    if (maxLength) {
        input.maxLength = maxLength;
    }
    if (placeholder) {
        input.placeholder = placeholder;
    }
    formField.append(label, input);

    return formField;
}

async function showChildren(card, badge) {
    const oldList = card.querySelector(".list, .empty");
    if (oldList) {
        oldList.remove();
    }

    const children = await fetchChildren();
    badge.textContent = children.length;
    card.append(renderChildren(children));
}

function initChildrenForm(form, card, countBadge, errorMessage) {
    form.addEventListener("submit", async (event) => {
        event.preventDefault();
        errorMessage.hidden = true;

        const data = Object.fromEntries(new FormData(form));

        try {
            await createChild(data);
            form.reset();
            showChildren(card, countBadge);
        } catch (error) {
            errorMessage.textContent = error.message;
            errorMessage.hidden = false;
        }
    });
}
