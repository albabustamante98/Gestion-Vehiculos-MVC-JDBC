package model.configuration;

import java.io.FileInputStream;
import java.util.Properties;

public class MiConfiguracion {
    private static Properties props = new Properties();

    // Este bloque 'static' se ejecuta solo una vez al empezar
    static {
        try {
            // Le decimos que abra el archivo que creamos antes
            FileInputStream fis = new FileInputStream("config.properties");
            props.load(fis);
        } catch (Exception e) {
            System.out.println("Error leyendo el archivo de configuración: " + e.getMessage());
        }
    }

    // Métodos para que el resto del programa nos pida los datos
    public static String getUrl() {
        return props.getProperty("url");
    }

    public static String getUser() {
        return props.getProperty("user");
    }

    public static String getPassword() {
        return props.getProperty("password");
    }
    
    public static String getUi() {
        return props.getProperty("ui");
    }
}