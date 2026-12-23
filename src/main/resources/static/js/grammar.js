document.addEventListener("DOMContentLoaded", function() {

    const grammarSearch = document.getElementById("grammarSearch");
    const grammarLessonContainer = document.getElementById("grammar-lesson-container");

    // ---------- Category Navigation ----------

    const categoryToggles = document.querySelectorAll(".grammar-category-toggle");

    categoryToggles.forEach(function(toggle) {

        toggle.addEventListener("click", function() {

            const categoryContent = toggle.nextElementSibling;
            const isOpen = categoryContent.classList.toggle("is-open");

            toggle.setAttribute("aria-expanded", isOpen);

        });

    });

    // ---------- Subcategory Navigation ----------

    const subcategoryToggles = document.querySelectorAll(".grammar-subcategory-toggle");

    subcategoryToggles.forEach(function(toggle) {

        toggle.addEventListener("click", function() {

            const subcategoryContent = toggle.nextElementSibling;

            const isOpen = subcategoryContent.classList.toggle("is-open");

            toggle.setAttribute("aria-expanded", isOpen);

        });

    });

    // ---------- Lesson Search ----------

    if (grammarSearch) {

        grammarSearch.addEventListener("input", function() {

            const searchText = grammarSearch.value.trim().toLowerCase();

            const categories = document.querySelectorAll(".grammar-category");

            categories.forEach(function(category) {

                const subcategories = category.querySelectorAll(".grammar-subcategory");
                let categoryHasMatch = false;

                subcategories.forEach(function(subcategory) {

                    const lessons = subcategory.querySelectorAll(".grammar-lesson-item");
                    const subcategoryToggle = subcategory.querySelector(".grammar-subcategory-toggle");
                    let subcategoryHasMatch = false;

                    lessons.forEach(function(lesson) {

                        const searchableText = (
                            lesson.textContent + " " +
                            subcategoryToggle.textContent
                        ).toLowerCase();

                        const matches = searchableText.includes(searchText);

                        lesson.style.display = matches ? "" : "none";

                        if (matches) {
                            subcategoryHasMatch = true;
                            categoryHasMatch = true;
                        }

                    });

                    subcategory.style.display = subcategoryHasMatch ? "" : "none";

                    if (searchText !== "" && subcategoryHasMatch) {
                        subcategory.querySelector(".grammar-subcategory-content").classList.add("is-open");
                        subcategoryToggle.setAttribute("aria-expanded", "true");

                    }

                });

                category.style.display = categoryHasMatch ? "" : "none";

                if (searchText !== "" && categoryHasMatch) {

                    const categoryContent = category.querySelector(".grammar-category-content");
                    const categoryToggle = category.querySelector(".grammar-category-toggle");

                    categoryContent.classList.add("is-open");
                    categoryToggle.setAttribute("aria-expanded", "true");

                }

            });

            if (searchText === "") {

                document.querySelectorAll(".grammar-category").forEach(function(category) {
                    category.style.display = "";
                });

                document.querySelectorAll(".grammar-subcategory").forEach(function(subcategory) {
                    subcategory.style.display = "";
                });

                document.querySelectorAll(".grammar-lesson-item").forEach(function(lesson) {
                    lesson.style.display = "";
                });

            }

        });

    }

    // ---------- Load Lesson Details ----------

    function loadGrammarLesson(link) {

        const url = link.getAttribute("href");

        if (!url || !grammarLessonContainer) {

            return;

        }

        grammarLessonContainer.innerHTML = "<p>レッスンを読み込んでいます...</p>";

        fetch(url)

            .then(function(response) {

                if (!response.ok) {

                    throw new Error("レッスンを読み込めませんでした。");

                }

                return response.text();

            })

            .then(function(html) {

                grammarLessonContainer.innerHTML = html;

                // ---------- Highlight Selected Lesson ----------

                document.querySelectorAll(".grammar-lesson-item").forEach(function(item) {
                    item.classList.remove("active");
                });

                const lessonId = link.getAttribute("data-lesson-id");

                if (lessonId) {

                    const selectedLesson = document.querySelector(
                        '.grammar-lesson-item[data-lesson-id="' + lessonId + '"]'
                    );

                    if (selectedLesson) {

                        selectedLesson.classList.add("active");

                        const subcategoryContent = selectedLesson.closest(".grammar-subcategory-content");
                        subcategoryContent.classList.add("is-open");

                        const subcategoryToggle = subcategoryContent.previousElementSibling;
                        subcategoryToggle.setAttribute("aria-expanded", "true");

                        const categoryContent = selectedLesson.closest(".grammar-category-content");
                        categoryContent.classList.add("is-open");

                        const categoryToggle = categoryContent.previousElementSibling;
                        categoryToggle.setAttribute("aria-expanded", "true");

                    }

                }

            })

            .catch(function(error) {

                grammarLessonContainer.innerHTML =
                    '<p class="grammar-empty-message">' + error.message + '</p>';

            });

    }

    // ---------- Lesson Link Clicks ----------

    document.addEventListener("click", function(event) {

        const lessonLink = event.target.closest(
            ".grammar-lesson-item, .grammar-related-lesson-link"
        );

        if (!lessonLink) {

            return;

        }

        event.preventDefault();

        loadGrammarLesson(lessonLink);

    });

});