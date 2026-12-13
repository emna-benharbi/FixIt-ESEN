package tn.esen.fixit.model;

import jakarta.persistence.*;

@Entity
@Table(name = "utilisateur")
public class Utilisateur {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nom;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    /** Hash BCrypt (jamais le mot de passe en clair). */
    @Column(name = "motdepasse", nullable = false, length = 100)
    private String motDePasse;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role = Role.DEMANDEUR;

    /** Spécialité d'un technicien : type d'équipement dont il s'occupe (null pour les autres rôles). */
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private TypeEquipement specialite;

    public Utilisateur() {}

    public Long getId() { return id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    public TypeEquipement getSpecialite() { return specialite; }
    public void setSpecialite(TypeEquipement specialite) { this.specialite = specialite; }
}