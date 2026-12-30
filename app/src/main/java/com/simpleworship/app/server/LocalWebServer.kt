package com.simpleworship.app.server

import android.content.Context
import android.net.Uri
import com.google.gson.Gson
import com.simpleworship.app.data.model.LivePresentationState
import com.simpleworship.app.data.model.MediaCategory
import com.simpleworship.app.data.model.SongVisualStyle
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.ApplicationCall
import io.ktor.server.application.call
import io.ktor.server.application.install
import io.ktor.server.cio.CIO
import io.ktor.server.engine.ApplicationEngine
import io.ktor.server.engine.embeddedServer
import io.ktor.server.response.header
import io.ktor.server.response.respond
import io.ktor.server.response.respondBytesWriter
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
import java.io.File
import java.io.FileInputStream
import java.io.InputStream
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
    val isAlertActive: Boolean,
    val activeMediaUri: String = "builtin://sunset_hands",
    val activeMediaType: String = "BUILT_IN_GRADIENT",
    val mediaRevision: Long = 0L,
    val backgroundDimmer: Float = 0.35f,
    val textColorHex: String = "#FFFFFF",
    val visualStyle: SongVisualStyle = SongVisualStyle()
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

    @Volatile
    private var latestMediaUri: String = "builtin://sunset_hands"

    @Volatile
    private var latestMediaType: MediaCategory = MediaCategory.BUILT_IN_GRADIENT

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
                        get("/media") {
                            serveActiveMedia(call)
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
        latestMediaUri = state.activeMediaUri
        latestMediaType = state.activeMediaType

        val rgb = (state.displaySettings.textColorHex and 0xFFFFFFL)
        val hexColor = String.format("#%06X", rgb)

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
            isAlertActive = state.isAlertActive,
            activeMediaUri = state.activeMediaUri,
            activeMediaType = state.activeMediaType.name,
            mediaRevision = state.mediaRevision,
            backgroundDimmer = state.displaySettings.backgroundDimmer,
            textColorHex = hexColor,
            visualStyle = state.visualStyle
        )
        val json = gson.toJson(payload)
        latestJson = json
        stateBroadcast.tryEmit(json)
    }

    private suspend fun serveActiveMedia(call: ApplicationCall) {
        val rawUri = latestMediaUri
        if (rawUri.startsWith("builtin://") || rawUri.isBlank()) {
            call.respond(HttpStatusCode.NotFound)
            return
        }

        val parsed = runCatching { Uri.parse(rawUri) }.getOrNull()
        if (parsed == null) {
            call.respond(HttpStatusCode.NotFound)
            return
        }

        val mime = context.contentResolver.getType(parsed)
            ?: if (latestMediaType == MediaCategory.VIDEO) "video/mp4" else "image/jpeg"
        val contentType = runCatching { ContentType.parse(mime) }
            .getOrDefault(ContentType.Application.OctetStream)

        val afd = runCatching {
            context.contentResolver.openAssetFileDescriptor(parsed, "r")
        }.getOrNull()

        val totalLength = afd?.length ?: -1L
        val rangeHeader = call.request.headers[HttpHeaders.Range]

        if (afd != null && totalLength > 0L && rangeHeader != null && rangeHeader.startsWith("bytes=")) {
            val rangeSpec = rangeHeader.removePrefix("bytes=").substringBefore(",")
            val startStr = rangeSpec.substringBefore("-")
            val endStr = rangeSpec.substringAfter("-", "")
            val start = startStr.toLongOrNull() ?: 0L
            val end = (endStr.toLongOrNull() ?: (totalLength - 1L)).coerceAtMost(totalLength - 1L)
            val length = (end - start + 1L).coerceAtLeast(0L)

            call.response.header(HttpHeaders.AcceptRanges, "bytes")
            call.response.header(HttpHeaders.ContentRange, "bytes $start-$end/$totalLength")
            call.response.header(HttpHeaders.ContentLength, length.toString())
            call.response.header(HttpHeaders.CacheControl, "no-store")

            call.respondBytesWriter(
                contentType = contentType,
                status = HttpStatusCode.PartialContent
            ) {
                afd.use { descriptor ->
                    FileInputStream(descriptor.fileDescriptor).use { fis ->
                        if (descriptor.startOffset > 0L) fis.skip(descriptor.startOffset)
                        if (start > 0L) fis.skip(start)
                        val buffer = ByteArray(16 * 1024)
                        var remaining = length
                        while (remaining > 0L) {
                            val toRead = minOf(buffer.size.toLong(), remaining).toInt()
                            val read = fis.read(buffer, 0, toRead)
                            if (read <= 0) break
                            writeFully(buffer, 0, read)
                            remaining -= read
                        }
                    }
                }
            }
            return
        }

        val inputStream: InputStream? = if (afd != null) {
            afd.createInputStream()
        } else {
            runCatching {
                if (rawUri.startsWith("file://")) File(parsed.path.orEmpty()).inputStream()
                else context.contentResolver.openInputStream(parsed)
            }.getOrNull()
        }

        if (inputStream == null) {
            call.respond(HttpStatusCode.NotFound)
            return
        }

        call.response.header(HttpHeaders.AcceptRanges, "bytes")
        call.response.header(HttpHeaders.CacheControl, "no-store")
        if (totalLength > 0L) {
            call.response.header(HttpHeaders.ContentLength, totalLength.toString())
        }

        call.respondBytesWriter(contentType = contentType, status = HttpStatusCode.OK) {
            inputStream.use { stream ->
                val buffer = ByteArray(16 * 1024)
                while (true) {
                    val read = stream.read(buffer)
                    if (read <= 0) break
                    writeFully(buffer, 0, read)
                }
            }
        }
    }
}