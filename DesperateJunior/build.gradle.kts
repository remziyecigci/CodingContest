plugins {
    application
    java
    id("org.openjfx.javafxplugin") version "0.1.0"
}
repositories {
    mavenCentral()
}
java {
    toolchain { languageVersion.set(JavaLanguageVersion.of(17)) }
}
dependencies {
    implementation("com.github.almasb:fxgl:17.3")
}
javafx {
    version = "17.0.9"
    modules = listOf("javafx.controls", "javafx.media")
}
application {
    mainClass.set("com.desperatejunior.app.DesperateJuniorApp")
}
tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}