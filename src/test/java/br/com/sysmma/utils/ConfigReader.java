package br.com.sysmma.utils;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;
import br.com.sysmma.utils.ConfigReader;
public class ConfigReader {
    private static final Properties props = new Properties();

    static {
        carregar("config.properties", true);
        carregar("secrets.properties", false);
    }

    private static void carregar (String arquivo, boolean obrigatorio) {
        try (InputStream in = ConfigReader.class.getClassLoader().getResourceAsStream(arquivo)) {
            if (in == null) {
                if (obrigatorio) throw new RuntimeException(arquivo + " não encontrado");
                return;
            }
            props.load(new InputStreamReader(in, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new RuntimeException("Erro ao ler " + arquivo, e);
        }
    }

    public static String get(String key) {
        String valor = System.getProperty(key);
        if (valor == null) valor = System.getenv(key.toUpperCase().replace('.', '_'));
        if (valor == null) valor = props.getProperty(key);
        return valor;
    }

    

}