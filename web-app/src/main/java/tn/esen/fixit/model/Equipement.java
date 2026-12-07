package tn.esen.fixit.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "equipement")
public class Equipement {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String libelle;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TypeEquipement type = TypeEquipement.AUTRE;

    @Column(name = "numero_serie", unique = true, length = 100)
    private String numeroSerie;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutEquipement statut = StatutEquipement.EN_SERVICE;

    @Column(name = "date_installation")
    private LocalDate dateInstallation;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "salle_id", nullable = false)
    private Salle salle;

    public Equipement() {}

    public Long getId() { return id; }
    public String getLibelle() { return libelle; }
    public void setLibelle(String libelle) { this.libelle = libelle; }
    public TypeEquipement getType() { return type; }
    public void setType(TypeEquipement type) { this.type = type; }
    public String getNumeroSerie() { return numeroSerie; }
    public void setNumeroSerie(String numeroSerie) { this.numeroSerie = numeroSerie; }
    public StatutEquipement getStatut() { return statut; }
    public void setStatut(StatutEquipement statut) { this.statut = statut; }
    public LocalDate getDateInstallation() { return dateInstallation; }
    public void setDateInstallation(LocalDate d) { this.dateInstallation = d; }
    public Salle getSalle() { return salle; }
    public void setSalle(Salle salle) { this.salle = salle; }
}