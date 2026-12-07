import {formatBelt} from "../member/member-belt.js";
import {getBeltColor} from "../member/member-belt.js";
import {createIcon} from "../common/router.js";

function renderGradingResult(result) {
    const div = document.createElement("div");
    div.className = "flex flex-wrap items-center gap-2";

    const span = document.createElement("span");
    if (result === "PASSED" || result === "PASSED_KALI") {
        span.className = "badge status--active";
        span.append(createIcon("i-check"), " Bestået");
    } else {
        span.className = "badge status--overdue";
        span.append(createIcon("i-x"), " Ikke bestået");
    }

     div.append(span);

     if (result === "PASSED_KALI") {
         const span2 = document.createElement("span");
         span2.className = "badge grading-kali";
        span2.append(createIcon("i-alert"), " Kali-grad");

         div.append(span2);
     }
     return div;
}


function renderBeltBadge(grade) {

    const span = document.createElement("span");
    span.className = "badge belt";

    const beltColor = getBeltColor(grade);
    span.classList.add(beltColor);
    span.textContent = formatBelt(grade);

    return span;
}


function formatDate(date) {

    const format = new Date(date);

   return format.toLocaleDateString("da-DK", {
        day: "numeric",
        month: "long",
       year: "numeric",
       timeZone: "UTC"
    });
}


function renderGradingItem(grading) {
    const li = document.createElement("li");
    li.className = "grading-item";

    const icon = document.createElement("span");
    icon.className = "grading-item__icon";

    if (grading.result === "PASSED") {
        icon.append(createIcon("i-check-circle"));
        icon.classList.add("grading-item__icon--passed");
    } else if (grading.result === "PASSED_KALI") {
        icon.append(createIcon("i-alert"));
        icon.classList.add("grading-item__icon--kali");
    } else {
        icon.append(createIcon("i-x"));
        icon.classList.add("grading-item__icon--failed");
    }

    const content = document.createElement("div");
    content.className = "grading-item__content stack stack--sm";

    const date = document.createElement("p");
    date.textContent = formatDate(grading.gradedOn);

    const badges = document.createElement("div");
    badges.className = "flex flex-wrap items-center gap-2";

    badges.append(
        renderBeltBadge(grading.grade),
        renderGradingResult(grading.result)
    );

    content.append(date, badges);

    if (grading.comment) {
        const comment = document.createElement("p");
        comment.className = "text-muted wrap-anywhere";
        comment.textContent = grading.comment;

        content.append(comment);
    }

    li.append(icon, content);

    return li;
}


function renderLatestComment(grading) {
    const section = document.createElement("section");
    section.className = "card grading-latest";

    const body = document.createElement("div");
    body.className = "card__body stack";

    const title = document.createElement("h2");
    title.className = "card__title";
    title.textContent = "Seneste gradueringskommentar";

    const date = document.createElement("p");
    date.className = "text-muted";
    date.textContent = formatDate(grading.gradedOn);

    const badges = document.createElement("div");
    badges.className = "flex flex-wrap items-center gap-2";

    badges.append(
        renderBeltBadge(grading.grade),
        renderGradingResult(grading.result)
    );

    const comment = document.createElement("p");
    comment.className = "wrap-anywhere";
    comment.textContent = grading.comment;

    body.append(title, date, badges, comment);
    section.append(body);

    return section;
}


export function renderGradingHistory(gradings) {
    const div = document.createElement("div");
    div.className = "grading-history stack";

    const section = document.createElement("section");
    section.className = "card";

    const header = document.createElement("div");
    header.className = "card__header";

    const h2 = document.createElement("h2");
    h2.className = "card__title";
    h2.textContent = "Gradueringshistorik";

    const meta = document.createElement("p");
    meta.className = "card__meta";
    meta.textContent = gradings.length === 1
        ? "1 graduering"
        : gradings.length + " gradueringer";

    if (gradings.length > 1) {
        meta.textContent += " · nyeste først";
    }

    header.append(h2, meta);
    section.append(header);
    div.append(section);

    if (gradings.length === 0) {
        const message = document.createElement("p");
        message.className = "empty";
        message.textContent = "Ingen graduering endnu";

        section.append(message);

        return div;
    }

    const latestGrading = gradings[0];

    if (latestGrading.comment) {
        div.prepend(renderLatestComment(latestGrading));
    }

    const body = document.createElement("div");
    body.className = "card__body";

    const list = document.createElement("ul");
    list.className = "grading-timeline";

    gradings.forEach(grading => {
        list.append(renderGradingItem(grading));
    });

    body.append(list);
    section.append(body);

    return div;
}