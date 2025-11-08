package mk.ukim.finki.builtinmfa

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class BuiltinMfaApplication

fun main(args: Array<String>) {
    runApplication<BuiltinMfaApplication>(*args)
}
