
package tn.esen.fixit.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "notification")
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "ticket_id", nullable = false, unique = true)
    private Ticket ticket;

    @Column(nullable = false, length = 255)
    private String message;

    @Column(nullable = false, length = 20)
    private String statut = "ACTIVE";

    @Column(name = "date_notification", nullable = false)
    private LocalDateTime dateNotification;

    @Column(name = "date_traitement")
    private LocalDateTime dateTraitement;

    @PrePersist
    void avantCreation() {
        if (dateNotification == null) {
            dateNotification = LocalDateTime.now();
        }
    }

    public Notification() {}

    public Long getId() {
        return id;
    }

    public Ticket getTicket() {
        return ticket;
    }

    public void setTicket(Ticket ticket) {
        this.ticket = ticket;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public LocalDateTime getDateNotification() {
        return dateNotification;
    }

    public LocalDateTime getDateTraitement() {
        return dateTraitement;
    }

    public void setDateTraitement(LocalDateTime dateTraitement) {
        this.dateTraitement = dateTraitement;
    }
    public String getDateTraitementFormatee() {
        if (dateTraitement == null) {
            return "—";
        }

        return dateTraitement.format(
                java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy 'à' HH:mm")
        );
    }public String getDateNotificationFormatee() {
        if (dateNotification == null) {
            return "—";
        }

        return dateNotification.format(
                java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy 'à' HH:mm")
        );
    }
}
