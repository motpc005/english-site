document.addEventListener("DOMContentLoaded", function () {

    const senseContainer = document.getElementById("senseContainer");
    const addSenseButton = document.getElementById("addSenseButton");

    function isSenseComplete(senseForm) {

        const requiredFields = senseForm.querySelectorAll("[required]");

        return Array.from(requiredFields).every(function (field) {
            return field.value.trim() !== "";
        });

    }

    function updateAddButton() {

        const senseForms = senseContainer.querySelectorAll(".sense-form");
        const lastSense = senseForms[senseForms.length - 1];

        addSenseButton.disabled = !isSenseComplete(lastSense);

    }

    addSenseButton.addEventListener("click", function () {

        const senseForms = senseContainer.querySelectorAll(".sense-form");

        const newIndex = senseForms.length;

        const newSense = senseForms[senseForms.length - 1].cloneNode(true);

        newSense.querySelectorAll("[name]").forEach(function (field) {

            field.name = field.name.replace(
                /senses\[\d+\]/,
                "senses[" + newIndex + "]"
            );

            if (field.type === "hidden") {
                field.value = "";
            } else if (field.name.endsWith(".senseOrder")) {
                field.value = newIndex + 1;
            } else if (field.tagName === "SELECT") {
                field.selectedIndex = 0;
            } else {
                field.value = "";
            }

        });

        newSense.querySelectorAll("[id]").forEach(function (field) {

            field.id = field.id.replace(/\d+$/, newIndex);

        });

        newSense.querySelectorAll("label[for]").forEach(function (label) {

            label.htmlFor = label.htmlFor.replace(/\d+$/, newIndex);

        });

        senseContainer.appendChild(newSense);

        updateAddButton();

    });

    senseContainer.addEventListener("input", updateAddButton);
    senseContainer.addEventListener("change", updateAddButton);

    updateAddButton();

});
