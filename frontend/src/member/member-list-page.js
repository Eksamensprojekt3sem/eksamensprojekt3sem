import {showMembers} from "./member-list.js";
import {initMemberSearch} from "./member-search.js";

export function MemberListPage() {
    const div = document.createElement("div");
    div.className = "member-list-page stack stack--lg";

    const header = document.createElement("header");
    header.className = "page-header";

    const h1 = document.createElement("h1");
    h1.textContent = "Medlemmer";

    header.append(h1);

    div.append(header);

    const formField = document.createElement("div");
    formField.className = "form-field";

    const label = document.createElement("label");
    label.className = "label";
    label.textContent = "Søg efter navn";

    const input = document.createElement("input");
    input.className = "input";
    input.type = "search";
    input.id = "member-search-input";
    input.placeholder = "Søg efter navn";

    label.htmlFor = "member-search-input";
    formField.append(label);
    formField.append(input);

    div.append(formField);

    const memberList = document.createElement("div");
    memberList.className = "card table-wrap";
    memberList.id = "member-list";

    div.append(memberList);

    const emptyState = document.createElement("div");
    emptyState.className = "empty";
    emptyState.id = "member-empty-state";
    emptyState.hidden = true;

    const errorMessage = document.createElement("div");
    errorMessage.className = "error-msg";
    errorMessage.id = "member-error-message";
    errorMessage.hidden = true;

    div.append(emptyState);
    div.append(errorMessage);

    showMembers(memberList);
    initMemberSearch(input, memberList)

    return div;

}



