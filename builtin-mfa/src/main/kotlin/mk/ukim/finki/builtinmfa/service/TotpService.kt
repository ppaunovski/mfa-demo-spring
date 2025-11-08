package mk.ukim.finki.builtinmfa.service

import com.warrenstrange.googleauth.GoogleAuthenticator
import com.warrenstrange.googleauth.GoogleAuthenticatorKey
import com.warrenstrange.googleauth.GoogleAuthenticatorQRGenerator
import org.springframework.stereotype.Service

@Service
class TotpService {

    private val gAuth = GoogleAuthenticator()

    fun generateSecret(): String {
        val key: GoogleAuthenticatorKey = gAuth.createCredentials()
        return key.key
    }

    fun verifyCode(secret: String, code: String): Boolean {
        return try {
            gAuth.authorize(secret, code.toInt())
        } catch (e: NumberFormatException) {
            false
        }
    }

    fun generateQrCodeUrl(username: String, secret: String, issuer: String = "MFA-Demo"): String {
        return GoogleAuthenticatorQRGenerator.getOtpAuthTotpURL(
            issuer,
            username,
            GoogleAuthenticatorKey.Builder(secret).build()
        )
    }
}