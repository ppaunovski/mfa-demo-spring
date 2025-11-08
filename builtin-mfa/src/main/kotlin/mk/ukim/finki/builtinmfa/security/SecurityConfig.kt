package mk.ukim.finki.builtinmfa.security

import mk.ukim.finki.builtinmfa.domain.User
import mk.ukim.finki.builtinmfa.service.CustomUserDetailsService

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.AuthenticationSuccessHandler

@Configuration
@EnableWebSecurity
class SecurityConfig(
    private val userDetailsService: CustomUserDetailsService
) {

    @Bean
    fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {
        http
            .authorizeHttpRequests { auth ->
                auth
                    .requestMatchers("/", "/register", "/css/**", "/js/**", "/h2-console/**").permitAll()
                    .anyRequest().authenticated()
            }
            .formLogin { form ->
                form
                    .loginPage("/login")
                    .successHandler(mfaAuthenticationSuccessHandler())
                    .permitAll()
            }
            .logout { logout ->
                logout.permitAll()
            }
            .csrf { csrf ->
                csrf.ignoringRequestMatchers("/h2-console/**")
            }
            .headers { headers ->
                headers.frameOptions { it.sameOrigin() }
            }
            .userDetailsService(userDetailsService)

        return http.build()
    }

    @Bean
    fun passwordEncoder(): PasswordEncoder = BCryptPasswordEncoder()

    @Bean
    fun mfaAuthenticationSuccessHandler(): AuthenticationSuccessHandler {
        return AuthenticationSuccessHandler { request, response, authentication ->
            val userDetails = authentication.principal as CustomUserDetailsService.CustomUserDetails

            // Check if user has MFA enabled
            val user = userDetailsService.loadUserByUsername(userDetails.username)

            if (user is CustomUserDetailsService.CustomUserDetails && user.isMfaEnabled()) {
                // Redirect to MFA verification page
                response.sendRedirect("/mfa/verify")
            } else {
                // Normal login flow
                response.sendRedirect("/dashboard")
            }
        }
    }
}