
document.addEventListener("DOMContentLoaded", () => {

    // ---------- Initialize Page Elements ----------

    const categoryLinks = document.querySelectorAll("#vocabulary-category-nav a");

    const frequencyLinks = document.querySelectorAll(".vocabulary-filters a");

    const wordListContainer = document.querySelector("#vocabulary-word-list");

    const searchInput = document.querySelector("#vocabulary-search");

    const detailContainer = document.querySelector("#vocabulary-detail-container");

    const currentUrl = new URL(window.location.href);

    let selectedSituationId = currentUrl.searchParams.get("situationId");

    let selectedFrequency = currentUrl.searchParams.get("frequency");


    // ---------- Load Vocabulary Words ----------

    async function loadVocabularyWords(page = 0) {

        const params = new URLSearchParams();

        const keyword = searchInput.value.trim();

        if (keyword) {

            params.set("keyword", keyword);

        }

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


    // ---------- Handle Vocabulary Search ----------

    searchInput.addEventListener("input", () => {

        loadVocabularyWords();

    });


    // ---------- Handle Category Selection ----------

    categoryLinks.forEach(link => {

        link.addEventListener("click", event => {

            event.preventDefault();

            const url = new URL(link.href);

            const clickedSituationId = url.searchParams.get("situationId");

            if (selectedSituationId === clickedSituationId) {

                selectedSituationId = null;

            } else {

                selectedSituationId = clickedSituationId;

            }

            categoryLinks.forEach(categoryLink => {

                const categoryUrl = new URL(categoryLink.href);

                categoryLink.classList.toggle(

                    "active",

                    categoryUrl.searchParams.get("situationId") === selectedSituationId

                );

            });

            loadVocabularyWords();

        });

    });



    // ---------- Handle TOEIC Frequency Selection ----------

    frequencyLinks.forEach(link => {

        link.addEventListener("click", event => {

            event.preventDefault();

            const url = new URL(link.href);

            const clickedFrequency = url.searchParams.get("frequency");

            if (selectedFrequency === clickedFrequency) {

                selectedFrequency = null;

            } else {

                selectedFrequency = clickedFrequency;

            }

            frequencyLinks.forEach(frequencyLink => {

                const frequencyUrl = new URL(frequencyLink.href);

                frequencyLink.classList.toggle(

                    "active",

                    frequencyUrl.searchParams.get("frequency") === selectedFrequency

                );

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
