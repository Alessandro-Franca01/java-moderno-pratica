// Coroutines são uma BIBLIOTECA (kotlinx.coroutines), não só sintaxe.
// A palavra-chave "suspend" é da linguagem; launch/async/Flow vêm da biblioteca.
plugins {
    kotlin("jvm")
}

kotlin {
    jvmToolchain(25)
}

dependencies {
    implementation(platform("org.jetbrains.kotlinx:kotlinx-coroutines-bom:1.11.0"))
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test") // runTest + tempo virtual
    testImplementation(kotlin("test"))
    testImplementation(platform("org.junit:junit-bom:6.1.3"))
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

// Mesmo esquema de exercícios do módulo 01.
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
