package mk.ukim.finki.mfademo

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class MfaDemoApplication

fun main(args: Array<String>) {
    runApplication<MfaDemoApplication>(*args)
}
