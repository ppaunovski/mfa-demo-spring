package mk.ukim.finki.builtinmfa.service
import mk.ukim.finki.builtinmfa.repository.UserRepository
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.stereotype.Service

@Service
class CustomUserDetailsService(
    private val userRepository: UserRepository
) : UserDetailsService {

    override fun loadUserByUsername(username: String): UserDetails {
        val user = userRepository.findByUsername(username)
            ?: throw UsernameNotFoundException("User not found: $username")

        return CustomUserDetails(
            username = user.username,
            password = user.password,
            authorities = listOf(SimpleGrantedAuthority("ROLE_${user.role}")),
            enabled = user.enabled,
            mfaEnabled = user.mfaEnabled,
            mfaSecret = user.mfaSecret
        )
    }

    class CustomUserDetails(
        private val username: String,
        private val password: String,
        private val authorities: Collection<SimpleGrantedAuthority>,
        private val enabled: Boolean,
        private val mfaEnabled: Boolean,
        private val mfaSecret: String?
    ) : UserDetails {

        override fun getAuthorities() = authorities
        override fun getPassword() = password
        override fun getUsername() = username
        override fun isEnabled() = enabled
        override fun isAccountNonExpired() = true
        override fun isAccountNonLocked() = true
        override fun isCredentialsNonExpired() = true

        fun isMfaEnabled() = mfaEnabled
        fun getMfaSecret() = mfaSecret
    }
}