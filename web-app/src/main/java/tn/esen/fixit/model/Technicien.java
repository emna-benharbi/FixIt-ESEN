package tn.esen.fixit.model;

import jakarta.persistence.*;

@Entity
@DiscriminatorValue("TECHNICIEN")
public class Technicien extends Utilisateur {
    @Enumerated(EnumType.STRING)
    @Column(name = "specialite", length = 20)
    private TypeEquipement specialite;

    public Technicien() {}

    @Override
    public Role getRole() {
        return Role.TECHNICIEN;
    }
    public TypeEquipement getSpecialite() {
        return specialite;
    }

    public void setSpecialite(TypeEquipement specialite) {
        this.specialite = specialite;
    }
}