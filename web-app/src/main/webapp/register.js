(function () {
    var role = document.getElementById('role');
    var bloc = document.getElementById('bloc-specialite');
    var specialite = document.getElementById('specialite');
    if (!role || !bloc || !specialite) return;

    function mettreAJour() {
        var technicien = role.value === 'TECHNICIEN';
        bloc.classList.toggle('show', technicien);
        specialite.required = technicien;
        if (!technicien) specialite.value = '';
    }

    role.addEventListener('change', mettreAJour);
    mettreAJour();
})();