package ar.uba.fi.ingsoft1.product_example.user;

import ar.uba.fi.ingsoft1.product_example.config.security.JwtService;
import ar.uba.fi.ingsoft1.product_example.config.security.JwtUserDetails;
import ar.uba.fi.ingsoft1.product_example.user.refresh_token.RefreshToken;
import ar.uba.fi.ingsoft1.product_example.user.refresh_token.RefreshTokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
class UserService implements UserDetailsService {

    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final RefreshTokenService refreshTokenService;

    @Autowired
    UserService(
            JwtService jwtService,
            PasswordEncoder passwordEncoder,
            UserRepository userRepository,
            RefreshTokenService refreshTokenService
    ) {
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
        this.refreshTokenService = refreshTokenService;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepository
                .findByUsername(username)
                .orElseThrow(() -> {
                    var msg = String.format("Username '%s' not found", username);
                    return new UsernameNotFoundException(msg);
                });
    }

    Optional<TokenDTO> createUser(UserCreateDTO data) {
        if (userRepository.findByUsername(data.username()).isPresent()) {
            return loginUser(data);
        } else {
            var user = data.asUser(passwordEncoder::encode);
            userRepository.save(user);
            return Optional.of(generateTokens(user));
        }
    }

    Optional<User> createUserUnverified(UserCreateDTO data) {
        if (userRepository.findByUsername(data.username()).isPresent()) {
            return Optional.empty();
        } else {
            var user = data.asUser(passwordEncoder::encode);
            userRepository.save(user);
            return Optional.of(user);
        }
    }

    Optional<TokenDTO> loginUser(UserCredentials data) {
        Optional<User> maybeUser = userRepository.findByUsername(data.username());
        return maybeUser
                .filter(user -> passwordEncoder.matches(data.password(), user.getPassword()))
                .filter(User::isEnabled) // Verificar que el usuario esté habilitado (email verificado)
                .map(this::generateTokens);
    }

    Optional<TokenDTO> refresh(RefreshDTO data) {
        return refreshTokenService.findByValue(data.refreshToken())
                .map(RefreshToken::user)
                .map(this::generateTokens);
    }

    Optional<User> findByVerificationToken(String token){
        return userRepository.findByVerificationToken(token);
    }

    Optional<User> findByUsername(String username){
        return userRepository.findByUsername(username);
    }

    void verifyUser(User user) {
        user.setEmailVerified(true);
        user.setVerificationToken(null);
        user.setVerificationTokenExpires(null);
        userRepository.save(user);
    }

    void regenerateVerificationToken(User user) {
        user.setVerificationToken(UUID.randomUUID().toString());
        user.setVerificationTokenExpires(LocalDateTime.now().plusHours(24));
        userRepository.save(user);
    }


    private TokenDTO generateTokens(User user) {
        String accessToken = jwtService.createToken(new JwtUserDetails(
                user.getUsername(),
                user.getRole()
        ));
        RefreshToken refreshToken = refreshTokenService.createFor(user);
        return new TokenDTO(accessToken, refreshToken.value());
    }

    public enum PasswordResetRequestResult {
        SUCCESS,
        USER_NOT_FOUND,
        EMAIL_NOT_VERIFIED
    }

    // Solicitar restablecimiento de contraseña
    public PasswordResetRequestResult requestPasswordReset(String email) {
        Optional<User> userOpt = userRepository.findByUsername(email);
        
        if (userOpt.isEmpty()) {
            return PasswordResetRequestResult.USER_NOT_FOUND;
        }
        
        User user = userOpt.get();
        
        if (!user.isEmailVerified()) {
            return PasswordResetRequestResult.EMAIL_NOT_VERIFIED;
        }
        
        // Generar token de recuperación
        String resetToken = UUID.randomUUID().toString();
        user.setPasswordResetToken(resetToken);
        user.setPasswordResetTokenExpiration(LocalDateTime.now().plusHours(1)); // Expira en 1 hora
        
        userRepository.save(user);
        
        return PasswordResetRequestResult.SUCCESS;
    }

    // Buscar usuario por token de restablecimiento de contraseña
    public Optional<User> findByPasswordResetToken(String token) {
        return userRepository.findByPasswordResetToken(token);
    }

    public enum TokenValidationResult {
        VALID,
        INVALID_TOKEN,
        EXPIRED_TOKEN,
        EMAIL_NOT_VERIFIED
    }

    // Validar token de restablecimiento de contraseña
    public TokenValidationResult validatePasswordResetToken(String token) {
        Optional<User> userOpt = findByPasswordResetToken(token);
        
        if (userOpt.isEmpty()) {
            return TokenValidationResult.INVALID_TOKEN;
        }
        
        User user = userOpt.get();
        
        if (!user.isEmailVerified()) {
            return TokenValidationResult.EMAIL_NOT_VERIFIED;
        }

        if (user.isPasswordResetTokenExpired()) {
            return TokenValidationResult.EXPIRED_TOKEN;
        }
        
        return TokenValidationResult.VALID;
    }

    public enum PasswordResetResult {
        SUCCESS,
        INVALID_TOKEN,
        EXPIRED_TOKEN,
        EMAIL_NOT_VERIFIED
    }

    // Restablecer contraseña usando el token
    public PasswordResetResult resetPassword(String token, String newPassword) {
        Optional<User> userOpt = findByPasswordResetToken(token);
        
        if (userOpt.isEmpty()) {
            return PasswordResetResult.INVALID_TOKEN;
        }
        
        User user = userOpt.get();
        
        if (!user.isEmailVerified()) {
            return PasswordResetResult.EMAIL_NOT_VERIFIED;
        }

        if (user.isPasswordResetTokenExpired()) {
            return PasswordResetResult.EXPIRED_TOKEN;
        }
        
        // Actualizar contraseña
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setPasswordResetToken(null);
        user.setPasswordResetTokenExpiration(null);
        
        userRepository.save(user);
        
        return PasswordResetResult.SUCCESS;
    }
}
