document.addEventListener("DOMContentLoaded", function () {

    const buttons =
        document.querySelectorAll(".filter-btn");

    const cards =
        document.querySelectorAll(".article-card");

    let selectedFilters = [];

    console.log("Buttons :", buttons);
    console.log("Cards :", cards);

    buttons.forEach(button => {

        button.addEventListener("click", function () {

            const filter =
                this.getAttribute("data-filter")
                    .trim()
                    .toLowerCase();

            console.log("Clicked Filter :", filter);

            /* =========================
               ALL BUTTON
            ========================= */

            if (filter === "all") {

                selectedFilters = [];

                buttons.forEach(btn => {
                    btn.classList.remove("active");
                });

                this.classList.add("active");

                cards.forEach(card => {
                    card.style.display = "flex";
                });

                return;
            }

            /* =========================
               REMOVE ALL ACTIVE
            ========================= */

            const allButton =
                document.querySelector(
                    '[data-filter="all"]'
                );

            if (allButton) {

                allButton.classList.remove("active");
            }

            /* =========================
               TOGGLE FILTER
            ========================= */

            if (selectedFilters.includes(filter)) {

                selectedFilters =
                    selectedFilters.filter(
                        item => item !== filter
                    );

                this.classList.remove("active");

            } else {

                selectedFilters.push(filter);

                this.classList.add("active");
            }

            console.log(
                "Selected Filters : ",
                selectedFilters
            );

            /* =========================
               IF NO FILTERS
            ========================= */

            if (selectedFilters.length === 0) {

                if (allButton) {

                    allButton.classList.add("active");
                }

                cards.forEach(card => {

                    card.style.display = "flex";
                });

                return;
            }

            /* =========================
               FILTER CARDS
            ========================= */

            cards.forEach(card => {

                const tag =
                    card.getAttribute("data-tag");

                console.log("Raw Tag :", tag);

                if (!tag) {

                    card.style.display = "none";

                    return;
                }

                const normalizedTag =
                    tag.trim().toLowerCase();

                console.log(
                    "Normalized Tag :",
                    normalizedTag
                );

                if (
                    selectedFilters.includes(
                        normalizedTag
                    )
                ) {

                    console.log("Showing Card");

                    card.style.display = "flex";

                } else {

                    console.log("Hiding Card");

                    card.style.display = "none";
                }
            });
        });
    });
});