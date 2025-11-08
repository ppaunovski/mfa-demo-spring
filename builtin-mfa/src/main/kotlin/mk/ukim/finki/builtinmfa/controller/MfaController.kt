package mk.ukim.finki.builtinmfa.controller

import mk.ukim.finki.builtinmfa.repository.UserRepository
import mk.ukim.finki.builtinmfa.service.TotpService
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.*
import org.springframework.web.servlet.mvc.support.RedirectAttributes

@Controller
@RequestMapping("/mfa")
class MfaController(
    private val userRepository: UserRepository,
    private val totpService: TotpService
) {

    @GetMapping("/setup")
    fun setupMfa(@AuthenticationPrincipal userDetails: UserDetails, model: Model): String {
        val user = userRepository.findByUsername(userDetails.username)
            ?: return "redirect:/dashboard?error=user_not_found"

        if (user.mfaEnabled) {
            return "redirect:/dashboard?info=mfa_already_enabled"
        }

        // Generate new secret
        val secret = totpService.generateSecret()
        user.mfaSecret = secret
        userRepository.save(user)

        // Generate QR code URL
        val qrCodeUrl = totpService.generateQrCodeUrl(user.username, secret)

        model.addAttribute("secret", secret)
        model.addAttribute("qrCodeUrl", qrCodeUrl)
        model.addAttribute("username", user.username)

        return "setup-mfa"
    }

    @PostMapping("/setup/verify")
    fun verifySetup(
        @AuthenticationPrincipal userDetails: UserDetails,
        @RequestParam code: String,
        redirectAttributes: RedirectAttributes
    ): String {
        val user = userRepository.findByUsername(userDetails.username)
            ?: return "redirect:/dashboard?error=user_not_found"

        if (user.mfaSecret == null) {
            return "redirect:/mfa/setup"
        }

        if (totpService.verifyCode(user.mfaSecret!!, code)) {
            user.mfaEnabled = true
            userRepository.save(user)
            redirectAttributes.addFlashAttribute("success", "MFA enabled successfully!")
            return "redirect:/dashboard"
        } else {
            redirectAttributes.addFlashAttribute("error", "Invalid verification code. Please try again.")
            return "redirect:/mfa/setup"
        }
    }

    @GetMapping("/verify")
    fun verifyMfa(model: Model): String {
        return "mfa-verification"
    }

    @PostMapping("/verify")
    fun verifyMfaCode(
        @AuthenticationPrincipal userDetails: UserDetails,
        @RequestParam code: String,
        redirectAttributes: RedirectAttributes
    ): String {
        val user = userRepository.findByUsername(userDetails.username)
            ?: return "redirect:/login?error=user_not_found"

        if (!user.mfaEnabled || user.mfaSecret == null) {
            return "redirect:/dashboard"
        }

        if (totpService.verifyCode(user.mfaSecret!!, code)) {
            // MFA verification successful - set a session attribute
            redirectAttributes.addFlashAttribute("success", "MFA verification successful!")
            return "redirect:/dashboard"
        } else {
            redirectAttributes.addFlashAttribute("error", "Invalid verification code. Please try again.")
            return "redirect:/mfa/verify"
        }
    }

    @PostMapping("/disable")
    fun disableMfa(
        @AuthenticationPrincipal userDetails: UserDetails,
        @RequestParam code: String,
        redirectAttributes: RedirectAttributes
    ): String {
        val user = userRepository.findByUsername(userDetails.username)
            ?: return "redirect:/dashboard?error=user_not_found"

        if (!user.mfaEnabled || user.mfaSecret == null) {
            return "redirect:/dashboard?info=mfa_not_enabled"
        }

        if (totpService.verifyCode(user.mfaSecret!!, code)) {
            user.mfaEnabled = false
            user.mfaSecret = null
            userRepository.save(user)
            redirectAttributes.addFlashAttribute("success", "MFA disabled successfully!")
        } else {
            redirectAttributes.addFlashAttribute("error", "Invalid verification code.")
        }

        return "redirect:/dashboard"
    }
}