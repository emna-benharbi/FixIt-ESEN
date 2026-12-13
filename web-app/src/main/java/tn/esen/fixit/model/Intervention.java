package tn.esen.fixit.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "intervention")
public class Intervention {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "datedebut", nullable = false)
    private LocalDateTime dateDebut;

    @Column(name = "datefin")
    private LocalDateTime dateFin;

    @Column(columnDefinition = "TEXT")
    private String rapport;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "ticket_id", nullable = false)
    private Ticket ticket;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "technicien_id", nullable = false)
    private Utilisateur technicien;

    @PrePersist
    void avantCreation() {
        if (dateDebut == null) dateDebut = LocalDateTime.now();
    }

    public Intervention() {}

    public Long getId() { return id; }
    public LocalDateTime getDateDebut() { return dateDebut; }
    public void setDateDebut(LocalDateTime dateDebut) { this.dateDebut = dateDebut; }
    public LocalDateTime getDateFin() { return dateFin; }
    public void setDateFin(LocalDateTime dateFin) { this.dateFin = dateFin; }
    public String getRapport() { return rapport; }
    public void setRapport(String rapport) { this.rapport = rapport; }
    public Ticket getTicket() { return ticket; }
    public void setTicket(Ticket ticket) { this.ticket = ticket; }
    public Utilisateur getTechnicien() { return technicien; }
    public void setTechnicien(Utilisateur technicien) { this.technicien = technicien; }
}