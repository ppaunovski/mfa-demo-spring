package mk.ukim.finki.custommfa.config

import mk.ukim.finki.custommfa.domain.User
import mk.ukim.finki.custommfa.repository.UserRepository
import org.springframework.boot.CommandLineRunner
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Component

@Component
class DataInitializer(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder
) : CommandLineRunner {

    override fun run(vararg args: String?) {
        // Create test user without MFA
        if (userRepository.findByUsername("user") == null) {
            userRepository.save(
                User(
                    username = "user",
                    password = passwordEncoder.encode("password"),
                    mfaEnabled = false
                )
            )
            println("Created user: user / password (MFA disabled)")
        }

        // Create test user with MFA (will need to set up)
        if (userRepository.findByUsername("admin") == null) {
            userRepository.save(
                User(
                    username = "admin",
                    password = passwordEncoder.encode("admin123"),
                    mfaEnabled = false
                )
            )
            println("Created user: admin / admin123 (MFA disabled - can be enabled via /setup-mfa)")
        }
    }
}