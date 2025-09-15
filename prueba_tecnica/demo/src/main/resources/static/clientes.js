// Variables globales
let personaSeleccionada = null;
let clientes = [];

// Inicialización de la página
document.addEventListener('DOMContentLoaded', function() {
    cargarClientes(); // Cargar clientes al iniciar la página
});

// Función para buscar persona por identificación
function buscarPersona() {
    const identificacion = document.getElementById('buscarIdentificacion').value.trim();
    
    if (!identificacion) {
        showError('Por favor, ingrese una identificación para buscar.');
        return;
    }
    
    // Buscar en la lista de personas
    fetch('/personas')
        .then(response => response.json())
        .then(personas => {
            const persona = personas.find(p => p.identificacion === identificacion);
            
            if (persona) {
                mostrarPersonaEncontrada(persona);
                personaSeleccionada = persona;
            } else {
                showError('No se encontró ninguna persona con esa identificación.');
                ocultarPersonaEncontrada();
            }
        })
    .catch(error => {
        showError('Error al buscar la persona.');
    });
}

// Función para mostrar la persona encontrada
function mostrarPersonaEncontrada(persona) {
    document.getElementById('personaNombre').textContent = persona.nombre;
    document.getElementById('personaGenero').textContent = persona.genero;
    document.getElementById('personaEdad').textContent = persona.edad;
    document.getElementById('personaIdentificacion').textContent = persona.identificacion;
    document.getElementById('personaDireccion').textContent = persona.direccion || 'No especificada';
    document.getElementById('personaTelefono').textContent = persona.telefono || 'No especificado';
    
    document.getElementById('personaEncontrada').classList.remove('d-none');
}

// Función para ocultar la persona encontrada
function ocultarPersonaEncontrada() {
    document.getElementById('personaEncontrada').classList.add('d-none');
    personaSeleccionada = null;
}

// Manejar envío del formulario
document.getElementById('clienteForm').addEventListener('submit', function(e) {
    e.preventDefault();
    
    // Validar que se haya seleccionado una persona
    if (!personaSeleccionada) {
        showError('Por favor, busque y seleccione una persona primero.');
        return;
    }
    
    // Obtener datos del formulario (solo los campos que necesita el procedimiento)
    const formData = {
        identificacion: personaSeleccionada.identificacion,
        contrasena: document.getElementById('contrasena').value,
        estado: document.getElementById('estado').value
    };
    
    // Validar datos
    if (!formData.contrasena || !formData.estado) {
        showError('Por favor, complete todos los campos obligatorios.');
        return;
    }
    
    // Enviar datos al servidor
    fetch('/clientes', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
        },
        body: JSON.stringify(formData)
    })
    .then(response => response.text())
    .then(data => {
        if (data.includes('Error:')) {
            showError(data);
        } else {
            showSuccess(data);
            document.getElementById('clienteForm').reset();
            ocultarPersonaEncontrada(); // Limpiar selección
        }
    })
    .catch(error => {
        showError('Error al conectar con el servidor.');
    });
});

function showSuccess(message) {
    document.getElementById('successMessage').textContent = message;
    document.getElementById('successAlert').classList.remove('d-none');
    document.getElementById('errorAlert').classList.add('d-none');
    
    // Ocultar alerta después de 2 segundos
    setTimeout(() => {
        document.getElementById('successAlert').classList.add('d-none');
    }, 2000);
}

function showError(message) {
    document.getElementById('errorMessage').textContent = message;
    document.getElementById('errorAlert').classList.remove('d-none');
    document.getElementById('successAlert').classList.add('d-none');
    
    // Ocultar alerta después de 2 segundos
    setTimeout(() => {
        document.getElementById('errorAlert').classList.add('d-none');
    }, 2000);
}

// Función para cargar todos los clientes
function cargarClientes() {
    fetch('/clientes')
        .then(response => response.json())
        .then(data => {
            clientes = data;
            mostrarClientes(data);
        })
        .catch(error => {
            showError('Error al cargar la lista de clientes.');
        });
}

// Función para mostrar los clientes en la tabla
function mostrarClientes(clientes) {
    const tbody = document.getElementById('clientesTableBody');
    
    if (clientes.length === 0) {
        tbody.innerHTML = `
            <tr>
                <td colspan="6" class="text-center text-muted">
                    <i class="bi bi-inbox"></i> No hay clientes registrados
                </td>
            </tr>
        `;
        return;
    }
    
    tbody.innerHTML = clientes.map(cliente => `
        <tr id="cliente-${cliente.clienteId}">
            <td>${cliente.clienteId}</td>
            <td>${cliente.identificacion}</td>
            <td>
                <span class="password-display" data-cliente-id="${cliente.clienteId}">
                    ${'*'.repeat(cliente.contrasena.length)}
                </span>
                <input type="password" class="form-control password-input d-none" 
                       value="${cliente.contrasena}" data-cliente-id="${cliente.clienteId}">
            </td>
            <td>
                <span class="estado-display" data-cliente-id="${cliente.clienteId}">
                    <span class="badge ${cliente.estado === 'Activo' ? 'bg-success' : 'bg-danger'}">
                        ${cliente.estado}
                    </span>
                </span>
                <select class="form-select estado-input d-none" data-cliente-id="${cliente.clienteId}">
                    <option value="Activo" ${cliente.estado === 'Activo' ? 'selected' : ''}>Activo</option>
                    <option value="Inactivo" ${cliente.estado === 'Inactivo' ? 'selected' : ''}>Inactivo</option>
                </select>
            </td>
            <td>${cliente.fechaCreacion ? new Date(cliente.fechaCreacion).toLocaleDateString() : 'N/A'}</td>
            <td>
                <div class="btn-group" role="group">
                    <button type="button" class="btn btn-sm btn-outline-primary" 
                            onclick="editarCliente(${cliente.clienteId})" title="Editar">
                        <i class="bi bi-pencil"></i>
                    </button>
                    <button type="button" class="btn btn-sm btn-outline-success d-none" 
                            onclick="guardarCliente(${cliente.clienteId})" title="Guardar">
                        <i class="bi bi-check"></i>
                    </button>
                    <button type="button" class="btn btn-sm btn-outline-secondary d-none" 
                            onclick="cancelarEdicion(${cliente.clienteId})" title="Cancelar">
                        <i class="bi bi-x"></i>
                    </button>
                    <button type="button" class="btn btn-sm btn-outline-danger" 
                            onclick="eliminarCliente(${cliente.clienteId})" title="Eliminar">
                        <i class="bi bi-trash"></i>
                    </button>
                </div>
            </td>
        </tr>
    `).join('');
}

