import {fetchMember} from "../member/member-api.js";
import {renderGradingForm} from "./grading-form.js";
import {createGrading} from "./grading-api.js";
import {router} from "../common/router.js";

export function GradingPage({id}) {
    const section = document.createElement("section");
    section.className = "grading-page stack";

    const back = document.createElement("a");
    back.href = "/members/" + id;
    back.className = "btn btn--ghost back-link";
    back.textContent = "← Tilbage til medlem";
    back.setAttribute("data-navigo", "");

    const nav = document.createElement("div");
    nav.append(back);

    const h1 = document.createElement("h1");
    h1.textContent = "Registrér graduering";

    const pageError = document.createElement("div");
    pageError.className = "error-msg";
    pageError.hidden = true;

    section.append(nav, h1, pageError);

    showForm(section, back, pageError, id);

    return section;
}

async function showForm(section, back, pageError, id) {
    try {
        const member = await fetchMember(id);
        back.textContent = "← Tilbage til " + member.firstName + " " + member.lastName;

        const form = renderGradingForm(member);
        section.append(form);
        initGradingForm(form, member);
    } catch (error) {
        pageError.textContent = error.status === 404 ? "Medlemmet findes ikke" : error.message;
        pageError.hidden = false;
    }
}

function initGradingForm(form, member) {
    const formError = form.querySelector("#grading-form-error");
    const memberUrl = "/members/" + member.id;

    const cancelButton = form.querySelector(".btn--outline");
    cancelButton.addEventListener("click", () => {
        router.navigate(memberUrl);
    });

    form.addEventListener("submit", async (event) => {
        event.preventDefault();
        hideFormErrors(form);

        const data = Object.fromEntries(new FormData(form));

        try {
            await createGrading(member.id, data);
            router.navigate(memberUrl);
        } catch (error) {
            if (error.status === 400 && Object.keys(error.fieldErrors).length > 0) {
                for (const [name, message] of Object.entries(error.fieldErrors)) {
                    showFieldError(form, name, message);
                }
            } else {
                formError.textContent = error.message;
                formError.hidden = false;
            }
        }
    });
}

function hideFormErrors(form) {
    for (const error of form.querySelectorAll(".error-msg")) {
        error.hidden = true;
    }
}

function showFieldError(form, name, message) {
    const input = form.querySelector(`[name="${name}"]`);
    const error = input?.closest(".form-field, .fieldset")?.querySelector(".error-msg");
    if (!error) {
        return;
    }
    error.textContent = message;
    error.hidden = false;
}