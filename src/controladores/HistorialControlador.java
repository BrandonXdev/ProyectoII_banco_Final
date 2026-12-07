package controladores;

import dao.HistorialDAO;
import java.sql.SQLException;
import java.util.List;
import Modelo.Movimiento;

public class HistorialControlador {

    private final HistorialDAO dao = new HistorialDAO();

    public List<Movimiento> consultar(String filtroCuenta) throws Exception {
        try {
            return dao.consultar(filtroCuenta.trim());
        } catch (SQLException e) {
            throw new Exception("Error en la base de datos: " + e.getMessage());
        }
    }
}
