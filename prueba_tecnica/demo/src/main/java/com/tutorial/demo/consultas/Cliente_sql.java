package com.tutorial.demo.consultas;

import com.tutorial.demo.entity.Cliente;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.SQLException;
import java.util.List;

@Repository
public class Cliente_sql {
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    
    // Crear tabla si no existe
    public void crearTablaSiNoExiste() {
        String sql = """
            CREATE TABLE IF NOT EXISTS clientes (
                cliente_id BIGINT AUTO_INCREMENT PRIMARY KEY,
                identificacion VARCHAR(50) NOT NULL UNIQUE,
                contrasena VARCHAR(255) NOT NULL,
                estado VARCHAR(20) NOT NULL,
                fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
            """;
        jdbcTemplate.execute(sql);
    }
    
    // Guardar cliente usando procedimiento almacenado Sp_guardar_cliente
    public void guardarCliente(Cliente cliente) {
        jdbcTemplate.execute((java.sql.Connection connection) -> {
            try (java.sql.CallableStatement cs = connection.prepareCall("{CALL Sp_guardar_cliente(?, ?, ?)}")) {
                cs.setString(1, cliente.getIdentificacion());
                cs.setString(2, cliente.getContrasena());
                cs.setString(3, cliente.getEstado());
                cs.execute();
                return null;
            } catch (SQLException e) {
                throw new RuntimeException("Error al ejecutar procedimiento almacenado", e);
            }
        });
    }
    
    // Obtener todos los clientes usando procedimiento almacenado SP_actualizar_lista_clientes
    public List<Cliente> obtenerTodos() {
        return jdbcTemplate.execute((java.sql.Connection connection) -> {
            try (java.sql.CallableStatement cs = connection.prepareCall("{CALL SP_actualizar_lista_clientes()}")) {
                java.sql.ResultSet rs = cs.executeQuery();
                java.util.List<Cliente> clientes = new java.util.ArrayList<>();
                
                while (rs.next()) {
                    Cliente cliente = new Cliente();
                    cliente.setClienteId(rs.getLong("cliente_id"));
                    cliente.setIdentificacion(rs.getString("identificacion"));
                    cliente.setContrasena(rs.getString("contrasena"));
                    cliente.setEstado(rs.getString("estado"));
                    cliente.setFechaCreacion(rs.getTimestamp("fecha_creacion").toLocalDateTime());
                    clientes.add(cliente);
                }
                
                return clientes;
            } catch (SQLException e) {
                throw new RuntimeException("Error al ejecutar procedimiento almacenado SP_actualizar_lista_clientes", e);
            }
        });
    }
    
    // Actualizar cliente existente
    public void actualizarCliente(Cliente cliente) {
        String sql = "UPDATE clientes SET contrasena = ?, estado = ? WHERE cliente_id = ?";
        jdbcTemplate.update(sql, cliente.getContrasena(), cliente.getEstado(), cliente.getClienteId());
    }
    
    // Eliminar cliente usando procedimiento almacenado SP_eliminar_clientes
    public void eliminarCliente(Long clienteId) {
        jdbcTemplate.execute((java.sql.Connection connection) -> {
            try (java.sql.CallableStatement cs = connection.prepareCall("{CALL SP_eliminar_clientes(?)}")) {
                cs.setLong(1, clienteId);
                cs.execute();
                return null;
            } catch (SQLException e) {
                throw new RuntimeException("Error al ejecutar procedimiento almacenado SP_eliminar_clientes", e);
            }
        });
    }
}
