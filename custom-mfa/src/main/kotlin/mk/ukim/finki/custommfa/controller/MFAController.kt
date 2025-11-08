package mk.ukim.finki.custommfa.controller

import com.google.zxing.BarcodeFormat
import com.google.zxing.client.j2se.MatrixToImageWriter
import com.google.zxing.qrcode.QRCodeWriter
import jakarta.servlet.http.HttpSession
import mk.ukim.finki.custommfa.repository.UserRepository
import mk.ukim.finki.custommfa.service.TotpService
import org.springframework.http.MediaType
import org.springframework.security.core.Authentication
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseBody
import java.io.ByteArrayOutputStream

@Controller
class MFAController(
    private val totpService: TotpService,
    private val userRepository: UserRepository
) {

    @GetMapping("/mfa-verification")
    fun mfaVerification(session: HttpSession, model: Model): String {
        val partialAuth = session.getAttribute("PARTIAL_AUTH") as? Boolean
        val username = session.getAttribute("USERNAME") as? String

        if (partialAuth != true || username == null) {
            return "redirect:/login"
        }

        model.addAttribute("username", username)
        return "mfa-verification"
    }

    @PostMapping("/verify-mfa")
    fun verifyMFA(
        @RequestParam code: Int,
        session: HttpSession,
        model: Model
    ): String {
        val username = session.getAttribute("USERNAME") as? String
        val partialAuth = session.getAttribute("PARTIAL_AUTH") as? Boolean

        if (username == null || partialAuth != true) {
            return "redirect:/login"
        }

        val user = userRepository.findByUsername(username)
        if (user == null || user.mfaSecret == null) {
            return "redirect:/login"
        }

        val isValid = totpService.verifyCode(user.mfaSecret, code)

        return if (isValid) {
            session.setAttribute("MFA_VERIFIED", true)
            session.removeAttribute("PARTIAL_AUTH")
            "redirect:/dashboard"
        } else {
            model.addAttribute("error", "Invalid code. Please try again.")
            model.addAttribute("username", username)
            "mfa-verification"
        }
    }

    @GetMapping("/setup-mfa")
    fun setupMfa(authentication: Authentication, model: Model): String {
        val username = authentication.name
        val user = userRepository.findByUsername(username)

        if (user != null && user.mfaEnabled) {
            model.addAttribute("message", "MFA is already enabled for your account")
            return "setup-mfa"
        }

        val secret = totpService.generateSecret()
        val qrUrl = totpService.getQrCodeUrl(username, secret)

        model.addAttribute("secret", secret)
        model.addAttribute("qrUrl", qrUrl)
        model.addAttribute("username", username)

        return "setup-mfa"
    }

    @GetMapping("/qr-code", produces = [MediaType.IMAGE_PNG_VALUE])
    @ResponseBody
    fun generateQRCode(@RequestParam url: String): ByteArray {
        val qrCodeWriter = QRCodeWriter()
        val bitMatrix = qrCodeWriter.encode(url, BarcodeFormat.QR_CODE, 350, 350)

        val outputStream = ByteArrayOutputStream()
        MatrixToImageWriter.writeToStream(bitMatrix, "PNG", outputStream)

        return outputStream.toByteArray()
    }

    @PostMapping("/enable-mfa")
    fun enableMfa(
        @RequestParam secret: String,
        @RequestParam code: Int,
        authentication: Authentication,
        model: Model
    ): String {
        val username = authentication.name
        val isValid = totpService.verifyCode(secret, code)

        if (isValid) {
            val user = userRepository.findByUsername(username)
            if (user != null) {
                val updatedUser = user.copy(mfaEnabled = true, mfaSecret = secret)
                userRepository.save(updatedUser)
                model.addAttribute("success", "MFA enabled successfully!")
            }
        } else {
            model.addAttribute("error", "Invalid code. Please try again.")
            model.addAttribute("secret", secret)
            model.addAttribute("qrUrl", totpService.getQrCodeUrl(username, secret))
        }

        return "setup-mfa"
    }
}