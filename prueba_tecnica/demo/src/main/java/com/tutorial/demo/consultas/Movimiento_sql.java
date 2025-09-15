package com.tutorial.demo.consultas;

import com.tutorial.demo.entity.Movimiento;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Repository
public class Movimiento_sql {
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    // Mapper para convertir ResultSet a objeto Movimiento
    private final RowMapper<Movimiento> movimientoRowMapper = new RowMapper<Movimiento>() {
        @Override
        public Movimiento mapRow(ResultSet rs, int rowNum) throws SQLException {
            Movimiento movimiento = new Movimiento();
            movimiento.setId(rs.getLong("id"));
            movimiento.setCuentaId(rs.getLong("cuenta_id"));
            movimiento.setTipoMovimiento(rs.getString("tipo_movimiento"));
            movimiento.setMonto(rs.getBigDecimal("monto"));
            movimiento.setDescripcion(rs.getString("descripcion"));
            movimiento.setFechaMovimiento(rs.getTimestamp("fecha_movimiento").toLocalDateTime());
            movimiento.setSaldoAnterior(rs.getBigDecimal("saldo_anterior"));
            movimiento.setSaldoNuevo(rs.getBigDecimal("saldo_nuevo"));
            return movimiento;
        }
    };
    
    // Crear tabla si no existe
    public void crearTablaSiNoExiste() {
        String sql = """
            CREATE TABLE IF NOT EXISTS movimientos (
                id BIGINT AUTO_INCREMENT PRIMARY KEY,
                cuenta_id BIGINT NOT NULL,
                tipo_movimiento VARCHAR(20) NOT NULL,
                monto DECIMAL(15,2) NOT NULL,
                descripcion VARCHAR(255),
                fecha_movimiento TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                saldo_anterior DECIMAL(15,2) NOT NULL,
                saldo_nuevo DECIMAL(15,2) NOT NULL,
                FOREIGN KEY (cuenta_id) REFERENCES cuentas(id)
            )
            """;
        jdbcTemplate.execute(sql);
    }
    
