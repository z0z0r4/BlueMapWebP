plugins {
    java
    id("com.gradleup.shadow") version "9.0.0"
}

group = "de.bluecolored.bluemap.addon"
version = "1.0.0"

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

repositories {
    mavenCentral()
    maven("https://repo.bluecolored.de/releases")
}

dependencies {
    // Provided at runtime by BlueMap-Compact (exposes LowresFormat.REGISTRY)
    compileOnly("de.bluecolored:bluemap-core:5.6")
    implementation("org.sejda.imageio:webp-imageio:0.1.6")
}

tasks.shadowJar {
    archiveBaseName.set("bluemap-webp-addon")
    archiveClassifier.set("")
}
