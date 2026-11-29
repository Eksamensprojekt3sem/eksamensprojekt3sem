import {enterAuthLayout, buildBrand}  from "./login-page.js";

export function RegisterPage(){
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
    roleLabel.textContent = "Rolle";
    roleLabel.htmlFor = "role";
    roleField.append(roleLabel);

    const roleSelect = document.createElement("select");
    roleSelect.className = "select";
    roleSelect.id = "role";
    roleSelect.name = "role";
    roleField.append(roleSelect);

    const memberOption = document.createElement("option");
    memberOption.value = "MEMBER";
    memberOption.textContent = "Medlem";
    roleSelect.append(memberOption);

    const parentOption = document.createElement("option");
    parentOption.value = "PARENT";
    parentOption.textContent = "Forælder";
    roleSelect.append(parentOption);


    const email = document.createElement("div");
    email.className = "form-field";

    const emailLabel = document.createElement("label");
    emailLabel.className = "label";
    emailLabel.textContent = "Email";
    emailLabel.htmlFor = "register-email";
    email.append(emailLabel);

    const emailInput = document.createElement("input");
    emailInput.className = "input";
    emailInput.type = "email";
    emailInput.name = "email";
    emailInput.id = "register-email";
    email.append(emailInput);
    form.append(email);

    const password = document.createElement("div");
    password.className = "form-field";

    const passwordLabel = document.createElement("label");
    passwordLabel.className = "label";
    passwordLabel.textContent = "Adgangskode";
    passwordLabel.htmlFor = "register-password";
    password.append(passwordLabel);

    const passwordInput = document.createElement("input");
    passwordInput.className = "input";
    passwordInput.type = "password";
    passwordInput.name = "password";
    passwordInput.id = "register-password";
    password.append(passwordInput);
    form.append(password);

    const repeatPassword = document.createElement("div");
    repeatPassword.className = "form-field";

    const repeatPasswordLabel = document.createElement("label");
    repeatPasswordLabel.className = "label";
    repeatPasswordLabel.textContent = "Gentag adgangskode";
    repeatPasswordLabel.htmlFor = "register-password-repeat";
    repeatPassword.append(repeatPasswordLabel);

    const repeatPasswordInput = document.createElement("input");
    repeatPasswordInput.className = "input";
    repeatPasswordInput.type = "password";
    repeatPasswordInput.name = "repeatPassword";
    repeatPasswordInput.id = "register-password-repeat";
    repeatPassword.append(repeatPasswordInput);
    form.append(repeatPassword);

    const errorMessage = document.createElement("p");
    errorMessage.className = "auth-register-error";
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

    return section;
 }

