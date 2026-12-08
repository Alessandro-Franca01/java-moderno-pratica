// Módulo puro Kotlin (sem Spring). Equivalente Maven: kotlin-maven-plugin + kotlin-stdlib.
plugins {
    kotlin("jvm")
}

kotlin {
    jvmToolchain(25) // compila e testa com JDK 25 (como <maven.compiler.release>25)
}

dependencies {
    testImplementation(kotlin("test")) // kotlin.test sobre JUnit Jupiter: assertEquals, assertFailsWith...
    testImplementation(platform("org.junit:junit-bom:6.1.3"))
    testImplementation("org.junit.jupiter:junit-jupiter-params")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

// ---------------------------------------------------------------------------
// Exercícios: o código com TODO() fica em src/exercicios/kotlin.
//   ./gradlew :01-fundamentos:exercicios              -> roda os testes dos exercícios (falham até você resolver)
//   ./gradlew :01-fundamentos:exercicios -Psolucoes   -> usa o gabarito (solucoes/kotlin), tudo verde
// ---------------------------------------------------------------------------
val usarSolucoes = providers.gradleProperty("solucoes").isPresent
sourceSets.main {
    kotlin.srcDir(if (usarSolucoes) "solucoes/kotlin" else "src/exercicios/kotlin")
}

tasks.register<Test>("exercicios") {
    description = "Roda só os testes marcados com @Tag(\"exercicio\")"
    group = "verification"
    testClassesDirs = sourceSets.test.get().output.classesDirs
    classpath = sourceSets.test.get().runtimeClasspath
    useJUnitPlatform { includeTags("exercicio") }
}
