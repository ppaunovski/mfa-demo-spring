package mk.ukim.finki.custommfa.security

import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import mk.ukim.finki.custommfa.repository.UserRepository
import org.springframework.security.authentication.AnonymousAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

@Component
class CustomMFAFilter(
    private val userRepository: UserRepository,
): OncePerRequestFilter() {
    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        val auth = SecurityContextHolder.getContext().authentication

        // Check if user is authenticated but not fully verified
        if (auth != null && auth.isAuthenticated && auth !is AnonymousAuthenticationToken) {
            val username = auth.name
            val user = userRepository.findByUsername(username)

            // Check if MFA is required for this user
            if (user != null && user.mfaEnabled) {
                val session = request.session
                val mfaVerified = session.getAttribute("MFA_VERIFIED") as? Boolean

                // If MFA not verified yet, handle it
                if (mfaVerified != true) {
                    handleMFARequired(request, response, user.username)
                    return
                }
            }
        }

        filterChain.doFilter(request, response)
    }

    private fun handleMFARequired(
        request: HttpServletRequest,
        response: HttpServletResponse,
        username: String
    ) {
        val session = request.session
        val mfaVerified = session.getAttribute("MFA_VERIFIED") as? Boolean

        // If already verified, allow access
        if (mfaVerified == true) {
            return
        }

        // Check if this is an MFA verification attempt or static resources
        val requestUri = request.requestURI
        if (requestUri == "/verify-mfa" || requestUri == "/mfa-verification" ||
            requestUri.startsWith("/css") || requestUri.startsWith("/js") ||
            requestUri == "/logout") {
            // Let it through - don't filter these requests
            return
        }

        // Mark as partially authenticated
        session.setAttribute("PARTIAL_AUTH", true)
        session.setAttribute("USERNAME", username)

        // Redirect to MFA verification page
        response.sendRedirect("/mfa-verification")
    }

    override fun shouldNotFilter(request: HttpServletRequest): Boolean {
        val path = request.requestURI
        return path.startsWith("/css") ||
            path.startsWith("/js") ||
            path.startsWith("/images") ||
            path == "/mfa-verification" ||
            path == "/verify-mfa"
    }
}