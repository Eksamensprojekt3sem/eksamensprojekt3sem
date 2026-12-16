import {fetchChildren} from "../member/member-api.js";
import {renderChildren} from "../member/member-children.js";
import {router} from "../common/router.js";

// Fylder kortet "Mine børn": børnene med bæltegrad og link til siden, hvor man tilføjer flere
export async function fillChildren(body) {
    const status = document.createElement("p");
    status.className = "text-muted";
    status.textContent = "Henter dine børn...";
    body.append(status);

    let children;

    try {
        children = await fetchChildren();
    } catch (error) {
        status.className = "error";
        status.textContent = error.message;
        return;
    }

    status.remove();

    // Samme liste som på siden Mine børn
    body.append(renderChildren(children));

    const link = document.createElement("a");
    link.href = "/children";
    link.setAttribute("data-navigo", "");
    link.textContent = children.length === 0 ? "Tilføj dit første barn" : "Se og tilføj børn";
    body.append(link);

    // Linkene er lavet efter Navigo startede, så de skal gøres kendt
    router.updatePageLinks();
}
