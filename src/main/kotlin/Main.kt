import com.bookshelf.koog.app.module
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty

// Thin bootstrap: keep main at top-level to match application.mainClass = "MainKt"
fun main() {
    embeddedServer(Netty, port = 8080, host = "0.0.0.0") { module() }.start(wait = true)
}