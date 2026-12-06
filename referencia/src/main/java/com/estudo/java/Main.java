package com.estudo.java;

import com.estudo.java.java08.Java8;
import com.estudo.java.java11.Java9a11;
import com.estudo.java.java17.Java12a17;
import com.estudo.java.java21.Java18a21;
import com.estudo.java.java22.Java22;

/** Roda todas as demos em ordem: mvn -q compile exec:java */
public class Main {
    public static void main(String[] args) throws Throwable {
        secao("Java 8");        Java8.main(args);
        secao("Java 9 a 11");   Java9a11.main(args);
        secao("Java 12 a 17");  Java12a17.main(args);
        secao("Java 18 a 21");  Java18a21.main(args);
        secao("Java 22");       Java22.main(args);
    }

    private static void secao(String titulo) {
        System.out.println("\n===== " + titulo + " =====");
    }
}
