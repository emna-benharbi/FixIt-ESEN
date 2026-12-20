(function () {
    var barre = document.createElement('div');
    barre.className = 'chargement';
    barre.setAttribute('aria-hidden', 'true');
    document.body.appendChild(barre);

    function demarrer() {
        barre.classList.add('actif');
    }

    function reinitialiser() {
        barre.classList.remove('actif');
        var boutons = document.querySelectorAll('button[data-texte]');
        for (var i = 0; i < boutons.length; i++) {
            boutons[i].disabled = false;
            boutons[i].textContent = boutons[i].getAttribute('data-texte');
            boutons[i].removeAttribute('data-texte');
        }
    }

    document.addEventListener('click', function (e) {
        var a = e.target.closest ? e.target.closest('a[href]') : null;
        if (!a || e.defaultPrevented || e.button !== 0 || e.ctrlKey || e.metaKey || e.shiftKey) return;
        var href = a.getAttribute('href');
        if (!href || href.charAt(0) === '#' || a.target === '_blank' || a.hasAttribute('download')) return;
        if (a.origin && a.origin !== window.location.origin) return;
        demarrer();
    });

    document.addEventListener('submit', function (e) {
        if (e.defaultPrevented) return;
        demarrer();
        var bouton = e.target.querySelector('button[type="submit"]');
        if (bouton) {
            bouton.setAttribute('data-texte', bouton.textContent);
            bouton.textContent = 'Veuillez patienter…';
            bouton.disabled = true;
        }
    });

    // retour arrière du navigateur : on remet la page dans son état normal
    window.addEventListener('pageshow', reinitialiser);
})();