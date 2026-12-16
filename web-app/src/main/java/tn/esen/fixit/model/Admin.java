package tn.esen.fixit.model;

import jakarta.persistence.*;

@Entity
@DiscriminatorValue("ADMIN")
public class Admin extends Utilisateur {

    public Admin() {}

    @Override
    public Role getRole() {
        return Role.ADMIN;
    }
}