// settings.gradle.kts: equivale ao <modules> de um pom.xml "pai" no Maven.
// Repare que até o build é Kotlin (Gradle Kotlin DSL): é o próprio conteúdo do módulo 03 (DSLs) em ação.
plugins {
    // Baixa o JDK 25 automaticamente se ele não estiver instalado (toolchain).
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "kotlin-para-java"

include(
    "01-fundamentos",
    "02-coroutines",
    "03-dsls-interop",
    "04-migracao-spring:api-java",
    "04-migracao-spring:api-kotlin",
    "05-webflux-coroutines",
)
