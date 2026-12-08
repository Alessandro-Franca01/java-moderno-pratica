package com.estudo.biblioteca

import org.springframework.beans.factory.BeanRegistrarDsl
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.runApplication
import org.springframework.context.annotation.Import
import java.math.BigDecimal
import java.time.Clock

/*
 * JAVA:
 *   @SpringBootApplication public class BibliotecaApplication {
 *       public static void main(String[] args) { SpringApplication.run(BibliotecaApplication.class, args); }
 *       @Bean Clock clock() { return Clock.systemDefaultZone(); }
 *   }
 * KOTLIN: classe vazia (o plugin.spring a deixa "open") + main top-level com runApplication<T>.
 * O @Bean virou a DSL de registro de beans do Spring 7 (BeanRegistrarDsl), só para mostrar a novidade;
 * um @Bean dentro da classe também funcionaria igual.
 */
@SpringBootApplication
@ConfigurationPropertiesScan
@Import(BibliotecaBeans::class)
class BibliotecaApplication

fun main(args: Array<String>) {
    runApplication<BibliotecaApplication>(*args) // *args = spread do array em vararg
}

/** Spring Framework 7: registro programático de beans com DSL Kotlin (aceita if, for, profile...). */
class BibliotecaBeans : BeanRegistrarDsl({
    registerBean<Clock> { Clock.systemDefaultZone() }
})

/**
 * JAVA: public record BibliotecaProperties(int prazoDias, BigDecimal multaPorDia) {}
 * KOTLIN: data class com valores padrão (usados se o yml não tiver a chave).
 */
@ConfigurationProperties("biblioteca")
data class BibliotecaProperties(
    val prazoDias: Int = 14,
    val multaPorDia: BigDecimal = BigDecimal("2.00"),
)
