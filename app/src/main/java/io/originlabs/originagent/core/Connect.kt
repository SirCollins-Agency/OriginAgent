package io.originlabs.originagent.core

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

/**
 * Ring 2 connection surfaces: MCP, UTCP and named extension endpoints.
 *
 * The app does not pretend to have a hosted integration marketplace. What it
 * does have is a real registry and a reachability probe: add an endpoint, run
 * the probe, see exactly what answered. Secrets are not stored here; the
 * optional auth header is kept in local preferences only.
 */

data class McpServer(
    val id: String,
    val name: String,
    val endpoint: String,
    val protocol: String = "MCP",
    val authHeader: String = "",
    val enabled: Boolean = true,
    val status: String = "Unprobed",
    val lastChecked: Long = 0L,
) {
    fun toJson(): JSONObject = JSONObject()
        .put("id", id)
        .put("name", name)
        .put("endpoint", endpoint)
        .put("protocol", protocol)
        .put("authHeader", authHeader)
        .put("enabled", enabled)
        .put("status", status)
        .put("lastChecked", lastChecked)

    companion object {
        fun new(
            name: String,
            endpoint: String,
            protocol: String = "MCP",
            authHeader: String = "",
        ): McpServer = McpServer(
            id = UUID.randomUUID().toString(),
            name = name.trim().ifBlank { "Integration" },
            endpoint = endpoint.trim().trimEnd('/'),
            protocol = protocol,
            authHeader = authHeader,
        )

        fun fromJson(json: JSONObject): McpServer = McpServer(
            id = json.optString("id").ifBlank { UUID.randomUUID().toString() },
            name = json.optString("name").ifBlank { "Integration" },
            endpoint = json.optString("endpoint"),
            protocol = json.optString("protocol", "MCP"),
            authHeader = json.optString("authHeader"),
            enabled = json.optBoolean("enabled", true),
            status = json.optString("status", "Unprobed"),
            lastChecked = json.optLong("lastChecked", 0L),
        )
    }
}

class ConnectRepository(context: Context) {
    private val prefs = context.getSharedPreferences("origin_connect", Context.MODE_PRIVATE)

    fun servers(): List<McpServer> {
        val raw = prefs.getString(KEY_SERVERS, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (index in 0 until array.length()) {
                    array.optJSONObject(index)?.let { add(McpServer.fromJson(it)) }
                }
            }
        }.getOrDefault(emptyList())
    }

    fun save(servers: List<McpServer>) {
        val array = JSONArray()
        servers.forEach { array.put(it.toJson()) }
        prefs.edit().putString(KEY_SERVERS, array.toString()).apply()
    }

    fun upsert(server: McpServer): List<McpServer> {
        val next = servers().filterNot { it.id == server.id } + server
        save(next)
        return next
    }

    fun remove(id: String): List<McpServer> {
        val next = servers().filterNot { it.id == id }
        save(next)
        return next
    }

    companion object {
        private const val KEY_SERVERS = "servers"
    }
}

data class ProbeResult(
    val reachable: Boolean,
    val detail: String,
    val latencyMs: Long = 0L,
)

/**
 * Real probes, not simulations.
 *
 * MCP uses a JSON-RPC 2.0 `initialize` request over HTTP. UTCP points at a
 * manual or tool document and is checked with a plain GET. Both are short
 * timeouts so an unreachable endpoint never stalls the interface.
 */
object EndpointProbe {

    private const val MCP_PROTOCOL_VERSION = "2025-03-26"

    suspend fun probe(server: McpServer): ProbeResult = withContext(Dispatchers.IO) {
        when (server.protocol.uppercase()) {
            "UTCP" -> probeGet(server)
            else -> probeMcp(server)
        }
    }

    private fun probeMcp(server: McpServer): ProbeResult {
        val started = System.currentTimeMillis()
        return runCatching {
            val connection = open(server, "POST")
            connection.doOutput = true
            connection.setRequestProperty("Content-Type", "application/json")
            connection.setRequestProperty("Accept", "application/json, text/event-stream")
            val payload = JSONObject()
                .put("jsonrpc", "2.0")
                .put("id", 1)
                .put(
                    "method",
                    "initialize",
                )
                .put(
                    "params",
                    JSONObject()
                        .put("protocolVersion", MCP_PROTOCOL_VERSION)
                        .put("capabilities", JSONObject())
                        .put(
                            "clientInfo",
                            JSONObject()
                                .put("name", "Origin Agent")
                                .put("version", AppwriteConfig.APP_VERSION),
                        ),
                )
            connection.outputStream.use { it.write(payload.toString().toByteArray()) }
            val code = connection.responseCode
            val body = readBody(connection)
            connection.disconnect()
            val latency = System.currentTimeMillis() - started
            if (code !in 200..299) {
                return ProbeResult(false, "MCP endpoint answered HTTP $code.", latency)
            }
            val json = extractJson(body)
            val name = json?.optJSONObject("result")?.optJSONObject("serverInfo")?.optString("name")
            val version = json?.optJSONObject("result")?.optString("protocolVersion")
            ProbeResult(
                reachable = true,
                detail = when {
                    !name.isNullOrBlank() && !version.isNullOrBlank() ->
                        "$name · MCP $version · ${latency}ms"
                    !name.isNullOrBlank() -> "$name answered · ${latency}ms"
                    else -> "MCP endpoint answered · ${latency}ms"
                },
                latencyMs = latency,
            )
        }.getOrElse { error ->
            ProbeResult(false, error.message ?: "Endpoint unreachable.")
        }
    }

    private fun probeGet(server: McpServer): ProbeResult {
        val started = System.currentTimeMillis()
        return runCatching {
            val connection = open(server, "GET")
            val code = connection.responseCode
            connection.disconnect()
            val latency = System.currentTimeMillis() - started
            if (code in 200..299) {
                ProbeResult(true, "UTCP manual reachable · ${latency}ms", latency)
            } else {
                ProbeResult(false, "UTCP manual answered HTTP $code.", latency)
            }
        }.getOrElse { error ->
            ProbeResult(false, error.message ?: "Endpoint unreachable.")
        }
    }

    private fun open(server: McpServer, method: String): HttpURLConnection {
        val connection = URL(server.endpoint).openConnection() as HttpURLConnection
        connection.requestMethod = method
        connection.connectTimeout = 2500
        connection.readTimeout = 6000
        if (server.authHeader.isNotBlank()) {
            connection.setRequestProperty("Authorization", server.authHeader)
        }
        return connection
    }

    private fun readBody(connection: HttpURLConnection): String = runCatching {
        val stream = if (connection.responseCode in 200..299) {
            connection.inputStream
        } else {
            connection.errorStream
        }
        stream?.bufferedReader()?.use { it.readText() }.orEmpty()
    }.getOrDefault("")

    /** Streamable HTTP may return SSE; take the last JSON data frame. */
    private fun extractJson(body: String): JSONObject? {
        if (body.isBlank()) return null
        runCatching { return JSONObject(body) }
        val frames = body.lineSequence()
            .filter { it.startsWith("data:") }
            .map { it.removePrefix("data:").trim() }
            .filter { it.startsWith("{") }
            .toList()
        for (frame in frames.asReversed()) {
            runCatching { return JSONObject(frame) }
        }
        return null
    }
}
