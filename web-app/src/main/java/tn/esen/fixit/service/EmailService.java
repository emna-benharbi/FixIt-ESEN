package tn.esen.fixit.service;

import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import java.util.Properties;

public class EmailService {

    public void envoyerInvitationAdmin(String emailDestinataire, String token) {

        String emailExpediteur = System.getenv("FIXIT_EMAIL");
        String motDePasse = System.getenv("FIXIT_EMAIL_PASSWORD");

        if (emailExpediteur == null || motDePasse == null
                || emailExpediteur.isBlank() || motDePasse.isBlank()) {
            throw new IllegalStateException(
                    "La configuration email est absente."
            );
        }

        String lien = "http://localhost:8090/fixit-web/admin/activer-compte?token="
                + token;

        Properties properties = new Properties();
        properties.put("mail.smtp.auth", "true");
        properties.put("mail.smtp.starttls.enable", "true");
        properties.put("mail.smtp.host", "smtp.gmail.com");
        properties.put("mail.smtp.port", "587");
        properties.put("mail.smtp.ssl.trust", "smtp.gmail.com");

        Session session = Session.getInstance(
                properties,
                new Authenticator() {
                    @Override
                    protected PasswordAuthentication getPasswordAuthentication() {
                        return new PasswordAuthentication(
                                emailExpediteur,
                                motDePasse
                        );
                    }
                }
        );

        try {
            Message message = new MimeMessage(session);

            message.setFrom(new InternetAddress(emailExpediteur));
            message.setRecipients(
                    Message.RecipientType.TO,
                    InternetAddress.parse(emailDestinataire)
            );

            message.setSubject("Invitation - Administrateur FixIt ESEN");

            message.setText(
                    "Bonjour,\n\n"
                            + "Un compte administrateur FixIt ESEN a été créé pour vous.\n\n"
                            + "Pour activer votre compte et définir votre mot de passe, "
                            + "cliquez sur le lien suivant :\n\n"
                            + lien
                            + "\n\nCe lien est valable pendant 30 minutes et ne peut "
                            + "être utilisé qu'une seule fois.\n\n"
                            + "Si vous n'êtes pas à l'origine de cette demande, "
                            + "ignorez cet email.\n\n"
                            + "L'équipe FixIt ESEN"
            );

            Transport.send(message);

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Impossible d'envoyer l'email d'invitation.", e
            );
        }
    }
}
