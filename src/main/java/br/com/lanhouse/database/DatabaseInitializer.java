package br.com.lanhouse.database;

import br.com.lanhouse.util.ConnectionFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.Statement;

public class DatabaseInitializer {
    public static void initialize() {
        try (Connection conn = ConnectionFactory.getConnection(); Statement st = conn.createStatement()) {
            String schema = new String(Files.readAllBytes(Paths.get("db/schema.sql")));
            st.executeUpdate(schema);
        } catch (IOException e) {
            throw new RuntimeException("Erro lendo schema.sql: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new RuntimeException("Erro inicializando DB: " + e.getMessage(), e);
        }
    }
}
