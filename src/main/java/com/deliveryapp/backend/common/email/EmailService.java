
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

    public void sendPasswordResetEmail(
            String recipient,
            String name,
            String resetUrl) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(sender);
        message.setTo(recipient);
        message.setSubject("Recuperación de contraseña - DeliveryApp");

        message.setText(
                "Hola " + name + ",\n\n" +
                        "Recibimos una solicitud para restablecer la contraseña " +
                        "de tu cuenta de DeliveryApp.\n\n" +
                        "Para establecer una nueva contraseña, ingresá al siguiente enlace:\n\n" +
                        resetUrl + "\n\n" +
                        "Este enlace vence en 60 minutos y solo puede utilizarse una vez.\n\n" +
                        "Si no solicitaste restablecer tu contraseña, podés ignorar este correo.\n\n" +
                        "Saludos,\nEquipo de DeliveryApp"
        );

        mailSender.send(message);
    }

    public void sendAdminDeletionEmail(
            String recipient,
            String name,
            String elementType,
            String elementName
    ) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(sender);
        message.setTo(recipient);
        message.setSubject("Notificación de administración - DeliveryApp");

        message.setText(
                "Hola " + name + ",\n\n" +

                        "Te informamos que la administración de DeliveryApp " +
                        "ha eliminado el siguiente elemento asociado a tu cuenta:\n\n" +

                        "Tipo: " + elementType + "\n" +
                        "Nombre: " + elementName + "\n\n" +

                        "La eliminación se realizó debido a un incumplimiento " +
                        "de las normas y políticas de uso de la plataforma.\n\n" +

                        "Saludos,\n" +
                        "Equipo de DeliveryApp"
        );

        mailSender.send(message);
    }

    public void sendApprovalResultEmail(
            String recipient,
            String name,
            String requestType,
            String requestName,
            boolean approved
    ) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(sender);
        message.setTo(recipient);

        message.setSubject(
                approved
                        ? "Solicitud aprobada - DeliveryApp"
                        : "Solicitud rechazada - DeliveryApp"
        );

        String resultado = approved
                ? "ha sido APROBADA"
                : "ha sido RECHAZADA";

        message.setText(
                "Hola " + name + ",\n\n" +

                        "Te informamos que tu solicitud de " +
                        requestType + " " + resultado + ".\n\n" +

                        "Elemento solicitado: " + requestName + "\n\n" +

                        (approved
                                ? "Ya podés utilizar la funcionalidad correspondiente en DeliveryApp."
                                : "Por el momento no podrás utilizar la funcionalidad solicitada. Si tenés dudas, podés comunicarte con la administración."
                        ) +

                        "\n\nSaludos,\nEquipo de DeliveryApp"
        );

        mailSender.send(message);
    }
}
