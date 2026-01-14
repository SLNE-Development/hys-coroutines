plugins {
    `maven-publish`
}

dependencies {
    compileOnly(files("${rootProject.projectDir}/libs/HytaleServer.jar"))
}