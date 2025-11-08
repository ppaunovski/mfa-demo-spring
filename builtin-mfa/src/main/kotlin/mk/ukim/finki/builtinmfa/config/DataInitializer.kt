package mk.ukim.finki.builtinmfa.config

import mk.ukim.finki.builtinmfa.domain.User
import mk.ukim.finki.builtinmfa.repository.UserRepository
import org.springframework.boot.CommandLineRunner
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.crypto.password.PasswordEncoder

@Configuration
class DataInitializer {

    @Bean
    fun initData(userRepository: UserRepository, passwordEncoder: PasswordEncoder) = CommandLineRunner {
        // Create a demo user if it doesn't exist
        if (userRepository.findByUsername("demo") == null) {
            val demoUser = User(
                username = "demo",
                password = passwordEncoder.encode("password"),
                role = "USER"
            )
            userRepository.save(demoUser)
            println("✓ Demo user created: username='demo', password='password'")
        }
    }
}