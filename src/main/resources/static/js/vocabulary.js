
document.addEventListener("DOMContentLoaded", () => {

    // ---------- Initialize Page Elements ----------

    const categoryLinks = document.querySelectorAll(".vocabulary-topic-nav a");
    const frequencyLinks = document.querySelectorAll(".vocabulary-filters a");
    const wordListContainer = document.querySelector("#vocabulary-word-list");
    const detailContainer = document.querySelector("#vocabulary-detail-container");

    const currentUrl = new URL(window.location.href);

    let selectedSituationId = currentUrl.searchParams.get("situationId");
    let selectedFrequency = currentUrl.searchParams.get("frequency");


    // ---------- Load Vocabulary Words ----------

    async function loadVocabularyWords(page = 0) {

        const params = new URLSearchParams();

        if (selectedSituationId) {
            params.set("situationId", selectedSituationId);
        }

        if (selectedFrequency) {
            params.set("frequency", selectedFrequency);
        }

        params.set("page", page);

        try {

            const response = await fetch(`/vocabulary/words?${params.toString()}`);

            if (!response.ok) {
                throw new Error("Failed to load vocabulary words.");
            }

            const html = await response.text();
            wordListContainer.innerHTML = html;

        } catch (error) {
            console.error("Error loading vocabulary words:", error);
        }
    }


    // ---------- Handle Category Selection ----------

    categoryLinks.forEach(link => {

        link.addEventListener("click", event => {

            if (!link.href.includes("situationId=")) {
                return;
            }

            event.preventDefault();

            const url = new URL(link.href);
            selectedSituationId = url.searchParams.get("situationId");

            loadVocabularyWords();

        });

    });


    // ---------- Handle TOEIC Frequency Selection ----------

    frequencyLinks.forEach(link => {

        link.addEventListener("click", event => {

            event.preventDefault();

            const url = new URL(link.href);

            selectedSituationId = url.searchParams.get("situationId");
            selectedFrequency = url.searchParams.get("frequency");

            frequencyLinks.forEach(frequencyLink => {
                frequencyLink.classList.toggle("active", frequencyLink === link);
            });

            loadVocabularyWords();

        });

    });


    // ---------- Handle Pagination ----------

    wordListContainer.addEventListener("click", event => {

        const button = event.target.closest(".vocabulary-page-button");

        if (!button || button.disabled) {
            return;
        }

        const page = Number(button.dataset.page);

        loadVocabularyWords(page);

    });


    // ---------- Load Vocabulary Details ----------

    wordListContainer.addEventListener("click", async event => {

        const link = event.target.closest(".vocabulary-word-item");

        if (!link) {
            return;
        }

        event.preventDefault();

        const url = link.getAttribute("href");

        try {

            const response = await fetch(url);

            if (!response.ok) {
                throw new Error("Failed to load vocabulary details.");
            }

            const html = await response.text();
            detailContainer.innerHTML = html;

        } catch (error) {
            console.error("Error loading vocabulary details:", error);
        }

    });

});
