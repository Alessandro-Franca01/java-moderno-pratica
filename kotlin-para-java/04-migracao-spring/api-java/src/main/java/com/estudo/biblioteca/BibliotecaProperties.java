package com.estudo.biblioteca;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;

/** Configurações de negócio lidas do application.yml (prefixo "biblioteca"). */
@ConfigurationProperties("biblioteca")
public record BibliotecaProperties(int prazoDias, BigDecimal multaPorDia) {}
