import {renderChildren} from "./member-children.js";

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
    cardFlush.append(cardHeader, renderChildren([]));

    grid.append(cardFlush);
    stack.append(breadcrumbs, header, grid);

    return stack;
}

function createField(labelText, name, type, required, maxLength, placeholder) {
    const formField = document.createElement("div");
    formField.className = "form-field";

    const label = document.createElement("label");
    label.className = "label";
    label.textContent = labelText;
    label.htmlFor = "child-" + name;

    const input = document.createElement("input");
    input.className = "input";
    input.id = "child-" + name;

}