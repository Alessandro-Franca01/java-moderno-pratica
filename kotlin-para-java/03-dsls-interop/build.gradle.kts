// Módulo misto: Java (src/main/java) e Kotlin (src/main/kotlin) no MESMO módulo.
// É assim que uma migração gradual funciona: o compilador Kotlin lê os .java,
// depois o javac compila os .java enxergando as classes Kotlin já compiladas.
// Nenhuma configuração extra é necessária além do plugin kotlin("jvm").
plugins {
    kotlin("jvm")
}

kotlin {
    jvmToolchain(25)
}

dependencies {
    // JSpecify: anotações de nulidade padrão (usadas pelo Spring 7). O Kotlin as entende
    // e transforma String do Java em String ou String? de verdade.
    implementation("org.jspecify:jspecify:1.0.1")

    testImplementation(kotlin("test"))
    testImplementation(platform("org.junit:junit-bom:6.1.3"))
    testImplementation("org.junit.jupiter:junit-jupiter") // para o teste escrito em Java
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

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
