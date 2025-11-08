package mk.ukim.finki.custommfa.service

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

    fun verifyCode(secret: String, code: Int): Boolean {
        return gAuth.authorize(secret, code)
    }

    fun getQrCodeUrl(username: String, secret: String): String {
        return GoogleAuthenticatorQRGenerator.getOtpAuthTotpURL(
            "CustomMFA-Demo",
            username,
            GoogleAuthenticatorKey.Builder(secret).build()
        )
    }
}