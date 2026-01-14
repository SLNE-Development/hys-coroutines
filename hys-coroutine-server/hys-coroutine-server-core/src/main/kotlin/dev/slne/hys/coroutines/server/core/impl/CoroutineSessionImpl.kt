package dev.slne.hys.coroutines.server.core.impl

import com.hypixel.hytale.server.core.HytaleServer
import com.hypixel.hytale.server.core.plugin.JavaPlugin
import dev.slne.hys.coroutines.server.api.CoroutineSession
import dev.slne.hys.coroutines.server.api.HysCoroutineExceptionEvent
import dev.slne.hys.coroutines.server.core.dispatcher.ServerCoroutineDispatcher
import kotlinx.coroutines.*
import java.util.concurrent.TimeUnit
import kotlin.coroutines.CoroutineContext

internal class CoroutineSessionImpl(
    private val plugin: JavaPlugin,
) : CoroutineSession {
    override val scope: CoroutineScope

    override val dispatcher: CoroutineContext by lazy {
        ServerCoroutineDispatcher(plugin)
    }

    init {
        val exceptionHandler = CoroutineExceptionHandler { _, exception ->
            val hysCoroutineExceptionEvent = HysCoroutineExceptionEvent(plugin, exception)

            if (plugin.isEnabled) {
                HytaleServer.SCHEDULED_EXECUTOR.schedule({
                    HytaleServer.get().eventBus.dispatchFor(HysCoroutineExceptionEvent::class.java)
                        .dispatch(hysCoroutineExceptionEvent)

                    if (!hysCoroutineExceptionEvent.isCancelled) {
                        if (exception !is CancellationException) {
                            plugin.logger.atSevere().log(
                                "This is not an error of HysCoroutine! See sub exception for detailös.",
                                exception
                            )
                        }
                    }
                }, 0L, TimeUnit.MILLISECONDS)
            }
        }

        val rootCoroutineScope = CoroutineScope(exceptionHandler)

        scope = rootCoroutineScope + SupervisorJob() + dispatcher
    }

    fun dispose() {
        scope.coroutineContext.cancelChildren()
        scope.cancel()
    }
}