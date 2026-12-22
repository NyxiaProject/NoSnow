package nyxiaproject.nosnow.server;

import nyxiaproject.nosnow.Global;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public final class JarResourceReader {
    private JarResourceReader() {
    }

    public static String readUtf8(String resourcePath) {
        String normalized = resourcePath.startsWith("/") ? resourcePath.substring(1) : resourcePath;

        InputStream stream = openStream(normalized);
        if (stream == null) {
            Global.error("Arquivo não encontrado dentro do JAR: " + normalized);
            return null;
        }

        try (InputStream in = stream) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            Global.error("Falha ao ler recurso do JAR (" + normalized + "): " + e.getMessage());
            return null;
        }
    }

    private static InputStream openStream(String normalized) {
        ClassLoader contextCl = Thread.currentThread().getContextClassLoader();
        if (contextCl != null) {
            InputStream s = contextCl.getResourceAsStream(normalized);
            if (s != null) return s;
        }

        ClassLoader classCl = JarResourceReader.class.getClassLoader();
        if (classCl != null) {
            InputStream s = classCl.getResourceAsStream(normalized);
            if (s != null) return s;
        }

        return JarResourceReader.class.getResourceAsStream("/" + normalized);
    }
}