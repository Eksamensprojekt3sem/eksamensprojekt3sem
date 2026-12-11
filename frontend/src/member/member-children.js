import {formatBelt, getBeltColor} from "./member-belt.js";

export function renderChildren(children) {

    if (children.length === 0) {
        const empty = document.createElement("div");
        empty.className = "empty";
        empty.textContent = "Du har ingen børn endnu";
        return empty;
    }

    const list = document.createElement("ul");
    list.className = "list";

    for (const child of children) {
        const listItem = document.createElement("li");
        listItem.className = "list__item";

        const avatar = document.createElement("span");
        avatar.className = "avatar";
        avatar.textContent = child.firstName.charAt(0) + child.lastName.charAt(0);

        const listMain = document.createElement("div");
        listMain.className = "list__main";

        const memberName = document.createElement("a");
        memberName.className = "member__name";
        memberName.textContent = child.firstName + " " + child.lastName;
        memberName.href = "/members/" + child.id;
        memberName.setAttribute("data-navigo", "");

        const memberSub = document.createElement("div");
        memberSub.className = "member__sub";
        memberSub.textContent = child.age + " år";

        const badgeBelt = document.createElement("span");
        badgeBelt.className = "badge belt";
        badgeBelt.classList.add(getBeltColor(child.beltGrade));
        badgeBelt.textContent = formatBelt(child.beltGrade);

        listMain.append(memberName, memberSub);
        listItem.append(avatar, listMain, badgeBelt);
        list.append(listItem);
    }

    return list;
}