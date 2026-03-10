package dao;

import connection.DbConnectionFactory;
import model.Libro;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class LibroDao {

    private final DbConnectionFactory connectionFactory;

    public LibroDao(DbConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    private Libro mapRow(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String titulo = rs.getString("titulo");
        String isbn = rs.getString("isbn");
        Integer anio = (Integer) rs.getObject("anio"); // admite NULL
        boolean disponible = rs.getBoolean("disponible");
        return new Libro(id, titulo, isbn, anio, disponible);
    }

    public List<Libro> findAll() {
        String sql = "SELECT id, titulo, isbn, anio, disponible FROM libro ORDER BY id";
        try (Connection con = connectionFactory.open();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            List<Libro> libros = new ArrayList<>();
            while (rs.next()) {
                libros.add(mapRow(rs));
            }
            return libros;

        } catch (SQLException e) {
            throw new RuntimeException("Error leyendo libros", e);
        }
    }

    public Optional<Libro> findById(int id) {
        String sql = "SELECT id, titulo, isbn, anio, disponible FROM libro WHERE id = ?";
        try (Connection con = connectionFactory.open();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error buscando libro por id=" + id, e);
        }
    }

    public int insert(Libro libro) {
        String sql = "INSERT INTO libro (titulo, isbn, anio, disponible) VALUES (?,?,?,?)";
        try (Connection con = connectionFactory.open();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, libro.getTitulo());
            ps.setString(2, libro.getIsbn());
            ps.setObject(3, libro.getAnio()); // admite NULL
            ps.setBoolean(4, libro.isDisponible());

            int rows = ps.executeUpdate();
            if (rows != 1) {
                throw new SQLException("INSERT inesperado. Filas afectadas: " + rows);
            }

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("No se devolvió id generado");
                }
                int id = keys.getInt(1);
                libro.setId(id);
                return id;
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error insertando libro", e);
        }
    }

    public boolean update(Libro libro) {
        if (libro.getId() == null) {
            throw new IllegalArgumentException("No se puede UPDATE sin id. ¿Hiciste insert primero?");
        }

        String sql = "UPDATE libro SET titulo=?, isbn=?, anio=?, disponible=? WHERE id=?";
        try (Connection con = connectionFactory.open();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, libro.getTitulo());
            ps.setString(2, libro.getIsbn());
            ps.setObject(3, libro.getAnio());
            ps.setBoolean(4, libro.isDisponible());
            ps.setInt(5, libro.getId());

            int rowsAffected = ps.executeUpdate();
            System.out.println("rowsAffected (UPDATE) = " + rowsAffected);
            return rowsAffected == 1;

        } catch (SQLException e) {
            throw new RuntimeException("Error actualizando libro id=" + libro.getId(), e);
        }
    }

    public int deleteById(int id) {
        String sql = "DELETE FROM libro WHERE id=?";

        try (Connection con = connectionFactory.open();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            int rowsAffected = ps.executeUpdate();
            return rowsAffected;

        } catch (SQLException e) {
            throw new RuntimeException("Error borrando libro id=" + id, e);
        }
    }

    public List<Libro> searchByTitulo(String texto) {
        // Consulta SQL con búsqueda por patrón sobre el título.
        // Se usa LOWER(titulo) para hacer la búsqueda insensible a mayúsculas/minúsculas.
        String sql = "SELECT id, titulo, isbn, anio, disponible " +
                "FROM libro " +
                "WHERE LOWER(titulo) LIKE ?";
        // Lista donde se guardarán los resultados encontrados
        List<Libro> resultados = new ArrayList<>();

        try (Connection con = connectionFactory.open();
             PreparedStatement ps = con.prepareStatement(sql)) {

            // Se transforma el texto a minúsculas y se rodea con % para buscar coincidencias parciales.
            ps.setString(1, "%" + texto.toLowerCase() + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    // Se reutiliza mapRow para convertir cada fila en un objeto Libro
                    resultados.add(mapRow(rs));
                }
            }
            // Se devuelve la lista (puede estar vacía si no hay coincidencias)
            return resultados;

        } catch (SQLException e) {
            throw new RuntimeException("Error buscando libros por título con texto='" + texto + "'", e);
        }
    }
}




