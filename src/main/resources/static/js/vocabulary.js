
document.addEventListener("DOMContentLoaded", () => {

    // ---------- Initialize Page Elements ----------

    const categoryLinks = document.querySelectorAll(".vocabulary-topic-nav a");
    const wordListContainer = document.querySelector("#vocabulary-word-list");
    const detailContainer = document.querySelector("#vocabulary-detail-container");


    // ---------- Load Vocabulary Words ----------

    categoryLinks.forEach(link => {

        link.addEventListener("click", async (event) => {

            // Ignore links that are not category links.
            if (!link.href.includes("situationId=")) {
                return;
            }

            event.preventDefault();

            const url = new URL(link.href);
            const situationId = url.searchParams.get("situationId");

            try {

                const response = await fetch(
                    `/vocabulary/words?situationId=${situationId}`
                );

                if (!response.ok) {
                    throw new Error("Failed to load vocabulary words.");
                }

                const html = await response.text();

                wordListContainer.innerHTML = html;

            } catch (error) {

                console.error("Error loading vocabulary words:", error);

            }

        });

    });


    // ---------- Load Vocabulary Details ----------

    wordListContainer.addEventListener("click", async (event) => {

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
