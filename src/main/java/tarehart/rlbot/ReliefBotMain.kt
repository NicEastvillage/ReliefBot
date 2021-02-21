package tarehart.rlbot

import java.net.URI

const val DEFAULT_PORT = 22868

fun main(args: Array<String>) {
    val port = readPortFromArgs(args) ?: DEFAULT_PORT
    var matchcommsUrl: URI? = null
    if (args.size >= 3 && args[1] == "--matchcomms-url") {
        matchcommsUrl = URI(args[2])
    }
    BotHouse.start(port, matchcommsUrl)
}

fun readPortFromArgs(args: Array<String>): Int? {

    if (args.isEmpty()) {
        return null
    }
    return try {
        Integer.parseInt(args[0])
    } catch (e: NumberFormatException) {
        println("Failed to get port from arguments! Will use default.")
        null
    }
}
