package tn.esen.fixit.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "batiment")
public class Batiment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String nom;

    @Column(length = 255)
    private String description;

    @OneToMany(
            mappedBy = "batiment",
            cascade = {CascadeType.PERSIST, CascadeType.MERGE}
    )
    private List<Salle> salles = new ArrayList<>();

    public Batiment() {}
    public Batiment(String nom, String description) { this.nom = nom; this.description = description; }

    public Long getId() { return id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public List<Salle> getSalles() { return salles; }
    public void setSalles(List<Salle> salles) { this.salles = salles; }
}