    // Insertar nuevo movimiento
    public Long insertarMovimiento(Movimiento movimiento) {
        String sql = "INSERT INTO movimientos (cuenta_id, tipo_movimiento, monto, descripcion, fecha_movimiento, saldo_anterior, saldo_nuevo) VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        KeyHolder keyHolder = new GeneratedKeyHolder();
        
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, movimiento.getCuentaId());
            ps.setString(2, movimiento.getTipoMovimiento());
            ps.setBigDecimal(3, movimiento.getMonto());
            ps.setString(4, movimiento.getDescripcion());
            ps.setTimestamp(5, java.sql.Timestamp.valueOf(movimiento.getFechaMovimiento()));
            ps.setBigDecimal(6, movimiento.getSaldoAnterior());
            ps.setBigDecimal(7, movimiento.getSaldoNuevo());
            return ps;
        }, keyHolder);
        
        return keyHolder.getKey().longValue();
    }
    
    // Obtener movimiento por ID
    public Optional<Movimiento> obtenerPorId(Long id) {
        String sql = "SELECT * FROM movimientos WHERE id = ?";
        try {
            Movimiento movimiento = jdbcTemplate.queryForObject(sql, movimientoRowMapper, id);
            return Optional.ofNullable(movimiento);
        } catch (Exception e) {
            return Optional.empty();
        }
    }
    
    // Obtener todos los movimientos
    public List<Movimiento> obtenerTodos() {
        String sql = "SELECT * FROM movimientos ORDER BY fecha_movimiento DESC";
        return jdbcTemplate.query(sql, movimientoRowMapper);
    }
    
    // Actualizar movimiento
    public boolean actualizarMovimiento(Movimiento movimiento) {
        String sql = "UPDATE movimientos SET cuenta_id = ?, tipo_movimiento = ?, monto = ?, descripcion = ?, saldo_anterior = ?, saldo_nuevo = ? WHERE id = ?";
        int filasAfectadas = jdbcTemplate.update(sql, 
            movimiento.getCuentaId(), 
            movimiento.getTipoMovimiento(), 
            movimiento.getMonto(), 
            movimiento.getDescripcion(), 
            movimiento.getSaldoAnterior(), 
            movimiento.getSaldoNuevo(), 
            movimiento.getId());
        return filasAfectadas > 0;
    }
    
    // Eliminar movimiento
    public boolean eliminarMovimiento(Long id) {
        String sql = "DELETE FROM movimientos WHERE id = ?";
        int filasAfectadas = jdbcTemplate.update(sql, id);
        return filasAfectadas > 0;
    }
    
    // Obtener movimientos por cuenta
    public List<Movimiento> obtenerPorCuenta(Long cuentaId) {
        String sql = "SELECT * FROM movimientos WHERE cuenta_id = ? ORDER BY fecha_movimiento DESC";
        return jdbcTemplate.query(sql, movimientoRowMapper, cuentaId);
    }
    
    // Obtener movimientos por tipo
    public List<Movimiento> obtenerPorTipo(String tipoMovimiento) {
        String sql = "SELECT * FROM movimientos WHERE tipo_movimiento = ? ORDER BY fecha_movimiento DESC";
        return jdbcTemplate.query(sql, movimientoRowMapper, tipoMovimiento);
    }
    
    // Obtener movimientos por rango de fechas
    public List<Movimiento> obtenerPorRangoFechas(java.sql.Timestamp fechaInicio, java.sql.Timestamp fechaFin) {
        String sql = "SELECT * FROM movimientos WHERE fecha_movimiento BETWEEN ? AND ? ORDER BY fecha_movimiento DESC";
        return jdbcTemplate.query(sql, movimientoRowMapper, fechaInicio, fechaFin);
    }
    
    // Obtener movimientos por cuenta y rango de fechas
    public List<Movimiento> obtenerPorCuentaYRangoFechas(Long cuentaId, java.sql.Timestamp fechaInicio, java.sql.Timestamp fechaFin) {
        String sql = "SELECT * FROM movimientos WHERE cuenta_id = ? AND fecha_movimiento BETWEEN ? AND ? ORDER BY fecha_movimiento DESC";
        return jdbcTemplate.query(sql, movimientoRowMapper, cuentaId, fechaInicio, fechaFin);
    }
    
    // Obtener último movimiento de una cuenta
    public Optional<Movimiento> obtenerUltimoMovimientoPorCuenta(Long cuentaId) {
        String sql = "SELECT * FROM movimientos WHERE cuenta_id = ? ORDER BY fecha_movimiento DESC LIMIT 1";
        try {
            Movimiento movimiento = jdbcTemplate.queryForObject(sql, movimientoRowMapper, cuentaId);
            return Optional.ofNullable(movimiento);
        } catch (Exception e) {
            return Optional.empty();
        }
    }
    
    // Contar total de movimientos
    public int contarMovimientos() {
        String sql = "SELECT COUNT(*) FROM movimientos";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class);
        return count != null ? count : 0;
    }
    
    // Contar movimientos por cuenta
    public int contarMovimientosPorCuenta(Long cuentaId) {
        String sql = "SELECT COUNT(*) FROM movimientos WHERE cuenta_id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, cuentaId);
        return count != null ? count : 0;
    }
    
    // Obtener suma de movimientos por tipo y cuenta
    public BigDecimal obtenerSumaMovimientosPorTipoYCuenta(Long cuentaId, String tipoMovimiento) {
        String sql = "SELECT COALESCE(SUM(monto), 0) FROM movimientos WHERE cuenta_id = ? AND tipo_movimiento = ?";
        BigDecimal suma = jdbcTemplate.queryForObject(sql, BigDecimal.class, cuentaId, tipoMovimiento);
        return suma != null ? suma : BigDecimal.ZERO;
    }
}
