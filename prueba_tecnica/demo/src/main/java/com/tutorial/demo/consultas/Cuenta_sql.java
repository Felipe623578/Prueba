package com.tutorial.demo.consultas;

import com.tutorial.demo.entity.Cuenta;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

@Repository
public class Cuenta_sql {
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    // Mapper para convertir ResultSet a objeto Cuenta
    private final RowMapper<Cuenta> cuentaRowMapper = new RowMapper<Cuenta>() {
        @Override
        public Cuenta mapRow(ResultSet rs, int rowNum) throws SQLException {
            Cuenta cuenta = new Cuenta();
            cuenta.setId(rs.getLong("id"));
            cuenta.setNumeroCuenta(rs.getString("numero_cuenta"));
            cuenta.setTipoCuenta(rs.getString("tipo_cuenta"));
            cuenta.setSaldoInicial(rs.getBigDecimal("saldo_inicial"));
            cuenta.setEstado(rs.getString("estado"));
            cuenta.setClienteId(rs.getLong("cliente_id"));
            cuenta.setFechaCreacion(rs.getTimestamp("fecha_creacion").toLocalDateTime());
            return cuenta;
        }
    };
    
    // Crear tabla si no existe
    public void crearTablaSiNoExiste() {
        String sql = """
            CREATE TABLE IF NOT EXISTS cuentas (
                id BIGINT AUTO_INCREMENT PRIMARY KEY,
                numero_cuenta VARCHAR(50) NOT NULL UNIQUE,
                tipo_cuenta VARCHAR(50) NOT NULL,
                saldo_inicial DECIMAL(15,2) DEFAULT 0.00,
                estado VARCHAR(20) NOT NULL,
                cliente_id BIGINT NOT NULL,
                fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (cliente_id) REFERENCES clientes(cliente_id)
            )
            """;
        jdbcTemplate.execute(sql);
    }
    
    // Guardar cuenta usando procedimiento almacenado SP_guardar_cuenta
    public void guardarCuenta(Cuenta cuenta) {
        jdbcTemplate.execute((java.sql.Connection connection) -> {
            try (java.sql.CallableStatement cs = connection.prepareCall("{CALL SP_guardar_cuenta(?, ?, ?, ?, ?)}")) {
                cs.setString(1, cuenta.getNumeroCuenta());
                cs.setString(2, cuenta.getTipoCuenta());
                cs.setBigDecimal(3, cuenta.getSaldoInicial());
                cs.setString(4, cuenta.getEstado());
                cs.setLong(5, cuenta.getClienteId());
                cs.execute();
                return null;
            } catch (SQLException e) {
                throw new RuntimeException("Error al ejecutar procedimiento almacenado SP_guardar_cuenta", e);
            }
        });
    }
    
    
    // Obtener cuenta por ID
    public Optional<Cuenta> obtenerPorId(Long id) {
        String sql = "SELECT * FROM cuentas WHERE id = ?";
        try {
            Cuenta cuenta = jdbcTemplate.queryForObject(sql, cuentaRowMapper, id);
            return Optional.ofNullable(cuenta);
        } catch (Exception e) {
            return Optional.empty();
        }
    }
    
    // Obtener todas las cuentas
    public List<Cuenta> obtenerTodas() {
        String sql = "SELECT * FROM cuentas ORDER BY fecha_creacion DESC";
        return jdbcTemplate.query(sql, cuentaRowMapper);
    }
    
    // Actualizar cuenta usando procedimiento almacenado SP_actualizar_cuentas
    public void actualizarCuenta(Cuenta cuenta) {
        jdbcTemplate.execute((java.sql.Connection connection) -> {
            try (java.sql.CallableStatement cs = connection.prepareCall("{CALL SP_actualizar_cuentas(?, ?, ?, ?, ?)}")) {
                cs.setLong(1, cuenta.getId());
                cs.setString(2, cuenta.getNumeroCuenta());
                cs.setString(3, cuenta.getTipoCuenta());
                cs.setBigDecimal(4, cuenta.getSaldoInicial());
                cs.setString(5, cuenta.getEstado());
                cs.execute();
                return null;
            } catch (SQLException e) {
                throw new RuntimeException("Error al ejecutar procedimiento almacenado SP_actualizar_cuentas", e);
            }
        });
    }
    
    // Eliminar cuenta usando procedimiento almacenado SP_eliminar_cuenta
    public void eliminarCuenta(Long id) {
        jdbcTemplate.execute((java.sql.Connection connection) -> {
            try (java.sql.CallableStatement cs = connection.prepareCall("{CALL SP_eliminar_cuenta(?)}")) {
                cs.setLong(1, id);
                cs.execute();
                return null;
            } catch (SQLException e) {
                throw new RuntimeException("Error al ejecutar procedimiento almacenado SP_eliminar_cuenta", e);
            }
        });
    }
    
}
