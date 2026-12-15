package tn.esen.fixit.model;

import jakarta.persistence.*;

@Entity
@DiscriminatorValue("DEMANDEUR")
public class Demandeur extends Utilisateur {

    public Demandeur() {}
}