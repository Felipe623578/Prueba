package com.tutorial.demo.consultas;

import com.tutorial.demo.entity.Persona;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
public class Persona_sql {
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    // Mapper para convertir ResultSet a objeto Persona
    private final RowMapper<Persona> personaRowMapper = new RowMapper<Persona>() {
        @Override
        public Persona mapRow(ResultSet rs, int rowNum) throws SQLException {
            Persona persona = new Persona();
            persona.setId(rs.getLong("id"));
            persona.setNombre(rs.getString("nombre"));
            persona.setGenero(rs.getString("genero"));
            persona.setEdad(rs.getInt("edad"));
            persona.setIdentificacion(rs.getString("identificacion"));
            persona.setDireccion(rs.getString("direccion"));
            persona.setTelefono(rs.getString("telefono"));
            persona.setFechaCreacion(rs.getTimestamp("fecha_creacion").toLocalDateTime());
            return persona;
        }
    };
    
    // Crear tabla si no existe
    public void crearTablaSiNoExiste() {
        String sql = """
            CREATE TABLE IF NOT EXISTS personas (
                id BIGINT AUTO_INCREMENT PRIMARY KEY,
                nombre VARCHAR(100) NOT NULL,
                genero VARCHAR(20) NOT NULL,
                edad INT NOT NULL,
                identificacion VARCHAR(50) NOT NULL UNIQUE,
                direccion VARCHAR(255),
                telefono VARCHAR(20),
                fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
            """;
        jdbcTemplate.execute(sql);
    }
    
    // Insertar o actualizar persona usando procedimiento almacenado
    public Long insertarActualizarPersona(Persona persona) {
        return jdbcTemplate.execute((java.sql.Connection connection) -> {
            try (java.sql.CallableStatement cs = connection.prepareCall("{CALL SP_Insert_Update_Personas(?, ?, ?, ?, ?, ?, ?, ?, ?)}")) {
                // Parámetros de entrada
                cs.setObject(1, persona.getId() != null ? persona.getId() : null);
                cs.setString(2, persona.getNombre());
                cs.setString(3, persona.getGenero());
                cs.setInt(4, persona.getEdad());
                cs.setString(5, persona.getIdentificacion());
                cs.setString(6, persona.getDireccion());
                cs.setString(7, persona.getTelefono());
                
                // Parámetros de salida
                cs.registerOutParameter(8, java.sql.Types.BIGINT);
                cs.registerOutParameter(9, java.sql.Types.VARCHAR);
                
                cs.execute();
                
                // Obtener el ID del resultado
                return cs.getLong(8);
            } catch (SQLException e) {
                throw new RuntimeException("Error al ejecutar procedimiento almacenado", e);
            }
        });
    }
    
    // Obtener todas las personas
    public List<Persona> obtenerTodas() {
        String sql = "SELECT * FROM personas ORDER BY fecha_creacion ASC";
        return jdbcTemplate.query(sql, personaRowMapper);
    }
}
