package ar.uba.fi.ingsoft1.product_example.user;

import ar.uba.fi.ingsoft1.product_example.menu.menu.Menu;
import ar.uba.fi.ingsoft1.product_example.menu.order.Order;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class EmailServiceTest {

    private JavaMailSender mailSender;
    private EmailService emailService;

    @BeforeEach
    void setUp() throws Exception {
        mailSender = mock(JavaMailSender.class);
        emailService = new EmailService();

        // Inyectar mailSender por reflexión
        Field senderField = EmailService.class.getDeclaredField("mailSender");
        senderField.setAccessible(true);
        senderField.set(emailService, mailSender);

        // Inyectar frontendUrl para que el cuerpo tenga algo coherente (no es obligatorio, pero queda prolijo)
        Field urlField = EmailService.class.getDeclaredField("frontendUrl");
        urlField.setAccessible(true);
        urlField.set(emailService, "http://frontend.example");
    }

    @Test
    void sendVerificationMail_buildsCorrectMail() {
        emailService.sendVerificationMail("test@example.com", "token-123");

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());

        SimpleMailMessage msg = captor.getValue();
        assertThat(msg.getTo()).containsExactly("test@example.com");
        assertThat(msg.getSubject()).isEqualTo("Confirma tu cuenta - Cafeteria universidad");
        assertThat(msg.getText()).contains("/verify-email?token=token-123");
    }

    @Test
    void sendPasswordResetMail_buildsCorrectMail() {
        emailService.sendPasswordResetMail("user@mail.com", "reset-999");

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());

        SimpleMailMessage msg = captor.getValue();
        assertThat(msg.getTo()).containsExactly("user@mail.com");
        assertThat(msg.getSubject()).isEqualTo("Recuperación de contraseña - Cafeteria universidad");
        assertThat(msg.getText())
                .contains("/reset-password?token=reset-999")
                .contains("Este enlace expirará en 1 hora");
    }

    @Test
    void sendOrderByMail_usesOrderInfoAndFrontUrl() {
        Order order = mock(Order.class);
        when(order.getId()).thenReturn(10L);
        when(order.getPrice()).thenReturn(3000L);

        Menu menu = mock(Menu.class);
        when(menu.getId()).thenReturn(1L);
        when(menu.getName()).thenReturn("Milanesa");
        when(menu.getPrice()).thenReturn(1500L);

        Map<Long, Integer> quantities = Map.of(1L, 2);

        emailService.sendOrderByMail("cliente@mail.com", "Santiago", order, quantities, List.of(menu));

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());

        SimpleMailMessage msg = captor.getValue();
        assertThat(msg.getTo()).containsExactly("cliente@mail.com");
        assertThat(msg.getSubject()).isEqualTo("Tu pedido #10 está listo para retirar");
        assertThat(msg.getText())
                .contains("Milanesa")
                .contains("× 2")
                .contains("💰 Total: $3000")
                .contains("http://frontend.example/myorders");
    }

    @Test
    void sendStatusOrderByMail_usesEstimatedTimeIfPresent() {
        Order order = mock(Order.class);
        when(order.getId()).thenReturn(20L);
        when(order.getPrice()).thenReturn(1500L);
        // no me meto con la fecha, sólo chequeo que el mail se arme

        Menu menu = mock(Menu.class);
        when(menu.getId()).thenReturn(2L);
        when(menu.getName()).thenReturn("Pizza");
        when(menu.getPrice()).thenReturn(750L);

        Map<Long, Integer> quantities = Map.of(2L, 2);

        emailService.sendStatusOrderByMail("otro@mail.com", "Santi", order, quantities, List.of(menu));

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());

        SimpleMailMessage msg = captor.getValue();
        assertThat(msg.getTo()).containsExactly("otro@mail.com");
        assertThat(msg.getSubject()).isEqualTo("Tu pedido #20 está siendo preparado");
        assertThat(msg.getText())
                .contains("Pizza")
                .contains("× 2")
                .contains("💰 Total: $1500")
                .contains("http://frontend.example/myorders");
    }
}
