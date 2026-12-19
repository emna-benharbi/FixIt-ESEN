
const pourcentagePlugin = {
    id: "pourcentagePlugin",

    afterDatasetsDraw(chart) {
        if (chart.config.type !== "doughnut") return;

        const { ctx } = chart;
        const dataset = chart.data.datasets[0];

        const total = dataset.data.reduce(
            (a, b) => a + Number(b),
            0
        );

        if (total === 0) return;

        chart.getDatasetMeta(0).data.forEach((arc, index) => {
            const valeur = Number(dataset.data[index]);
            const pourcentage = (valeur / total) * 100;

            if (pourcentage < 5) return;

            const angle = (arc.startAngle + arc.endAngle) / 2;
            const rayon = (arc.innerRadius + arc.outerRadius) / 2;

            const x = arc.x + Math.cos(angle) * rayon;
            const y = arc.y + Math.sin(angle) * rayon;

            ctx.save();

            ctx.fillStyle =
                dataset.backgroundColor[index] === "#F1C40F"
                    ? "#292451"
                    : "#FFFFFF";

            ctx.font = "bold 14px Arial";
            ctx.textAlign = "center";
            ctx.textBaseline = "middle";

            ctx.fillText(
                pourcentage.toFixed(1) + "%",
                x,
                y
            );

            ctx.restore();
        });
    }
};


document.addEventListener("DOMContentLoaded", function () {

    // 1. Récupération des données JSON
    function lireDonnees(id) {
        const element = document.getElementById(id);

        if (!element || !element.value.trim()) {
            return [];
        }

        try {
            return JSON.parse(element.value);
        } catch (error) {
            console.error("Erreur JSON :", id, error);
            return [];
        }
    }


    // 2. Conversion des résultats en labels et valeurs
    function extraireDonnees(id) {
        const donnees = lireDonnees(id);

        return {
            labels: donnees.map(ligne => ligne[0]),
            valeurs: donnees.map(ligne => Number(ligne[1]))
        };
    }


    // 3. Palettes de couleurs indépendantes
    const palettes = {

        // Tickets par statut
        ticketsStatutChart: {
            "OUVERT": "#3498DB",
            "EN_COURS": "#9B59B6",
            "RESOLU": "#27AE60",
            "CLOTURE": "#34495E"
        },

        // Tickets par priorité
        ticketsPrioriteChart: {
            "CRITIQUE": "#E74C3C",
            "HAUTE": "#E67E22",
            "MOYENNE": "#F1C40F",
            "BASSE": "#2ECC71"
        },

        // Équipements par statut
        equipementsStatutChart: {
            "EN_SERVICE": "#16A085",
            "EN_PANNE": "#E74C3C",
            "A_REMPLACER": "#8E44AD"
        },

        // Top 5 équipements
        topEquipementsChart: [
            "#2874A6",
            "#3498DB",
            "#5DADE2",
            "#85C1E9",
            "#AED6F1"
        ],

        // Top 5 bâtiments
        topBatimentsChart: [
            "#884EA0",
            "#9B59B6",
            "#AF7AC5",
            "#C39BD3",
            "#D7BDE2"
        ],

        // Charge de travail des techniciens
        techniciensChart: [
            "#148F77",
            "#17A589",
            "#48C9B0",
            "#76D7C4",
            "#A3E4D7"
        ]
    };


    // 4. Création des graphiques
    function creerGraphique(id, type, donnees, options = {}) {

        const canvas = document.getElementById(id);

        if (!canvas) return;

        const palette = palettes[id];

        const couleurs = donnees.labels.map((label, index) => {

            if (Array.isArray(palette)) {
                return palette[index % palette.length];
            }

            return palette?.[label] || "#95A5A6";
        });


        new Chart(canvas, {

            type: type,

            plugins: [pourcentagePlugin],

            data: {
                labels: donnees.labels,

                datasets: [{
                    data: donnees.valeurs,
                    backgroundColor: couleurs,
                    borderWidth: 1,
                    borderColor: "#FFFFFF",
                    borderRadius: type === "bar" ? 5 : 0
                }]
            },

            options: {
                responsive: true,
                maintainAspectRatio: false,

                plugins: {
                    legend: {
                        display: type === "doughnut",
                        position: "bottom"
                    }
                },

                ...options
            }
        });
    }


    // 5. Tickets par statut
    creerGraphique(
        "ticketsStatutChart",
        "bar",
        extraireDonnees("data-tickets-statut"),
        {
            plugins: {
                legend: {
                    display: false
                }
            },

            scales: {
                y: {
                    beginAtZero: true,

                    ticks: {
                        precision: 0,
                        stepSize: 1
                    },

                    title: {
                        display: true,
                        text: "Nombre de tickets"
                    }
                },

                x: {
                    title: {
                        display: true,
                        text: "Statut des tickets"
                    }
                }
            }
        }
    );


    // 6. Tickets par priorité
    creerGraphique(
        "ticketsPrioriteChart",
        "doughnut",
        extraireDonnees("data-tickets-priorite")
    );


    // 7. Équipements par statut
    creerGraphique(
        "equipementsStatutChart",
        "doughnut",
        extraireDonnees("data-equipements-statut")
    );


    // 8. Top 5 équipements
    creerGraphique(
        "topEquipementsChart",
        "bar",
        extraireDonnees("data-top-equipements"),
        {
            indexAxis: "y",

            plugins: {
                legend: {
                    display: false
                }
            },

            scales: {
                x: {
                    beginAtZero: true,
                    ticks: {
                        precision: 0
                    }
                }
            }
        }
    );


    // 9. Top 5 bâtiments
    creerGraphique(
        "topBatimentsChart",
        "bar",
        extraireDonnees("data-top-batiments"),
        {
            indexAxis: "y",

            plugins: {
                legend: {
                    display: false
                }
            },

            scales: {
                x: {
                    beginAtZero: true,
                    ticks: {
                        precision: 0
                    }
                }
            }
        }
    );


    // 10. Charge de travail des techniciens
    creerGraphique(
        "techniciensChart",
        "bar",
        extraireDonnees("data-techniciens"),
        {
            indexAxis: "y",

            plugins: {
                legend: {
                    display: false
                }
            },

            scales: {
                x: {
                    beginAtZero: true,
                    ticks: {
                        precision: 0
                    }
                }
            }
        }
    );

});
