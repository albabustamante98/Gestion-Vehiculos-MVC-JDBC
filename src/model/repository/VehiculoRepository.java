package model.repository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.domain.Vehiculo;
import model.configuration.MiConfiguracion;

/**
 * CAPA REPOSITORY (DAO)
 * Centraliza todas las consultas SQL a la base de datos.
 * Es la única clase que debe interactuar con java.sql.
 */
public class VehiculoRepository {

    // Crea y devuelve una conexión leyendo los datos del archivo properties
    private Connection getConexion() throws SQLException {
        return DriverManager.getConnection(
            MiConfiguracion.getUrl(),
            MiConfiguracion.getUser(),
            MiConfiguracion.getPassword()
        );
    }

    /**
     * Inserta un vehículo nuevo.
     * No le pasamos el 'id' en la SQL porque es AUTO_INCREMENT en MySQL.
     */
    public void insertar(Vehiculo v) {
        String sql = "INSERT INTO Vehiculo (marca, modelo, matricula, consumoHomologado) VALUES (?, ?, ?, ?)";
        try (Connection conn = getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, v.getMarca());
            ps.setString(2, v.getModelo());
            ps.setString(3, v.getMatricula());
            ps.setDouble(4, v.getConsumoHomologado());

            ps.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Error al insertar: " + e.getMessage());
        }
    }

    // Devuelve la lista completa de la tabla Vehiculo
    public List<Vehiculo> listarTodo() {
        List<Vehiculo> lista = new ArrayList<>();
        String sql = "SELECT * FROM Vehiculo";
        try (Connection conn = getConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Vehiculo v = new Vehiculo(
                    rs.getInt("id"),
                    rs.getString("marca"),
                    rs.getString("modelo"),
                    rs.getString("matricula"),
                    rs.getDouble("consumoHomologado")
                );
                lista.add(v);
            }
        } catch (SQLException e) {
            System.out.println("Error al listar: " + e.getMessage());
        }
        return lista;
    }

    /**
     * Filtra vehículos por coincidencia de texto en marca o modelo.
     * Usamos comodines '%' para que la búsqueda sea parcial.
     */
    public List<Vehiculo> buscarPorMarcaOModelo(String texto) {
        List<Vehiculo> lista = new ArrayList<>();
        String sql = "SELECT * FROM Vehiculo WHERE marca LIKE ? OR modelo LIKE ?";
        String patron = "%" + texto + "%";
        
        try (Connection conn = getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, patron);
            ps.setString(2, patron);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Vehiculo v = new Vehiculo(
                        rs.getInt("id"),
                        rs.getString("marca"),
                        rs.getString("modelo"),
                        rs.getString("matricula"),
                        rs.getDouble("consumoHomologado")
                    );
                    lista.add(v);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al buscar por marca/modelo: " + e.getMessage());
        }
        return lista;
    }

    // Busca un único vehículo usando su clave primaria (ID)
    public Vehiculo buscarPorId(int id) {
        String sql = "SELECT * FROM Vehiculo WHERE id = ?";
        try (Connection conn = getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Vehiculo(
                        rs.getInt("id"),
                        rs.getString("marca"),
                        rs.getString("modelo"),
                        rs.getString("matricula"),
                        rs.getDouble("consumoHomologado")
                    );
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al buscar por ID: " + e.getMessage());
        }
        return null; 
    }

    // Sobrescribe los datos de un registro existente basándose en su ID
    public void actualizar(Vehiculo v) {
        String sql = "UPDATE Vehiculo SET marca = ?, modelo = ?, matricula = ?, consumoHomologado = ? WHERE id = ?";
        try (Connection conn = getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, v.getMarca());
            ps.setString(2, v.getModelo());
            ps.setString(3, v.getMatricula());
            ps.setDouble(4, v.getConsumoHomologado());
            ps.setInt(5, v.getId()); 

            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                System.out.println("Aviso: No se encontró ningún vehículo con ID " + v.getId());
            }

        } catch (SQLException e) {
            System.out.println("Error al actualizar: " + e.getMessage());
        }
    }

    // Borra una fila entera de la base de datos usando su ID
    public void eliminar(int id) {
        String sql = "DELETE FROM Vehiculo WHERE id = ?";
        try (Connection conn = getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            int filas = ps.executeUpdate();

            if (filas == 0) {
                System.out.println("No se encontró ningún vehículo con ID " + id + " para eliminar.");
            }

        } catch (SQLException e) {
            System.out.println("Error al eliminar: " + e.getMessage());
        }
    }
}