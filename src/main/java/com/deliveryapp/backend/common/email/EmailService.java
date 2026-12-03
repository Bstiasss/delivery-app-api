
package com.deliveryapp.backend.common.email;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String sender;

    public void sendVerificationEmail(
            String recipient,
            String name,
            String verificationUrl) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(sender);
        message.setTo(recipient);
        message.setSubject("Verificación de cuenta - DeliveryApp");

        message.setText(
                "Hola " + name + ",\n\n" +
                        "¡Gracias por registrarte en DeliveryApp!\n\n" +
                        "Para verificar tu dirección de correo electrónico, " +
                        "ingresá al siguiente enlace:\n\n" +
                        verificationUrl + "\n\n" +
                        "Este enlace vence en 24 horas y solo puede utilizarse una vez.\n\n" +
                        "Si no solicitaste esta cuenta, podés ignorar este correo.\n\n" +
                        "Saludos,\nEquipo de DeliveryApp"
        );

        mailSender.send(message);
    }
}
