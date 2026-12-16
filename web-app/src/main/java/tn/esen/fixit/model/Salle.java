package tn.esen.fixit.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "salle", uniqueConstraints = @UniqueConstraint(columnNames = {"batiment_id", "numero"}))
public class Salle {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String numero;

    private int etage;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "batiment_id", nullable = false)
    private Batiment batiment;

    @OneToMany(
            mappedBy = "salle",
            cascade = {CascadeType.PERSIST, CascadeType.MERGE}
    )
    private List<Equipement> equipements = new ArrayList<>();

    public Salle() {}

    public Long getId() { return id; }
    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }
    public int getEtage() { return etage; }
    public void setEtage(int etage) { this.etage = etage; }
    public Batiment getBatiment() { return batiment; }
    public void setBatiment(Batiment batiment) { this.batiment = batiment; }
    public List<Equipement> getEquipements() { return equipements; }
    public void setEquipements(List<Equipement> equipements) { this.equipements = equipements; }
}