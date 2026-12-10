export function renderChildren(children) {

    if (children.length === 0) {
        const empty = document.createElement("div");
        empty.className = "empty";
        empty.textContent = "Du har ingen børn endnu";
        return empty;
    }

    const list = document.createElement("ul");
    list.className = "list";

    const listItem = document.createElement("li");
    li.className = "list__item";

    const avatar = document.createElement("span");
    avatar.className = "avatar";
    avatar.textContent = "EH";

    const listMain = document.createElement("div");
    listMain.className = "list__main";
    listItem.append(avatar, listMain);

    const memberName = document.createElement("a");
    memberName.className = "member__name";
    memberName.children.namedItem(name);
    memberName.href = "/members/";
    memberName.id = "data-navigo";

}