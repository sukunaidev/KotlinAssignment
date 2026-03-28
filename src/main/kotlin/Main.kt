package org.example

import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.call
import io.ktor.server.application.install
import io.ktor.server.engine.embeddedServer
import io.ktor.server.http.content.staticResources
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.response.respond
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.routing
import kotlinx.serialization.Serializable

@Serializable
data class Stock(val symbol: String, val price: Double)

fun main() {
    embeddedServer(Netty, port = 8080, module = Application::lehmanModule)
        .start(wait = true)
}

fun Application.lehmanModule() {
    install(ContentNegotiation) {
        json()
    }

    val grades = mapOf(
        "123" to 95,
        "456" to 82,
    )

    routing {
        get("/") {
            call.respondText("Server is online at Lehman College.")
        }

        get("/greet/{name}") {
            val name = call.parameters["name"] ?: "Student"
            call.respondText("Hello, $name! Welcome to CMP 269.")
        }

        get("/grade/{studentId}") {
            val studentId = call.parameters["studentId"]
            val grade = studentId?.let { grades[it] }

            if (grade == null) {
                call.respondText("Student not found", status = HttpStatusCode.NotFound)
            } else {
                call.respondText("Student $studentId has grade $grade.")
            }
        }

        staticResources("/static", "static")

        get("/api/stock/{symbol}") {
            val symbol = call.parameters["symbol"]?.uppercase() ?: "AAPL"
            call.respond(Stock(symbol = symbol, price = 150.25))
        }
    }
}
