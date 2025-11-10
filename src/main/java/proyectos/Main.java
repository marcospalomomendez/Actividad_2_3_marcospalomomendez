package proyectos;

import java.io.InputStream;
import java.sql.*;
import java.util.Properties;
import java.util.Stack;

public class Main {
    public static void main(String[] args) {
        // 1. Cargar configuración desde db.properties
        Properties props = new Properties();
        try (InputStream input = Main.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (input == null) {
                System.err.println("❌ No se encontró el archivo db.properties");
                return;
            }
            props.load(input);
        } catch (Exception e) {
            e.printStackTrace();
            return;
        }

        // 2. Obtener datos de conexión
        String url = props.getProperty("db.url");
        String user = props.getProperty("db.user");
        String password = props.getProperty("db.password");

        // 3. Probar conexión
        try (Connection con = DriverManager.getConnection(url, user, password)) {
            System.out.println("✅ Conexión establecida con éxito a la base de datos.");

            // Mostrar metadatos
            DatabaseMetaData meta = con.getMetaData();
            System.out.println("🔹 Driver: " + meta.getDriverName());
            System.out.println("🔹 Versión del driver: " + meta.getDriverVersion());
            System.out.println("🔹 Base de datos: " + meta.getDatabaseProductName());
            System.out.println("🔹 Versión BD: " + meta.getDatabaseProductVersion());
            System.out.println("🔹 Usuario conectado: " + meta.getUserName());
            System.out.println("🔹 URL de conexión: " + meta.getURL());


            String select = "SELECT * FROM proyectos";

            // 4. Insertar 3 proyectos de ejemplo
            String sentenciaInsertar = """
                INSERT INTO proyectos (nombre, presupuesto) VALUES
                    ('Digitalización', 8000.00),
                    ('Automatización de pruebas', 5000.00),
                    ('Nueva página web', 2500.00);
                """;
            Statement st = con.createStatement();
            st.executeUpdate(sentenciaInsertar);

            // 5. Consultar los proyectos
            try (Statement st1 = con.createStatement();
                 ResultSet rs = st1.executeQuery(select)) {

                System.out.println("\n=== PROYECTOS ===");
                while (rs.next()) {
                    System.out.printf("ID: %d | Nombre: %s | Presupuesto: %.2f €%n",
                            rs.getInt("id"),
                            rs.getString("nombre"),
                            rs.getDouble("presupuesto"));
                }
            }
            
            // 6. Actualizar el presupuesto de un proyecto usando PreparedStatement
            String updateSQL = "UPDATE proyectos SET presupuesto = ? WHERE id = ?";
            try (PreparedStatement ps = con.prepareStatement(updateSQL)) {
                ps.setDouble(1, 8500.00);
                ps.setInt(2, 1);
                int filas = ps.executeUpdate();
            }
            try (Statement st2 = con.createStatement();
                 ResultSet rs = st2.executeQuery(select)) {

                System.out.println("\n=== PROYECTOS ===");
                while (rs.next()) {
                    System.out.printf("ID: %d | Nombre: %s | Presupuesto: %.2f €%n",
                            rs.getInt("id"),
                            rs.getString("nombre"),
                            rs.getDouble("presupuesto"));
                }
            }
            // 6. Actualizar el presupuesto de un proyecto usando PreparedStatement
            String deleteSQL = "DELETE FROM proyectos WHERE id = ?";
            try (PreparedStatement ps = con.prepareStatement(deleteSQL)) {
                ps.setInt(1, 1);
                int filas = ps.executeUpdate();
            }
            try (Statement st3 = con.createStatement();
                 ResultSet rs = st3.executeQuery(select)) {

                System.out.println("\n=== PROYECTOS ===");
                while (rs.next()) {
                    System.out.printf("ID: %d | Nombre: %s | Presupuesto: %.2f €%n",
                            rs.getInt("id"),
                            rs.getString("nombre"),
                            rs.getDouble("presupuesto"));
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al conectar a la base de datos: " + e.getMessage());
        }
    }
}