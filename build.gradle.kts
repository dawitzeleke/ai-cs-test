plugins {
    kotlin("jvm") version "1.9.10"
    id("org.springframework.boot") version "3.5.6"   // update to latest
    id("io.spring.dependency-management") version "1.1.0"
    kotlin("plugin.spring") version "1.9.10"
}

group = "com.example"
version = "0.0.1-SNAPSHOT"
java.sourceCompatibility = JavaVersion.VERSION_21

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-thymeleaf")
    implementation("org.springframework.boot:spring-boot-starter-jdbc") // JdbcClient support
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.jetbrains.kotlin:kotlin-reflect")
    implementation("org.postgresql:postgresql:42.6.0")
    implementation("org.flywaydb:flyway-core")
    // HTMX is just client-side JS; include via CDN in templates
    testImplementation("org.springframework.boot:spring-boot-starter-test")
}
