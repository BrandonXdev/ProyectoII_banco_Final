package controladores;

import dao.ClienteDAO;
import dao.CuentaDAO;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import Modelo.Cliente;
import Modelo.Cuenta;
import util.Procesamiento;

public class CuentaControlador {

    private final CuentaDAO cuentaDAO = new CuentaDAO();
    private final ClienteDAO clienteDAO = new ClienteDAO();

    public List<Cliente> buscarClientes(String texto) throws Exception {
        try {
            return clienteDAO.buscarPorIdentificacion(texto.trim());
        } catch (SQLException e) {
            throw new Exception(traducir(e));
        }
    }

    public List<Cuenta> consultar(Cliente cliente) throws Exception {
        try {
            if (cliente == null) {
                return cuentaDAO.listarTodas();
            }
            return cuentaDAO.listarPorCliente(cliente.getIdCliente());
        } catch (SQLException e) {
            throw new Exception(traducir(e));
        }
    }

    public int crear(Cliente cliente) throws Exception {
        Procesamiento.verificarLibre();
        if (cliente == null) {
            throw new Exception("Seleccione un cliente para crear la cuenta.");
        }
        try {
            return cuentaDAO.crear(cliente.getIdCliente());
        } catch (SQLException e) {
            throw new Exception(traducir(e));
        }
    }

    public void cerrar(Cuenta cuenta) throws Exception {
        Procesamiento.verificarLibre();
        if (cuenta == null) {
            throw new Exception("Seleccione una cuenta de la tabla.");
        }
        if ("CERRADA".equals(cuenta.getEstado())) {
            throw new Exception("La cuenta ya está cerrada.");
        }
        if (cuenta.getSaldo().compareTo(BigDecimal.ZERO) != 0) {
            throw new Exception("No se puede cerrar una cuenta con saldo.");
        }
        try {
            int filas = cuentaDAO.cerrar(cuenta.getIdCuenta());
            if (filas == 0) {
                throw new Exception("No se pudo cerrar la cuenta. Revise su estado y su saldo.");
            }
        } catch (SQLException e) {
            throw new Exception(traducir(e));
        }
    }

    private String traducir(SQLException e) {
        return "Error en la base de datos: " + e.getMessage();
    }
}
