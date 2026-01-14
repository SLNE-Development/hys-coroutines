plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "0.8.0"
}

rootProject.name = "hys-coroutines"

include("hys-coroutine-server:hys-coroutine-server-api")
include("hys-coroutine-server:hys-coroutine-server-core")