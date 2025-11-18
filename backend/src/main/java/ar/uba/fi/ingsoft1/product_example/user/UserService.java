package ar.uba.fi.ingsoft1.product_example.user;

import ar.uba.fi.ingsoft1.product_example.config.security.JwtService;
import ar.uba.fi.ingsoft1.product_example.config.security.JwtUserDetails;
import ar.uba.fi.ingsoft1.product_example.user.enums.PasswordResetRequestResult;
import ar.uba.fi.ingsoft1.product_example.user.enums.PasswordResetResult;
import ar.uba.fi.ingsoft1.product_example.user.enums.TokenValidationResult;
import ar.uba.fi.ingsoft1.product_example.user.refresh_token.RefreshToken;
import ar.uba.fi.ingsoft1.product_example.user.refresh_token.RefreshTokenService;
import ar.uba.fi.ingsoft1.product_example.user.dtos.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import java.util.List;

@Service
@Transactional
class UserService implements UserDetailsService {

    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final RefreshTokenService refreshTokenService;

    @Value("${app.admin.creation.password}")
    private String adminCreationPassword;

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
                    var msg = String.format("Nombre de usuario '%s' no encontrado", username);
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
        }
        if ("ROLE_ADMIN".equals(data.role())) {
            if (data.adminPassword() == null || !data.adminPassword().equals(adminCreationPassword)) {
                throw new IllegalArgumentException("Contraseña de administrador incorrecta");
            }
        }
        
        var user = data.asUser(passwordEncoder::encode);
        userRepository.save(user);
        return Optional.of(user);
    }

    Optional<TokenDTO> loginUser(UserCredentials data) {
        Optional<User> maybeUser = userRepository.findByUsername(data.username());
        return maybeUser
                .filter(user -> passwordEncoder.matches(data.password(), user.getPassword()))
                .filter(User::isEnabled)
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

    Optional<User> findByPendingUsername(String pendingUsername){
        return userRepository.findByPendingUsername(pendingUsername);
    }

    void verifyUser(User user) {
        if (user.getPending_username() != null && !user.getPending_username().isBlank()) {
            user.setUsername(user.getPending_username());
            user.setPending_username(null);
        }
        user.setEmail_verified(true);
        user.setVerification_token(null);
        user.setToken_expiration(null);
        userRepository.save(user);
    }

    void regenerateVerificationToken(User user) {
        user.setVerification_token(UUID.randomUUID().toString());
        user.setToken_expiration(LocalDateTime.now().plusHours(24));
        userRepository.save(user);
    }

    public void cancelEmailChange(Long userId) {
        Optional<User> userOpt = findById(userId);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.setPending_username(null);
            user.setVerification_token(null);
            user.setToken_expiration(null);
            userRepository.save(user);
        }
    }

    private TokenDTO generateTokens(User user) {
        String accessToken = jwtService.createToken(new JwtUserDetails(
                user.getId(),
                user.getUsername(),
                user.getRole()
        ));
        RefreshToken refreshToken = refreshTokenService.createFor(user);
        return new TokenDTO(accessToken, refreshToken.value());
    }

    public PasswordResetRequestResult requestPasswordReset(String email) {
        Optional<User> userOpt = userRepository.findByUsername(email);
        
        if (userOpt.isEmpty()) {
            return PasswordResetRequestResult.USER_NOT_FOUND;
        }
        
        User user = userOpt.get();

        if (!user.isEmail_verified()) {
            return PasswordResetRequestResult.EMAIL_NOT_VERIFIED;
        }

        String resetToken = UUID.randomUUID().toString();
        user.setPassword_reset_token(resetToken);
        user.setPassword_reset_token_expiration(LocalDateTime.now().plusHours(1));

        userRepository.save(user);
        
        return PasswordResetRequestResult.SUCCESS;
    }

    public Optional<User> findByPasswordResetToken(String token) {
        return userRepository.findByPasswordResetToken(token);
    }

    public TokenValidationResult validatePasswordResetToken(String token) {
        Optional<User> userOpt = findByPasswordResetToken(token);
        
        if (userOpt.isEmpty()) {
            return TokenValidationResult.INVALID_TOKEN;
        }
        
        User user = userOpt.get();

        if (!user.isEmail_verified()) {
            return TokenValidationResult.EMAIL_NOT_VERIFIED;
        }

        if (user.isPasswordResetTokenExpired()) {
            return TokenValidationResult.EXPIRED_TOKEN;
        }
        
        return TokenValidationResult.VALID;
    }

    public PasswordResetResult resetPassword(String token, String newPassword) {
        Optional<User> userOpt = findByPasswordResetToken(token);
        
        if (userOpt.isEmpty()) {
            return PasswordResetResult.INVALID_TOKEN;
        }
        
        User user = userOpt.get();
        
        if (!user.isEmail_verified()) {
            return PasswordResetResult.EMAIL_NOT_VERIFIED;
        }

        if (user.isPasswordResetTokenExpired()) {
            return PasswordResetResult.EXPIRED_TOKEN;
        }
        
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setPassword_reset_token(null);
        user.setPassword_reset_token_expiration(null);

        userRepository.save(user);
        
        return PasswordResetResult.SUCCESS;
    }

    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    public User saveUser(User user) {
        return userRepository.save(user);
    }

    public List<UserDataDTO> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .filter(user -> !user.getRole().equals("ROLE_ADMIN"))
                .map(user -> new UserDataDTO(
                        user.getId(),
                        user.getUsername(),
                        user.getName(),
                        user.getSurname(),
                        user.getRole()
                ))
                .toList();
    }

    public boolean changePassword(Long userId, String currentPassword, String newPassword) {
        Optional<User> userOpt = findById(userId);
        if (userOpt.isEmpty()) {
            throw new IllegalArgumentException("Usuario no encontrado");
        }

        User user = userOpt.get();

        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            return false;
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        return true;
    }
}