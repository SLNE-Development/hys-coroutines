package dev.slne.hys.coroutines.server.api

import kotlinx.coroutines.CoroutineScope
import kotlin.coroutines.CoroutineContext

interface CoroutineSession {
    val scope: CoroutineScope
    val dispatcher: CoroutineContext
}