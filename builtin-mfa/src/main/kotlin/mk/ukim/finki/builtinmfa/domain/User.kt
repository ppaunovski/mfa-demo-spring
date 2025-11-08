package mk.ukim.finki.builtinmfa.domain

import jakarta.persistence.*

@Entity
@Table(name = "users")
data class User(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @Column(unique = true, nullable = false)
    val username: String,

    @Column(nullable = false)
    val password: String,

    @Column(name = "mfa_secret")
    var mfaSecret: String? = null,

    @Column(name = "mfa_enabled")
    var mfaEnabled: Boolean = false,

    @Column(nullable = false)
    val enabled: Boolean = true,

    @Column(nullable = false)
    val role: String = "USER"
)