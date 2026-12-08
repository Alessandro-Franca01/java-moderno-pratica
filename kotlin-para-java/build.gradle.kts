// Versões em um só lugar (como o <properties> + <pluginManagement> do Maven).
// "apply false" = declara o plugin e a versão, mas só aplica nos módulos que pedirem.
plugins {
    kotlin("jvm") version "2.5.0" apply false
    kotlin("plugin.spring") version "2.5.0" apply false // abre classes Spring (equivale a não usar final)
    kotlin("plugin.jpa") version "2.5.0" apply false    // gera construtor sem argumentos para @Entity
    id("org.springframework.boot") version "4.2.0" apply false
    id("io.spring.dependency-management") version "1.1.7" apply false
}

allprojects {
    group = "com.estudo"
    version = "1.0.0"
}

subprojects {
    repositories { mavenCentral() }

    // Testes: JUnit 6 (Jupiter) em todos os módulos.
    tasks.withType<Test>().configureEach {
        useJUnitPlatform {
            // Os testes dos exercícios têm @Tag("exercicio") e só rodam com a task "exercicios".
            if (name == "test") excludeTags("exercicio")
        }
        testLogging { events("failed"); exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL }
    }
}
