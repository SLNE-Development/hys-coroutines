plugins {
    `maven-publish`
}

dependencies {
    api(project(":hys-coroutine-server:hys-coroutine-server-api"))
    compileOnly(files("${rootProject.projectDir}/libs/HytaleServer.jar"))
}