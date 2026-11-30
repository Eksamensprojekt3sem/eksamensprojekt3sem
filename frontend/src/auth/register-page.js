import {enterAuthLayout, buildBrand} from "./login-page.js";
import {initRegisterForm} from "./register-form.js";

export function RegisterPage() {
    enterAuthLayout();

    const section = document.createElement("section");
    section.className = "auth-shell";

    const card = document.createElement("div");
    card.className = "card auth-card";
    section.append(buildBrand(), card);

    const note = document.createElement("p");
    note.className = "auth-note";
    note.textContent = "Har du allerede en konto? ";

    const body = document.createElement("div");
    body.className = "card__body stack";
    card.append(body);

    const headline = document.createElement("h1");
    headline.textContent = "Opret konto";
    body.append(headline);

    const form = document.createElement("form");
    form.id = "auth-register-form";
    form.className = "stack";
    body.append(form);

    const roleField = document.createElement("div");
    roleField.className = "form-field";
    form.append(roleField);

    const roleLabel = document.createElement("label");
    roleLabel.className = "label";
    roleLabel.htmlFor = "role";
    roleLabel.append("Rolle", buildStar());
    roleField.append(roleLabel);

    const roleSelect = document.createElement("select");
    roleSelect.className = "select";
    roleSelect.id = "role";
    roleSelect.name = "role";
    roleSelect.required = true;
    roleField.append(roleSelect);

    const memberOption = document.createElement("option");
    memberOption.value = "MEMBER";
    memberOption.textContent = "Medlem";
    roleSelect.append(memberOption);

    const parentOption = document.createElement("option");
    parentOption.value = "PARENT";
    parentOption.textContent = "Forælder";
    roleSelect.append(parentOption);

    const nameRow = document.createElement("div");
    nameRow.className = "form-grid form-grid--2";
    form.append(nameRow);

    const firstName = document.createElement("div");
    firstName.className = "form-field";

    const firstNameLabel = document.createElement("label");
    firstNameLabel.className = "label";
    firstNameLabel.htmlFor = "register-first-name";
    firstNameLabel.append("Fornavn", buildStar());
    firstName.append(firstNameLabel);

    const firstNameInput = document.createElement("input");
    firstNameInput.className = "input";
    firstNameInput.name = "firstName";
    firstNameInput.id = "register-first-name";
    firstNameInput.required = true;
    firstNameInput.autocomplete = "given-name";
    firstNameInput.maxLength = 100;
    firstName.append(firstNameInput);
    nameRow.append(firstName);

    const lastName = document.createElement("div");
    lastName.className = "form-field";

    const lastNameLabel = document.createElement("label");
    lastNameLabel.className = "label";
    lastNameLabel.htmlFor = "register-last-name";
    lastNameLabel.append("Efternavn", buildStar());
    lastName.append(lastNameLabel);

    const lastNameInput = document.createElement("input");
    lastNameInput.className = "input";
    lastNameInput.name = "lastName";
    lastNameInput.id = "register-last-name";
    lastNameInput.required = true;
    lastNameInput.autocomplete = "family-name";
    lastNameInput.maxLength = 100;
    lastName.append(lastNameInput);
    nameRow.append(lastName);

    // Felter der kun gælder et medlem. Skjules for en forælder (børnene tilføjes bagefter)
    const memberSection = document.createElement("div");
    memberSection.className = "stack";
    memberSection.id = "register-member-section";
    form.append(memberSection);

    const birthRow = document.createElement("div");
    birthRow.className = "form-grid form-grid--2";
    memberSection.append(birthRow);

    const birthDate = document.createElement("div");
    birthDate.className = "form-field";

    const birthDateLabel = document.createElement("label");
    birthDateLabel.className = "label";
    birthDateLabel.htmlFor = "register-birth-date";
    birthDateLabel.append("Fødselsdato", buildStar());
    birthDate.append(birthDateLabel);

    const birthDateInput = document.createElement("input");
    birthDateInput.className = "input";
    birthDateInput.type = "date";
    birthDateInput.name = "birthDate";
    birthDateInput.id = "register-birth-date";
    birthDateInput.max = new Date().toLocaleDateString("sv-SE"); // lokal dato, ikke UTC
    birthDateInput.autocomplete = "bday";
    birthDate.append(birthDateInput);
    birthRow.append(birthDate);

    const cpr = document.createElement("div");
    cpr.className = "form-field";

    const cprLabel = document.createElement("label");
    cprLabel.className = "label";
    cprLabel.htmlFor = "register-cpr";
    cprLabel.append("CPR-nummer");
    cpr.append(cprLabel);

    const cprInput = document.createElement("input");
    cprInput.className = "input";
    cprInput.name = "cpr";
    cprInput.id = "register-cpr";
    cprInput.maxLength = 11; // plads til DDMMÅÅ-XXXX
    cprInput.inputMode = "numeric";
    cprInput.pattern = "[0-9]{6}-?[0-9]{4}";
    cprInput.placeholder = "DDMMÅÅ-XXXX";
    cprInput.autocomplete = "off";
    cprInput.spellcheck = false;
    cpr.append(cprInput);

    birthRow.append(cpr);

    const address = document.createElement("div");
    address.className = "form-field";

    const addressLabel = document.createElement("label");
    addressLabel.className = "label";
    addressLabel.htmlFor = "register-address";
    addressLabel.append("Adresse", buildStar());
    address.append(addressLabel);

    const addressInput = document.createElement("input");
    addressInput.className = "input";
    addressInput.name = "address";
    addressInput.id = "register-address";
    addressInput.autocomplete = "street-address";
    addressInput.maxLength = 255;
    address.append(addressInput);
    memberSection.append(address);

    const cityRow = document.createElement("div");
    cityRow.className = "form-grid form-grid--2";
    memberSection.append(cityRow);

    const postalCode = document.createElement("div");
    postalCode.className = "form-field";

    const postalCodeLabel = document.createElement("label");
    postalCodeLabel.className = "label";
    postalCodeLabel.htmlFor = "register-postal-code";
    postalCodeLabel.append("Postnummer", buildStar());
    postalCode.append(postalCodeLabel);

    const postalCodeInput = document.createElement("input");
    postalCodeInput.className = "input";
    postalCodeInput.name = "postalCode";
    postalCodeInput.id = "register-postal-code";
    postalCodeInput.maxLength = 4;
    postalCodeInput.inputMode = "numeric";
    postalCodeInput.pattern = "[0-9]{4}";
    postalCodeInput.autocomplete = "postal-code";
    postalCode.append(postalCodeInput);
    cityRow.append(postalCode);

    const city = document.createElement("div");
    city.className = "form-field";

    const cityLabel = document.createElement("label");
    cityLabel.className = "label";
    cityLabel.htmlFor = "register-city";
    cityLabel.append("By", buildStar());
    city.append(cityLabel);

    const cityInput = document.createElement("input");
    cityInput.className = "input";
    cityInput.name = "city";
    cityInput.id = "register-city";
    cityInput.autocomplete = "address-level2";
    cityInput.maxLength = 255;
    city.append(cityInput);
    cityRow.append(city);

    const email = document.createElement("div");
    email.className = "form-field";

    const emailLabel = document.createElement("label");
    emailLabel.className = "label";
    emailLabel.htmlFor = "register-email";
    emailLabel.append("E-mail", buildStar());
    email.append(emailLabel);

    const emailInput = document.createElement("input");
    emailInput.className = "input";
    emailInput.type = "email";
    emailInput.name = "email";
    emailInput.id = "register-email";
    emailInput.required = true;
    emailInput.autocomplete = "email";
    emailInput.maxLength = 255;
    email.append(emailInput);
    form.append(email);

    const password = document.createElement("div");
    password.className = "form-field";

    const passwordLabel = document.createElement("label");
    passwordLabel.className = "label";
    passwordLabel.htmlFor = "register-password";
    passwordLabel.append("Adgangskode", buildStar());
    password.append(passwordLabel);

    const passwordInput = document.createElement("input");
    passwordInput.className = "input";
    passwordInput.type = "password";
    passwordInput.name = "password";
    passwordInput.id = "register-password";
    passwordInput.required = true;
    passwordInput.autocomplete = "new-password";
    passwordInput.minLength = 8;
    passwordInput.maxLength = 72;
    password.append(passwordInput);
    form.append(password);

    const repeatPassword = document.createElement("div");
    repeatPassword.className = "form-field";

    const repeatPasswordLabel = document.createElement("label");
    repeatPasswordLabel.className = "label";
    repeatPasswordLabel.htmlFor = "register-password-repeat";
    repeatPasswordLabel.append("Gentag adgangskode", buildStar());
    repeatPassword.append(repeatPasswordLabel);

    const repeatPasswordInput = document.createElement("input");
    repeatPasswordInput.className = "input";
    repeatPasswordInput.type = "password";
    repeatPasswordInput.name = "repeatPassword";
    repeatPasswordInput.id = "register-password-repeat";
    repeatPasswordInput.required = true;
    repeatPasswordInput.autocomplete = "new-password";
    repeatPasswordInput.maxLength = 72;
    repeatPassword.append(repeatPasswordInput);
    form.append(repeatPassword);

    const errorMessage = document.createElement("p");
    errorMessage.className = "auth-register-error";
    errorMessage.setAttribute("role", "alert");
    form.append(errorMessage);

    const button = document.createElement("button");
    button.className = "btn btn--primary btn--block";
    button.type = "submit";
    button.textContent = "Opret konto";
    form.append(button);

    const loginLink = document.createElement("a");
    loginLink.href = "/login";
    loginLink.textContent = "Log ind";
    loginLink.setAttribute("data-navigo", "");
    note.append(loginLink);
    section.append(note);

    // Medlemsfelterne vises kun for rollen Medlem. Skjulte felter slås fra, så de hverken valideres eller sendes.
    // CPR er altid valgfrit.
    function updateMemberSection() {
        const isMember = roleSelect.value === "MEMBER";
        memberSection.hidden = !isMember;

        for (const input of memberSection.querySelectorAll("input")) {
            input.disabled = !isMember;
            input.required = isMember && input !== cprInput;
        }
    }

    roleSelect.addEventListener("change", updateMemberSection);
    updateMemberSection();

    initRegisterForm(form);

    return section;
}


function buildStar() {
    const star = document.createElement("span");
    star.className = "req";
    star.setAttribute("aria-hidden", "true");
    star.textContent = " *";
    return star;
}