// Función para editar un cliente
function editarCliente(clienteId) {
    const row = document.getElementById(`cliente-${clienteId}`);
    
    // Mostrar inputs de edición
    row.querySelector('.password-display').classList.add('d-none');
    row.querySelector('.password-input').classList.remove('d-none');
    row.querySelector('.estado-display').classList.add('d-none');
    row.querySelector('.estado-input').classList.remove('d-none');
    
    // Mostrar botones de guardar y cancelar
    row.querySelector('.btn-outline-primary').classList.add('d-none');
    row.querySelector('.btn-outline-success').classList.remove('d-none');
    row.querySelector('.btn-outline-secondary').classList.remove('d-none');
}

// Función para guardar cambios de un cliente
function guardarCliente(clienteId) {
    const row = document.getElementById(`cliente-${clienteId}`);
    const nuevaContrasena = row.querySelector('.password-input').value;
    const nuevoEstado = row.querySelector('.estado-input').value;
    
    if (!nuevaContrasena.trim()) {
        showError('La contraseña no puede estar vacía.');
        return;
    }
    
    const clienteOriginal = clientes.find(c => c.clienteId === clienteId);
    if (!clienteOriginal) {
        showError('Cliente no encontrado.');
        return;
    }
    
    // Preparar datos para enviar al servidor
    const datosActualizacion = {
        contrasena: nuevaContrasena,
        estado: nuevoEstado
    };
    
    // Enviar actualización al servidor
    fetch(`/clientes/${clienteId}`, {
        method: 'PUT',
        headers: {
            'Content-Type': 'application/json',
        },
        body: JSON.stringify(datosActualizacion)
    })
    .then(response => response.text())
    .then(data => {
        if (data.includes('Error:')) {
            showError(data);
        } else {
            // Actualizar datos localmente solo si el servidor responde correctamente
            clienteOriginal.contrasena = nuevaContrasena;
            clienteOriginal.estado = nuevoEstado;
            
            cancelarEdicion(clienteId);
            mostrarClientes(clientes);
            showSuccess('Cliente actualizado exitosamente en la base de datos.');
        }
    })
    .catch(error => {
        showError('Error al conectar con el servidor para actualizar el cliente.');
    });
}

// Función para cancelar la edición
function cancelarEdicion(clienteId) {
    const row = document.getElementById(`cliente-${clienteId}`);
    
    // Ocultar inputs de edición
    row.querySelector('.password-display').classList.remove('d-none');
    row.querySelector('.password-input').classList.add('d-none');
    row.querySelector('.estado-display').classList.remove('d-none');
    row.querySelector('.estado-input').classList.add('d-none');
    
    // Mostrar botón de editar
    row.querySelector('.btn-outline-primary').classList.remove('d-none');
    row.querySelector('.btn-outline-success').classList.add('d-none');
    row.querySelector('.btn-outline-secondary').classList.add('d-none');
}

// Función para eliminar un cliente
function eliminarCliente(clienteId) {
    const cliente = clientes.find(c => c.clienteId === clienteId);
    if (!cliente) {
        showError('Cliente no encontrado.');
        return;
    }
    
    // Mostrar confirmación
    const confirmacion = confirm(`¿Está seguro de que desea eliminar el cliente con ID ${clienteId}?\n\nIdentificación: ${cliente.identificacion}\nEstado: ${cliente.estado}\n\nEsta acción no se puede deshacer.`);
    
    if (!confirmacion) {
        return;
    }
    
    // Enviar solicitud de eliminación al servidor
    fetch(`/clientes/${clienteId}`, {
        method: 'DELETE'
    })
    .then(response => response.text())
    .then(data => {
        if (data.includes('Error:')) {
            showError(data);
        } else {
            // Eliminar cliente de la lista local
            const indice = clientes.findIndex(c => c.clienteId === clienteId);
            if (indice !== -1) {
                clientes.splice(indice, 1);
            }
            
            // Actualizar la tabla
            mostrarClientes(clientes);
            showSuccess('Cliente eliminado exitosamente de la base de datos.');
        }
    })
    .catch(error => {
        showError('Error al conectar con el servidor para eliminar el cliente.');
    });
}
