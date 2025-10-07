package ar.uba.fi.ingsoft1.product_example.user;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
    @Autowired
    private JavaMailSender mailSender;
    @Value("${app.frontend.url}")
    private String frontendUrl;

    public void sendVerificationMail(String destiny, String verificationToken) {
        SimpleMailMessage mailMessage = new SimpleMailMessage();
        mailMessage.setTo(destiny);
        mailMessage.setSubject("Confirma tu cuenta - Cafeteria universidad");
        mailMessage.setText("Hace click en el siguiente link para verificar tu cuenta:\n" + frontendUrl + "/verify-email?token=" + verificationToken);
        mailSender.send(mailMessage);
    }

    public void sendPasswordResetMail(String destiny, String resetToken) {
        SimpleMailMessage mailMessage = new SimpleMailMessage();
        mailMessage.setTo(destiny);
        mailMessage.setSubject("Recuperación de contraseña - Cafeteria universidad");
        mailMessage.setText("Hace clic en el siguiente enlace para restablecer tu contraseña:\n" + 
                        frontendUrl + "/reset-password?token=" + resetToken + 
                        "\n\nEste enlace expirará en 1 hora.\n\n" +
                        "Si no solicitaste este cambio, ignora este email.");
        mailSender.send(mailMessage);
    }
}
