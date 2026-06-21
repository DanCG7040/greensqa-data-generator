package com.greensqa.generator.service;
import jakarta.mail.*;
import jakarta.mail.internet.*;
import java.util.Properties;

public class EmailService {

    private final String user = "realtakercup@gmail.com";
    private final String pass = "tjzy vlwk dpor cpxa";

    public void sendCsv(String filePath, String toEmail) {

        try {
            Properties props = new Properties();
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", "true");
            props.put("mail.smtp.host", "smtp.gmail.com");
            props.put("mail.smtp.port", "587");
            props.put("mail.smtp.ssl.trust", "smtp.gmail.com");

            Session session = Session.getInstance(props, new Authenticator() {
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(user, pass);
                }
            });

            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(user));


            message.setRecipients(
                    Message.RecipientType.TO,
                    InternetAddress.parse(toEmail)
            );

            message.setSubject("CSV generado - GreenSQA");

            MimeBodyPart textPart = new MimeBodyPart();
            textPart.setText("Adjunto archivo generado automáticamente.");

            MimeBodyPart filePart = new MimeBodyPart();
            filePart.attachFile(filePath);

            Multipart multipart = new MimeMultipart();
            multipart.addBodyPart(textPart);
            multipart.addBodyPart(filePart);

            message.setContent(multipart);

            Transport.send(message);

            System.out.println("Correo enviado con exito");

        } catch (Exception e) {
            System.out.println("Error enviando correo: " + e.getMessage());
        }
    }
}