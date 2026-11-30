import {register} from "./register-api.js";
import {router} from "../common/router.js";

export function initRegisterForm(form) {
    const submitBtn = form.querySelector("button[type='submit']");
    const errorMessage = form.querySelector(".auth-register-error");

    function setLoading(isLoading) {
        submitBtn.disabled = isLoading;
        if (isLoading) {
            const spinner = document.createElement("span");
            spinner.className = "spinner";
            submitBtn.replaceChildren(spinner, "Opretter konto...");
        } else {
            submitBtn.replaceChildren("Opret konto");
        }
    }

    function showRegisterErrors(error) {
        errorMessage.textContent = "";
        if (error.status === 409) {
            errorMessage.textContent = "Der findes allerede en konto med den e-mail";
            return;
        }
        errorMessage.textContent = error.message;
    }

    form.addEventListener("submit", async (event) => {
        event.preventDefault();
        const data = Object.fromEntries(new FormData(form));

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
            showRegisterErrors(error);
        } finally {
            setLoading(false);
        }
    });
}