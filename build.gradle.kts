plugins {
    id("com.android.application") version "9.5.3" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.21" apply false
    id("com.google.gms.google-services") version "4.6.0" apply false
}

tasks.register<Exec>("buildBackend") {
    description = "Builds the Spring Boot backend using Maven"
    workingDir = file("backend")
    commandLine = if (System.getProperty("os.name").lowercase().contains("windows")) {
        listOf("cmd", "/c", "mvn", "clean", "package")
    } else {
        listOf("mvn", "clean", "package")
    }
}

tasks.register<Exec>("startBackend") {
    description = "Runs the Spring Boot backend using Maven"
    workingDir = file("backend")
    commandLine = if (System.getProperty("os.name").lowercase().contains("windows")) {
        listOf("cmd", "/c", "mvn", "spring-boot:run")
    } else {
        listOf("mvn", "spring-boot:run")
    }
}
