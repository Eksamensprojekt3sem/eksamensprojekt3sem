export function renderTeamForm() {
    const form = document.createElement("form");
    form.className = "form";

    const div = document.createElement("div");
    div.className = "form-field";

    const nameLabel = document.createElement("label");
    nameLabel.className = "label";
    nameLabel.textContent = "Navn";
    nameLabel.htmlFor = "team-name";

    const nameInput = document.createElement("input");
    nameInput.className = "input";
    nameInput.id = "team-name";
    nameInput.name = "name";
    nameInput.required = true;
    nameInput.maxLength = 100;

    const nameError = document.createElement("div");
    nameError.className = "error-msg";
    nameError.hidden = true;
    div.append(nameLabel, nameInput, nameError);
    form.append(div);


}