(function ($, $document) {
    "use strict";

    console.log("dialog lazy loader attached");

    $document.on("dialog-ready", function () {
        console.log("dialog ready");

        // Attach click handler to all Coral tab headers
        $document.on("click", "coral-tab", function () {
            console.log("tab clicked");

            var panelId = this.getAttribute("aria-controls");
            console.log("Clicked tab controls panel: " + panelId);

            if (!panelId) {
                console.warn("No aria-controls found on tab:", this);
                return;
            }

            var $tabContent = $("#" + panelId);

            if ($tabContent.length && !$tabContent.data("loaded")) {
                console.log("Loading lazy fields for " + panelId);

                $tabContent.find(".lazy-field").each(function () {
                    $(this).removeClass("lazy-field");
                });

                $tabContent.data("loaded", true);
            }
        });
    });

})($, $(document));
