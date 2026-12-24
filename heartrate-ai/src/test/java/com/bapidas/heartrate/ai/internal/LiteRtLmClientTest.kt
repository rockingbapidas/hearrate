package com.bapidas.heartrate.ai.internal

import com.bapidas.heartrate.ai.api.AiAvailability
import com.bapidas.heartrate.ai.api.AiModelDownloadState
import com.bapidas.heartrate.ai.api.LocalSlmConfig
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.net.ServerSocket
import kotlin.concurrent.thread

class LiteRtLmClientTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun `checkAvailability returns Unavailable when model missing and no url`() = runTest {
        val modelPath = File(tempFolder.root, "missing.litertlm").absolutePath
        val client = LiteRtLmClient(LocalSlmConfig(modelPath = modelPath))

        assertEquals(AiAvailability.Unavailable, client.checkAvailability())
    }

    @Test
    fun `checkAvailability returns Downloadable when model missing and url configured`() = runTest {
        val modelPath = File(tempFolder.root, "missing.litertlm").absolutePath
        val client = LiteRtLmClient(
            LocalSlmConfig(
                modelPath = modelPath,
                modelDownloadUrl = "https://example.com/model.litertlm"
            )
        )

        assertEquals(AiAvailability.Downloadable, client.checkAvailability())
    }

    @Test
    fun `downloadModel streams bytes atomically and marks model Available`() = runTest {
        val payload = "mock-litertlm-model-bytes".toByteArray()
        val server = ServerSocket(0)
        val serverThread = thread {
            runCatching {
                server.accept().use { socket ->
                    val header = "HTTP/1.1 200 OK\r\nContent-Length: ${payload.size}\r\nConnection: close\r\n\r\n"
                    socket.getOutputStream().apply {
                        write(header.toByteArray())
                        write(payload)
                        flush()
                    }
                }
            }
        }

        try {
            val modelFile = File(tempFolder.root, "downloaded.litertlm")
            val client = LiteRtLmClient(
                LocalSlmConfig(
                    modelPath = modelFile.absolutePath,
                    modelDownloadUrl = "http://127.0.0.1:${server.localPort}/model.litertlm"
                )
            )

            val events = client.downloadModel().toList()

            assertTrue(events.first() is AiModelDownloadState.Started)
            assertTrue(events.any { it is AiModelDownloadState.Progress })
            assertEquals(AiModelDownloadState.Completed, events.last())
            assertTrue(modelFile.exists())
            assertEquals(String(payload), modelFile.readText())
            assertEquals(AiAvailability.Available, client.checkAvailability())
        } finally {
            server.close()
            serverThread.join(1_000)
        }
    }

    @Test
    fun `downloadModel emits Failed on HTTP error and leaves no partial file`() = runTest {
        val server = ServerSocket(0)
        val serverThread = thread {
            runCatching {
                server.accept().use { socket ->
                    val response = "HTTP/1.1 404 Not Found\r\nContent-Length: 0\r\nConnection: close\r\n\r\n"
                    socket.getOutputStream().apply {
                        write(response.toByteArray())
                        flush()
                    }
                }
            }
        }

        try {
            val modelFile = File(tempFolder.root, "failed.litertlm")
            val client = LiteRtLmClient(
                LocalSlmConfig(
                    modelPath = modelFile.absolutePath,
                    modelDownloadUrl = "http://127.0.0.1:${server.localPort}/missing.litertlm"
                )
            )

            val events = client.downloadModel().toList()

            assertTrue(events.last() is AiModelDownloadState.Failed)
            assertTrue(!modelFile.exists())
            assertTrue(!File("${modelFile.absolutePath}.tmp").exists())
        } finally {
            server.close()
            serverThread.join(1_000)
        }
    }
}
