plugins {
    kotlin("jvm") version "2.2.21"
    application
}

group = "com.tevnei.ledger"
version = "0.1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    implementation("com.github.ajalt.clikt:clikt:5.0.3")
    implementation("com.google.code.gson:gson:2.11.0")
}

kotlin {
    jvmToolchain(21)
}

application {
    mainClass.set("com.tevnei.ledger.MainKt")
}

tasks.test {
    useJUnitPlatform()
}