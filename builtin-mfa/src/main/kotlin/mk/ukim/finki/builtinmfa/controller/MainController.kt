package mk.ukim.finki.builtinmfa.controller

import mk.ukim.finki.builtinmfa.domain.User
import mk.ukim.finki.builtinmfa.repository.UserRepository
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.servlet.mvc.support.RedirectAttributes

@Controller
class MainController(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder
) {

    @GetMapping("/")
    fun home(): String = "index"

    @GetMapping("/login")
    fun login(): String = "login"

    @GetMapping("/register")
    fun registerForm(): String = "register"

    @PostMapping("/register")
    fun register(
        @RequestParam username: String,
        @RequestParam password: String,
        redirectAttributes: RedirectAttributes
    ): String {
        if (userRepository.findByUsername(username) != null) {
            redirectAttributes.addFlashAttribute("error", "Username already exists")
            return "redirect:/register"
        }

        val user = User(
            username = username,
            password = passwordEncoder.encode(password),
            role = "USER"
        )
        userRepository.save(user)

        redirectAttributes.addFlashAttribute("success", "Registration successful! Please login.")
        return "redirect:/login"
    }

    @GetMapping("/dashboard")
    fun dashboard(@AuthenticationPrincipal userDetails: UserDetails, model: Model): String {
        val user = userRepository.findByUsername(userDetails.username)
        model.addAttribute("user", user)
        model.addAttribute("username", userDetails.username)
        return "dashboard"
    }
}