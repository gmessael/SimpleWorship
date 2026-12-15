package com.simpleworship.app.server

import android.content.Context
import com.google.gson.Gson
import com.simpleworship.app.data.model.LivePresentationState
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.server.application.call
import io.ktor.server.application.install
import io.ktor.server.cio.CIO
import io.ktor.server.engine.ApplicationEngine
import io.ktor.server.engine.embeddedServer
import io.ktor.server.response.header
import io.ktor.server.response.respondRedirect
import io.ktor.server.response.respondText
import io.ktor.server.response.respondTextWriter
import io.ktor.server.routing.get
import io.ktor.server.routing.routing
import io.ktor.server.websocket.WebSockets
import io.ktor.server.websocket.webSocket
import io.ktor.websocket.Frame
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicInteger

data class StageSyncPayload(
    val songTitle: String,
    val currentText: String,
    val nextText: String,
    val currentSlideIndex: Int,
    val totalSlides: Int,
    val isClearText: Boolean,
    val isBlackScreen: Boolean,
    val isFrozen: Boolean,
    val alertText: String,
    val isAlertActive: Boolean
)

class LocalWebServer(private val context: Context) {

    companion object {
        const val PORT = 8080
    }

    private val gson = Gson()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var engine: ApplicationEngine? = null

    private val _isRunning = MutableStateFlow(false)
    val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

    private val _serverUrl = MutableStateFlow("http://127.0.0.1:$PORT/stage")
    val serverUrl: StateFlow<String> = _serverUrl.asStateFlow()

    private val _connectedClients = MutableStateFlow(0)
    val connectedClients: StateFlow<Int> = _connectedClients.asStateFlow()

    private val clientCounter = AtomicInteger(0)

    private val stateBroadcast = MutableSharedFlow<String>(
        replay = 1,
        extraBufferCapacity = 64
    )

    @Volatile
    private var latestJson: String = gson.toJson(
        StageSyncPayload(
            songTitle = "SimpleWorship",
            currentText = "",
            nextText = "",
            currentSlideIndex = 0,
            totalSlides = 0,
            isClearText = false,
            isBlackScreen = false,
            isFrozen = false,
            alertText = "",
            isAlertActive = false
        )
    )

    fun refreshNetworkUrl(): String {
        val ip = NetworkUtils.getLocalIpAddress(context)
        val url = "http://$ip:$PORT/stage"
        _serverUrl.value = url
        return url
    }

    fun start() {
        if (_isRunning.value) return
        refreshNetworkUrl()

        scope.launch {
            runCatching {
                val server = embeddedServer(CIO, port = PORT, host = "0.0.0.0") {
                    install(WebSockets)
                    routing {
                        get("/") {
                            call.respondRedirect("/stage")
                        }
                        get("/stage") {
                            call.respondText(StageHtmlTemplate.HTML, ContentType.Text.Html)
                        }
                        get("/api/state") {
                            call.respondText(latestJson, ContentType.Application.Json)
                        }
                        get("/events") {
                            call.response.header(HttpHeaders.CacheControl, "no-cache")
                            call.response.header(HttpHeaders.Connection, "keep-alive")
                            call.respondTextWriter(contentType = ContentType.Text.EventStream) {
                                write("data: $latestJson\n\n")
                                flush()
                                stateBroadcast.collect { payload ->
                                    write("data: $payload\n\n")
                                    flush()
                                }
                            }
                        }
                        webSocket("/ws") {
                            _connectedClients.value = clientCounter.incrementAndGet()
                            try {
                                send(Frame.Text(latestJson))
                                stateBroadcast.collect { payload ->
                                    send(Frame.Text(payload))
                                }
                            } finally {
                                _connectedClients.value =
                                    clientCounter.decrementAndGet().coerceAtLeast(0)
                            }
                        }
                    }
                }
                server.start(wait = false)
                engine = server
                _isRunning.value = true
            }.onFailure {
                _isRunning.value = false
            }
        }
    }

    fun stop() {
        runCatching {
            engine?.stop(gracePeriodMillis = 200, timeoutMillis = 500)
        }
        engine = null
        clientCounter.set(0)
        _connectedClients.value = 0
        _isRunning.value = false
    }

    fun publishState(state: LivePresentationState) {
        val payload = StageSyncPayload(
            songTitle = state.currentSongTitle.ifBlank { "SimpleWorship" },
            currentText = state.currentText,
            nextText = state.nextText,
            currentSlideIndex = state.currentSlideIndex,
            totalSlides = state.slides.size,
            isClearText = state.isClearText,
            isBlackScreen = state.isBlackScreen,
            isFrozen = state.isFrozen,
            alertText = state.alertText,
            isAlertActive = state.isAlertActive
        )
        val json = gson.toJson(payload)
        latestJson = json
        stateBroadcast.tryEmit(json)
    }
}
