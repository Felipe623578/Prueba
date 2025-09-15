package com.tutorial.demo.consultas;

import com.tutorial.demo.entity.Reporte;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
public class Reporte_sql {
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    // Mapper para convertir ResultSet a objeto Reporte
    private final RowMapper<Reporte> reporteRowMapper = new RowMapper<Reporte>() {
        @Override
        public Reporte mapRow(ResultSet rs, int rowNum) throws SQLException {
            Reporte reporte = new Reporte();
            reporte.setNombre(rs.getString("nombre"));
            reporte.setEdad(rs.getInt("edad"));
            reporte.setTelefono(rs.getString("telefono"));
            reporte.setContrasena(rs.getString("contrasena"));
            reporte.setEstado(rs.getString("estado"));
            reporte.setNumero_cuenta(rs.getString("numero_cuenta"));
            reporte.setTipo_cuenta(rs.getString("tipo_cuenta"));
            reporte.setSaldo_inicial(rs.getDouble("saldo_inicial"));
            reporte.setMonto(rs.getDouble("monto"));
            reporte.setTipo_movimiento(rs.getString("tipo_movimiento"));
            reporte.setSaldo_nuevo(rs.getDouble("saldo_nuevo"));
            return reporte;
        }
    };
    
    // Método para buscar reporte por identificación (cédula)
    public List<Reporte> buscarReportePorCedula(String identificacion) {
        String sql = """
            SELECT 
                p.nombre,
                p.edad,
                p.telefono,
                c.contrasena,
                c.estado,
                cu.numero_cuenta,
                cu.tipo_cuenta,
                cu.saldo_inicial,
                m.monto,
                m.tipo_movimiento,
                m.saldo_nuevo
            FROM demo_db.personas p
            INNER JOIN demo_db.clientes c ON c.identificacion = p.identificacion
            INNER JOIN demo_db.cuentas cu ON cu.cliente_id = c.cliente_id
            INNER JOIN demo_db.movimientos m ON cu.id = m.cuenta_id
            WHERE p.identificacion = ?
            ORDER BY m.fecha_movimiento DESC
            """;
        
        try {
            return jdbcTemplate.query(sql, reporteRowMapper, identificacion);
        } catch (Exception e) {
            throw new RuntimeException("Error al buscar reporte por cédula: " + e.getMessage(), e);
        }
    }
    
    // Método para verificar si existe una persona con la identificación dada
    public boolean existePersonaPorCedula(String identificacion) {
        String sql = "SELECT COUNT(*) FROM demo_db.personas WHERE identificacion = ?";
        try {
            Integer count = jdbcTemplate.queryForObject(sql, Integer.class, identificacion);
            return count != null && count > 0;
        } catch (Exception e) {
            return false;
        }
    }
    
    // Método para obtener información básica de la persona
    public String obtenerNombrePersona(String identificacion) {
        String sql = "SELECT nombre FROM demo_db.personas WHERE identificacion = ?";
        try {
            return jdbcTemplate.queryForObject(sql, String.class, identificacion);
        } catch (Exception e) {
            return null;
        }
    }
}
