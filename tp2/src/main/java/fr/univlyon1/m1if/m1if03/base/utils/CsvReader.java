package fr.univlyon1.m1if.m1if03.base.utils;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;

/**
 * Classe utilitaire permettant de lire un fichier CSV situé dans src/main/resources.
 */
public final class CsvReader {
    private static final ClassLoader CLASSLOADER = Thread.currentThread().getContextClassLoader();

    /**
     * Pour faire plaisir à checkstyle.
     */
    private CsvReader() {}

    public static BufferedReader readFile(String fileName) {
        InputStream is = CLASSLOADER.getResourceAsStream(fileName);
        assert is != null;
        return new BufferedReader(new InputStreamReader(is));
    }
}
