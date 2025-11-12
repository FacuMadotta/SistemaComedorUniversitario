package ar.uba.fi.ingsoft1.product_example.user;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import ar.uba.fi.ingsoft1.product_example.menu.Order;
import ar.uba.fi.ingsoft1.product_example.menu.Menu;

import java.time.ZoneId;
import java.util.List;
import java.util.Map;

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

    public void sendOrderByMail(String destiny, String name, Order order, Map<Long, Integer> menuQuantities, List<Menu> menus) {
        StringBuilder messageBuilder = new StringBuilder();
        messageBuilder.append("Hola! ").append(name).append("\n\n")
            .append("Tu pedido N° ").append(order.getId()).append(" está listo para retirar 🎉\n\n")
            .append("Detalle del pedido:\n");

        for (Menu menu : menus) {
            Integer quantity = menuQuantities.get(menu.getId());
            messageBuilder.append("- ").append(menu.getName())
                .append(" × ").append(quantity)
                .append(" = $").append(menu.getPrice() * quantity)
                .append("\n");
        }

        messageBuilder.append("\n💰 Total: $").append(order.getPrice()).append("\n\n");

        messageBuilder.append("Podés ver tu pedido en: ")
            .append(frontendUrl).append("/myorders")
            .append("\n¡Gracias por tu compra!\n");

        SimpleMailMessage mailMessage = new SimpleMailMessage();
        mailMessage.setTo(destiny);
        mailMessage.setSubject("Tu pedido #" + order.getId() + " está listo para retirar");
        mailMessage.setText(messageBuilder.toString());

        mailSender.send(mailMessage);
    }
}
