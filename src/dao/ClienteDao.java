package dao;

import conexiones.Conexion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import Modelo.Cliente;

public class ClienteDAO {

    public int registrar(Cliente c) throws SQLException {
        String sql = "INSERT INTO clientes (identificacion, nombre, telefono, correo) "
                + "VALUES (?, ?, ?, ?)";
        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getIdentificacion());
            ps.setString(2, c.getNombre());
            ps.setString(3, c.getTelefono());
            ps.setString(4, c.getCorreo());
            return ps.executeUpdate();
        }
    }

    public List<Cliente> buscar(String texto) throws SQLException {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT id_cliente, identificacion, nombre, telefono, correo "
                + "FROM clientes "
                + "WHERE identificacion LIKE ? OR nombre LIKE ? "
                + "ORDER BY id_cliente";
        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + texto + "%");
            ps.setString(2, "%" + texto + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Cliente c = new Cliente();
                    c.setIdCliente(rs.getInt("id_cliente"));
                    c.setIdentificacion(rs.getString("identificacion"));
                    c.setNombre(rs.getString("nombre"));
                    c.setTelefono(rs.getString("telefono"));
                    c.setCorreo(rs.getString("correo"));
                    lista.add(c);
                }
            }
        }
        return lista;
    }

    public int modificar(Cliente c) throws SQLException {
        String sql = "UPDATE clientes SET identificacion = ?, nombre = ?, "
                + "telefono = ?, correo = ? WHERE id_cliente = ?";
        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getIdentificacion());
            ps.setString(2, c.getNombre());
            ps.setString(3, c.getTelefono());
            ps.setString(4, c.getCorreo());
            ps.setInt(5, c.getIdCliente());
            return ps.executeUpdate();
        }
    }

    public boolean tieneCuentas(int idCliente) throws SQLException {
        String sql = "SELECT COUNT(*) FROM cuentas WHERE id_cliente = ?";
        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCliente);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    public int eliminar(int idCliente) throws SQLException {
        String sql = "DELETE FROM clientes WHERE id_cliente = ?";
        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCliente);
            return ps.executeUpdate();
        }
    }
        public List<Cliente> buscarPorIdentificacion(String texto) throws SQLException {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT id_cliente, identificacion, nombre, telefono, correo "
                + "FROM clientes WHERE identificacion LIKE ? "
                + "ORDER BY identificacion LIMIT 20";
        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, texto + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Cliente c = new Cliente();
                    c.setIdCliente(rs.getInt("id_cliente"));
                    c.setIdentificacion(rs.getString("identificacion"));
                    c.setNombre(rs.getString("nombre"));
                    c.setTelefono(rs.getString("telefono"));
                    c.setCorreo(rs.getString("correo"));
                    lista.add(c);
                }
            }
        }
        return lista;
    }
}   
