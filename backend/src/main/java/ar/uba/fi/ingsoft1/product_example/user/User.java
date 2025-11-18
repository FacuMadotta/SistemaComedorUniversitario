package ar.uba.fi.ingsoft1.product_example.user;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Entity(name = "users")
@NoArgsConstructor
@Getter
@Setter
public class User implements UserDetails, UserCredentials {

    @Id
    @GeneratedValue
    @Setter(lombok.AccessLevel.NONE)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String surname;

    @Column(nullable = false)
    private int age;

    @Column(nullable = false)
    private String direction;

    @Column(nullable = false)
    private String role;

    @Column(columnDefinition = "TEXT")
    private String profile_image;

    @Column(nullable = false)
    private boolean email_verified;

    @Column(unique = true)
    private String pending_username;

    @Column()
    private String verification_token;

    @Column
    private LocalDateTime token_expiration;

    @Column
    private String password_reset_token;

    @Column
    private LocalDateTime password_reset_token_expiration;

    @Builder
    public User(String username, String password, String role, String name, String surname, int age, String direction, String profileImage) {
        this.username = username;
        this.password = password;
        this.role = role;
        this.name = name;
        this.surname = surname;
        this.age = age;
        this.direction = direction;
        this.profile_image = profileImage;
        this.email_verified = false;
        this.verification_token = UUID.randomUUID().toString();
        this.token_expiration = LocalDateTime.now().plusHours(24);
    }

    @Override
    public String username() {
        return this.username;
    }

    @Override
    public String password() {
        return this.password;
    }

    public boolean isVerificationTokenExpired() {
        return token_expiration != null && LocalDateTime.now().isAfter(token_expiration);
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority(role));
    }

    // Metodos para que Spring Security maneje el login por si mismo
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return email_verified;
    }

    public boolean isPasswordResetTokenExpired() {
        return password_reset_token_expiration != null && LocalDateTime.now().isAfter(password_reset_token_expiration);
    }
}
