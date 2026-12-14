document.addEventListener("DOMContentLoaded", function() {

    // ---------- Initialize Form Elements ----------

    const senseContainer = document.getElementById("senseContainer");
    const addSenseButton = document.getElementById("addSenseButton");

    const situationRowTemplate =
        document.getElementById("situationRowTemplate");

    const synonymRowTemplate =
        document.getElementById("synonymRowTemplate");

    const collocationRowTemplate =
        document.getElementById("collocationRowTemplate");


    // ---------- Sense Validation ----------

    function isSenseComplete(senseForm) {

        const requiredFields = senseForm.querySelectorAll("[required]");

        return Array.from(requiredFields).every(function(field) {
            return field.value.trim() !== "";
        });
    }


    function updateAddSenseButton() {

        const senseForms = senseContainer.querySelectorAll(".sense-form");
        const lastSense = senseForms[senseForms.length - 1];

        addSenseButton.disabled =
            !lastSense || !isSenseComplete(lastSense);
    }


    // ---------- Sense Field Names ----------

    function updateSenseNames(senseForm, senseIndex) {

        senseForm.querySelectorAll("[name]").forEach(function(field) {

            field.name = field.name.replace(
                /senses\[\d+\]/,
                "senses[" + senseIndex + "]"
            );
        });

        senseForm.querySelectorAll("[id]").forEach(function(field) {

            field.id = field.id.replace(/\d+$/, senseIndex);
        });

        senseForm.querySelectorAll("label[for]").forEach(function(label) {

            label.htmlFor = label.htmlFor.replace(/\d+$/, senseIndex);
        });

        senseForm.dataset.senseIndex = senseIndex;
    }


    // ---------- Situation Field Names ----------

    function updateSituationNames(senseForm, senseIndex) {

        const rows = senseForm.querySelectorAll(".situation-row");

        rows.forEach(function(row, rowIndex) {

            row.querySelectorAll("[data-field]").forEach(function(field) {

                const fieldName = field.dataset.field;

                field.name =
                    "senses[" + senseIndex + "].situations[" +
                    rowIndex + "]." + fieldName;
            });
        });
    }


    // ---------- Synonym Field Names ----------

    function updateSynonymNames(senseForm, senseIndex) {

        const rows = senseForm.querySelectorAll(".synonym-row");

        rows.forEach(function(row, rowIndex) {

            row.querySelectorAll("[data-field]").forEach(function(field) {

                const fieldName = field.dataset.field;

                field.name =
                    "senses[" + senseIndex + "].synonyms[" +
                    rowIndex + "]." + fieldName;
            });
        });
    }


    // ---------- Collocation Field Names ----------

    function updateCollocationNames(senseForm, senseIndex) {

        const rows = senseForm.querySelectorAll(".collocation-row");

        rows.forEach(function(row, rowIndex) {

            row.querySelectorAll("[data-field]").forEach(function(field) {

                const fieldName = field.dataset.field;

                field.name =
                    "senses[" + senseIndex + "].collocations[" +
                    rowIndex + "]." + fieldName;
            });
        });
    }


    // ---------- Update All Field Names ----------

    function updateAllFieldNames() {

        const senseForms = senseContainer.querySelectorAll(".sense-form");

        senseForms.forEach(function(senseForm, senseIndex) {

            updateSenseNames(senseForm, senseIndex);
            updateSituationNames(senseForm, senseIndex);
            updateSynonymNames(senseForm, senseIndex);
            updateCollocationNames(senseForm, senseIndex);

        });
    }


    // ---------- Add Situation ----------

    senseContainer.addEventListener("click", function(event) {

        if (!event.target.classList.contains("add-situation-button")) {
            return;
        }

        const senseForm = event.target.closest(".sense-form");

        const situationContainer =
            senseForm.querySelector(".situation-container");

        const newRow =
            situationRowTemplate.content.firstElementChild.cloneNode(true);

        situationContainer.appendChild(newRow);

        const senseIndex =
            Array.from(senseContainer.querySelectorAll(".sense-form"))
                .indexOf(senseForm);

        updateSituationNames(senseForm, senseIndex);
    });


    // ---------- Remove Situation ----------

    senseContainer.addEventListener("click", function(event) {

        if (!event.target.classList.contains("remove-situation-button")) {
            return;
        }

        const senseForm = event.target.closest(".sense-form");
        const row = event.target.closest(".situation-row");

        row.remove();

        const senseIndex =
            Array.from(senseContainer.querySelectorAll(".sense-form"))
                .indexOf(senseForm);

        updateSituationNames(senseForm, senseIndex);
    });


    // ---------- Add Synonym ----------

    senseContainer.addEventListener("click", function(event) {

        if (!event.target.classList.contains("add-synonym-button")) {
            return;
        }

        const senseForm = event.target.closest(".sense-form");

        const synonymContainer =
            senseForm.querySelector(".synonym-container");

        const newRow =
            synonymRowTemplate.content.firstElementChild.cloneNode(true);

        synonymContainer.appendChild(newRow);

        const senseIndex =
            Array.from(senseContainer.querySelectorAll(".sense-form"))
                .indexOf(senseForm);

        updateSynonymNames(senseForm, senseIndex);
    });


    // ---------- Remove Synonym ----------

    senseContainer.addEventListener("click", function(event) {

        if (!event.target.classList.contains("remove-synonym-button")) {
            return;
        }

        const senseForm = event.target.closest(".sense-form");
        const row = event.target.closest(".synonym-row");

        row.remove();

        const senseIndex =
            Array.from(senseContainer.querySelectorAll(".sense-form"))
                .indexOf(senseForm);

        updateSynonymNames(senseForm, senseIndex);
    });


    // ---------- Add Collocation ----------

    senseContainer.addEventListener("click", function(event) {

        if (!event.target.classList.contains("add-collocation-button")) {
            return;
        }

        const senseForm = event.target.closest(".sense-form");

        const collocationContainer =
            senseForm.querySelector(".collocation-container");

        const newRow =
            collocationRowTemplate.content.firstElementChild.cloneNode(true);

        collocationContainer.appendChild(newRow);

        const senseIndex =
            Array.from(senseContainer.querySelectorAll(".sense-form"))
                .indexOf(senseForm);

        updateCollocationNames(senseForm, senseIndex);
    });


    // ---------- Remove Collocation ----------

    senseContainer.addEventListener("click", function(event) {

        if (!event.target.classList.contains("remove-collocation-button")) {
            return;
        }

        const senseForm = event.target.closest(".sense-form");
        const row = event.target.closest(".collocation-row");

        row.remove();

        const senseIndex =
            Array.from(senseContainer.querySelectorAll(".sense-form"))
                .indexOf(senseForm);

        updateCollocationNames(senseForm, senseIndex);
    });


    // ---------- Add Sense ----------

    addSenseButton.addEventListener("click", function() {

        const senseForms = senseContainer.querySelectorAll(".sense-form");

        const newIndex = senseForms.length;

        const newSense =
            senseForms[senseForms.length - 1].cloneNode(true);


        // Clear the copied sense fields.

        newSense.querySelectorAll("[name]").forEach(function(field) {

            if (field.type === "hidden") {

                field.value = "";

            } else if (field.name.endsWith(".senseOrder")) {

                field.value = newIndex + 1;

            } else if (field.tagName === "SELECT") {

                field.selectedIndex = 0;

            } else if (field.type === "checkbox") {

                field.checked = false;

            } else {

                field.value = "";
            }
        });


        // Keep one blank situation row.

        const situationRows =
            newSense.querySelectorAll(".situation-row");

        situationRows.forEach(function(row, index) {

            if (index > 0) {
                row.remove();
                return;
            }

            row.querySelectorAll("input").forEach(function(field) {
                field.value = "";
            });

            row.querySelectorAll("select").forEach(function(field) {
                field.selectedIndex = 0;
            });
        });


        // Keep one blank synonym row.

        const synonymRows =
            newSense.querySelectorAll(".synonym-row");

        synonymRows.forEach(function(row, index) {

            if (index > 0) {
                row.remove();
                return;
            }

            row.querySelectorAll("input").forEach(function(field) {
                field.value = "";
            });
        });


        // Keep one blank collocation row.

        const collocationRows =
            newSense.querySelectorAll(".collocation-row");

        collocationRows.forEach(function(row, index) {

            if (index > 0) {
                row.remove();
                return;
            }

            row.querySelectorAll("input").forEach(function(field) {
                field.value = "";
            });
        });


        // Update the new sense's field names and IDs.

        updateSenseNames(newSense, newIndex);
        updateSituationNames(newSense, newIndex);
        updateSynonymNames(newSense, newIndex);
        updateCollocationNames(newSense, newIndex);


        senseContainer.appendChild(newSense);

        updateAddSenseButton();
    });


    // ---------- Validation Events ----------

    senseContainer.addEventListener("input", updateAddSenseButton);
    senseContainer.addEventListener("change", updateAddSenseButton);


    // ---------- Initial Setup ----------

    updateAllFieldNames();
    updateAddSenseButton();

});
