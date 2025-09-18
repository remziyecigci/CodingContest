plugins {
    id("java")
    // Apply the application plugin to add support for building a CLI application.
    application
    id("org.openjfx.javafxplugin") version "0.0.13"
}

repositories {
    mavenCentral()
}

val fxglVersion = "17.3"

javafx {
    version = "17.0.2"
    modules("javafx.controls", "javafx.fxml", "javafx.media")
}

dependencies {
    implementation("com.github.almasb:fxgl:${fxglVersion}")
}

application {
    mainClass.set("com.jobrunner.app.JobRunnerApp")
}
