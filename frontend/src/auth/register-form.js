import {register} from "./register-api.js";
import {router} from "../common/router.js";

const EMAIL_TAKEN = "Der findes allerede en konto med den e-mail";
const PASSWORD_MISMATCH = "Adgangskoderne er ikke ens";

export function initRegisterForm(form, registerAlert) {
    const submitBtn = form.querySelector("button[type='submit']");

    function setLoading(isLoading) {
        submitBtn.disabled = isLoading;

        if (isLoading) {
            const spinner = document.createElement("span");
            spinner.className = "spinner";

            submitBtn.replaceChildren(spinner, "Opretter konto…");
        } else {
            submitBtn.replaceChildren("Opret konto");
        }
    }

    // Skjuler fejlen fra sidste forsøg
    function hideRegisterErrors(registerAlert) {
        registerAlert.box.hidden = true;
    }

    // Viser en bestemt tekst i fejlboksen
    function showRegisterError(registerAlert, message) {
        registerAlert.text.textContent = message;
        registerAlert.box.hidden = false;
    }

    // 409 er e-mail i brug. 400 er ugyldige felter (serveren sender én besked pr. felt).
    // Andre fejl (fx serveren er nede) viser deres egen tekst
    function showRegisterErrors(registerAlert, error) {
        const fieldMessages = Object.values(error.fieldErrors);

        if (error.status === 409) {
            showRegisterError(registerAlert, EMAIL_TAKEN);
        } else if (error.status === 400 && fieldMessages.length > 0) {
            showRegisterError(registerAlert, fieldMessages.join(" "));
        } else {
            showRegisterError(registerAlert, error.message);
        }
    }

    form.addEventListener("submit", async (event) => {
        event.preventDefault(); // siden må ikke genindlæses
        hideRegisterErrors(registerAlert);

        const data = Object.fromEntries(new FormData(form));

        if (data.password !== data.repeatPassword) {
            showRegisterError(registerAlert, PASSWORD_MISMATCH);
            return;
        }

        const request = {
            firstName: data.firstName,
            lastName: data.lastName,
            email: data.email,
            password: data.password,
            role: data.role
        };

        if (data.role === "MEMBER") {
            request.member = {
                birthDate: data.birthDate,
                cpr: data.cpr,
                address: data.address,
                postalCode: data.postalCode,
                city: data.city
            };
        }

        setLoading(true);

        try {
            await register(request);
            router.navigate("/login");
        } catch (error) {
            showRegisterErrors(registerAlert, error);
        } finally {
            setLoading(false); // også ved fejl, ellers bliver knappen ved med at snurre
        }
    });
}