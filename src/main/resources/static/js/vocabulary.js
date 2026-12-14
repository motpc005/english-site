document.addEventListener("DOMContentLoaded", () => {

    // ---------- Initialize Page Elements ----------

    const wordLinks = document.querySelectorAll(".vocabulary-word-item");
    const detailContainer = document.querySelector("#vocabulary-detail-container");


    // ---------- Load Vocabulary Details ----------

    wordLinks.forEach(link => {

        link.addEventListener("click", async (event) => {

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

});