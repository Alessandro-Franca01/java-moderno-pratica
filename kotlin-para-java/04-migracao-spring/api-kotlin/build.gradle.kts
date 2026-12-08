// DEPOIS: a mesma API migrada para Kotlin 2.5 + Spring Boot 4.2.
// Diferenças em relação ao api-java/build.gradle.kts estão marcadas com (*).
plugins {
    kotlin("jvm")                 // (*) compilador Kotlin
    kotlin("plugin.spring")       // (*) "abre" classes @Component/@Service/@Configuration/@Transactional... (Kotlin é final por padrão)
    kotlin("plugin.jpa")          // (*) construtor sem argumentos para @Entity/@Embeddable/@MappedSuperclass
    id("org.springframework.boot")
    id("io.spring.dependency-management")
}

kotlin {
    jvmToolchain(25)
    compilerOptions {
        // (*) Recomendado pelo Spring para Kotlin 2.2+: anotação no parâmetro do construtor
        // (@NotBlank val titulo) vale também para o campo, então o Bean Validation enxerga.
        freeCompilerArgs.addAll("-Xannotation-default-target=param-property")
    }
}

// (*) JPA precisa de entidades abertas (proxies lazy do Hibernate). O plugin.jpa só gera o construtor;
// este allOpen abre as classes anotadas.
allOpen {
    annotation("jakarta.persistence.Entity")
    annotation("jakarta.persistence.MappedSuperclass")
    annotation("jakarta.persistence.Embeddable")
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-starter-flyway")
    implementation("org.flywaydb:flyway-database-postgresql")
    implementation("org.jetbrains.kotlin:kotlin-reflect")          // (*) Spring usa reflexão Kotlin (parâmetros, nulidade, defaults)
    implementation("tools.jackson.module:jackson-module-kotlin")   // (*) Jackson 3 entende data class, default e nulidade
    runtimeOnly("org.postgresql:postgresql")

    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test") {
        exclude(module = "mockito-core")                          // (*) trocamos Mockito por MockK
    }
    testImplementation("org.jetbrains.kotlin:kotlin-test-junit5")  // (*) kotlin.test
    testImplementation("com.ninja-squad:springmockk:5.0.1")       // (*) @MockkBean no lugar de @MockitoBean
    testImplementation("io.mockk:mockk-jvm:1.14.13")
    testImplementation("org.springframework.boot:spring-boot-testcontainers")
    testImplementation("org.testcontainers:testcontainers-junit-jupiter")
    testImplementation("org.testcontainers:testcontainers-postgresql")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}
