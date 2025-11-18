package ar.uba.fi.ingsoft1.product_example.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);

    @Query("SELECT u FROM users u WHERE u.pending_username = :pendingUsername")
    Optional<User> findByPendingUsername(@Param("pendingUsername") String pendingUsername);

    @Query("SELECT u FROM users u WHERE u.verification_token = :token")
    Optional<User> findByVerificationToken(@Param("token") String token);

    @Query("SELECT u FROM users u WHERE u.password_reset_token = :token")
    Optional<User> findByPasswordResetToken(@Param("token") String token);
}
