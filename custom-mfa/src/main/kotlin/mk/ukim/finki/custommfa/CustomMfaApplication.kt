package mk.ukim.finki.custommfa

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class CustomMfaApplication

fun main(args: Array<String>) {
    runApplication<CustomMfaApplication>(*args)
}
