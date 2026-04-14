import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAO {
    private Connection connection;

    public ClienteDAO(Connection connection) {
        this.connection = connection;
    }

    // --- OPERACIONES BÁSICAS ---

    public void insertar(Cliente c) throws SQLException {
        String sql = "INSERT INTO clientes (nombre, email, telefono, edad, dinero_gastado, productos_comprados) VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, c.getNombre());
            ps.setString(2, c.getEmail());
            ps.setString(3, c.getTelefono());
            ps.setInt(4, c.getEdad());
            ps.setDouble(5, c.getDineroGastado());
            ps.setInt(6, c.getProductosComprados());
            ps.executeUpdate();
        }
    }

    public void actualizar(Cliente c) throws SQLException {
        String sql = "UPDATE clientes SET nombre=?, email=?, telefono=?, edad=?, dinero_gastado=?, productos_comprados=? WHERE id=?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, c.getNombre());
            ps.setString(2, c.getEmail());
            ps.setString(3, c.getTelefono());
            ps.setInt(4, c.getEdad());
            ps.setDouble(5, c.getDineroGastado());
            ps.setInt(6, c.getProductosComprados());
            ps.setInt(7, c.getId());
            ps.executeUpdate();
        }
    }

    public void borrar(int id) throws SQLException {
        String sql = "DELETE FROM clientes WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public Cliente obtenerPorId(int id) throws SQLException {
        String sql = "SELECT * FROM clientes WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapping(rs);
        }
        return null;
    }

    // --- CONSULTAS ESPECÍFICAS ---

    public List<Cliente> obtenerTodos() throws SQLException {
        return listaDesdeSQL("SELECT * FROM clientes");
    }

    public List<Cliente> obtenerMayoresDe30() throws SQLException {
        return listaDesdeSQL("SELECT * FROM clientes WHERE edad > 30");
    }

    public List<Cliente> obtenerGastoSuperiorA500() throws SQLException {
        return listaDesdeSQL("SELECT * FROM clientes WHERE dinero_gastado > 500");
    }

    public List<Cliente> obtenerOrdenadosPorGastoDesc() throws SQLException {
        return listaDesdeSQL("SELECT * FROM clientes ORDER BY dinero_gastado DESC");
    }

    public List<Cliente> obtenerTop3Compradores() throws SQLException {
        return listaDesdeSQL("SELECT * FROM clientes ORDER BY productos_comprados DESC LIMIT 3");
    }

    public double sumaTotalGastada() throws SQLException {
        String sql = "SELECT SUM(dinero_gastado) FROM clientes";
        try (Statement st = connection.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getDouble(1) : 0;
        }
    }

    public double mediaProductosComprados() throws SQLException {
        String sql = "SELECT AVG(productos_comprados) FROM clientes";
        try (Statement st = connection.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getDouble(1) : 0;
        }
    }

    public double mediaGastoFiltroEspecial() throws SQLException {
        String sql = "SELECT AVG(dinero_gastado) FROM clientes WHERE edad > 25 AND productos_comprados > 3";
        try (Statement st = connection.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getDouble(1) : 0;
        }
    }

    public int contarGastoMayor100() throws SQLException {
        String sql = "SELECT COUNT(*) FROM clientes WHERE dinero_gastado > 100";
        try (Statement st = connection.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public int contarEdadEntre30y50() throws SQLException {
        String sql = "SELECT COUNT(*) FROM clientes WHERE edad BETWEEN 30 AND 50";
        try (Statement st = connection.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public List<Cliente> obtenerGasto200OrdenadoProductosAsc() throws SQLException {
        return listaDesdeSQL("SELECT * FROM clientes WHERE dinero_gastado > 200 ORDER BY productos_comprados ASC");
    }

    public Cliente obtenerMasJovenGasto400() throws SQLException {
        String sql = "SELECT * FROM clientes WHERE dinero_gastado > 400 ORDER BY edad ASC LIMIT 1";
        try (Statement st = connection.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return mapping(rs);
        }
        return null;
    }

    // Métodos auxiliares para evitar repetir código
    private Cliente mapping(ResultSet rs) throws SQLException {
        return new Cliente(
                rs.getInt("id"), rs.getString("nombre"), rs.getString("email"),
                rs.getString("telefono"), rs.getInt("edad"),
                rs.getDouble("dinero_gastado"), rs.getInt("productos_comprados")
        );
    }

    private List<Cliente> listaDesdeSQL(String sql) throws SQLException {
        List<Cliente> lista = new ArrayList<>();
        try (Statement st = connection.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) lista.add(mapping(rs));
        }
        return lista;
    }
}