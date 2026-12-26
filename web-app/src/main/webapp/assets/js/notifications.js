
document.addEventListener("DOMContentLoaded", function () {

    const boutons = document.querySelectorAll(".notification-toggle");

    boutons.forEach(function (toggle) {

        const container = toggle.closest(".notification-container, .dashboard-notification");
        const dropdown = container.querySelector(".notification-dropdown");

        if (!dropdown) {
            console.log("Menu notification introuvable");
            return;
        }

        toggle.addEventListener("click", function (event) {
            event.preventDefault();
            event.stopPropagation();

            document.querySelectorAll(".notification-dropdown.show")
                .forEach(function (menu) {
                    menu.classList.remove("show");
                });

            dropdown.classList.add("show");
        });
    });

    document.addEventListener("click", function (event) {
        if (!event.target.closest(".notification-container, .dashboard-notification")) {
            document.querySelectorAll(".notification-dropdown.show")
                .forEach(function (menu) {
                    menu.classList.remove("show");
                });
        }
    });

});

document.addEventListener("DOMContentLoaded", function () {

    function actualiserTempsNotifications() {

        const notifications = document.querySelectorAll(".notification-time");

        notifications.forEach(function (element) {

            const date = new Date(element.dataset.date);
            const maintenant = new Date();

            const minutes = Math.floor(
                (maintenant - date) / 60000
            );

            if (isNaN(date.getTime()) || minutes <= 0) {
                element.textContent = "Maintenant";
            } else if (minutes < 60) {
                element.textContent = "Il y a " + minutes + " min";
            } else if (minutes < 1440) {
                const heures = Math.floor(minutes / 60);
                element.textContent = "Il y a " + heures +
                    (heures === 1 ? " h" : " h");
            } else {
                const jours = Math.floor(minutes / 1440);
                element.textContent = "Il y a " + jours +
                    (jours === 1 ? " jour" : " jours");
            }

        });
    }

    actualiserTempsNotifications();

    setInterval(actualiserTempsNotifications, 60000);

});