package controladores;

import dao.ClienteDAO;
import java.sql.SQLException;
import java.util.List;
import Modelo.Cliente;
import util.Procesamiento;

public class ClienteControlador {

    private final ClienteDAO dao = new ClienteDAO();

    public List<Cliente> consultar(String texto) throws Exception {
        try {
            return dao.buscar(texto);
        } catch (SQLException e) {
            throw new Exception(traducir(e));
        }
    }

    public void registrar(String identificacion, String nombre,
            String telefono, String correo) throws Exception {
        Procesamiento.verificarLibre();
        validar(identificacion, nombre, telefono, correo);
        Cliente c = crearCliente(0, identificacion, nombre, telefono, correo);
        try {
            dao.registrar(c);
        } catch (SQLException e) {
            throw new Exception(traducir(e));
        }
    }

    public void modificar(int idCliente, String identificacion, String nombre,
            String telefono, String correo) throws Exception {
        Procesamiento.verificarLibre();
        validar(identificacion, nombre, telefono, correo);
        Cliente c = crearCliente(idCliente, identificacion, nombre, telefono, correo);
        try {
            int filas = dao.modificar(c);
            if (filas == 0) {
                throw new Exception("No se modificó ningún cliente.");
            }
        } catch (SQLException e) {
            throw new Exception(traducir(e));
        }
    }

    public void eliminar(int idCliente) throws Exception {
        Procesamiento.verificarLibre();
        try {
            if (dao.tieneCuentas(idCliente)) {
                throw new Exception("No se puede eliminar: el cliente tiene cuentas asociadas.");
            }
            int filas = dao.eliminar(idCliente);
            if (filas == 0) {
                throw new Exception("No se eliminó ningún cliente.");
            }
        } catch (SQLException e) {
            throw new Exception(traducir(e));
        }
    }

    private void validar(String identificacion, String nombre,
            String telefono, String correo) throws Exception {
        if (identificacion.trim().isEmpty() || nombre.trim().isEmpty()
                || telefono.trim().isEmpty() || correo.trim().isEmpty()) {
            throw new Exception("Todos los campos son obligatorios.");
        }
        if (!correo.trim().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new Exception("El correo electrónico no tiene un formato válido.");
        }
    }

    private Cliente crearCliente(int idCliente, String identificacion, String nombre,
            String telefono, String correo) {
        Cliente c = new Cliente();
        c.setIdCliente(idCliente);
        c.setIdentificacion(identificacion.trim());
        c.setNombre(nombre.trim());
        c.setTelefono(telefono.trim());
        c.setCorreo(correo.trim());
        return c;
    }

    private String traducir(SQLException e) {
        if (e.getErrorCode() == 1062) {
            return "Ya existe un cliente con esa identificación.";
        }
        return "Error en la base de datos: " + e.getMessage();
    }
}
