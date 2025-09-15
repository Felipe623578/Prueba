// Variables globales
let cuentas = [];

// Inicialización de la página
document.addEventListener('DOMContentLoaded', function() {
    cargarCuentas(); // Cargar cuentas al iniciar la página
});

// Manejar envío del formulario
document.getElementById('cuentaForm').addEventListener('submit', function(e) {
    e.preventDefault();
    
    // Obtener datos del formulario
    const formData = {
        numeroCuenta: document.getElementById('numeroCuenta').value,
        tipoCuenta: document.getElementById('tipoCuenta').value,
        saldoInicial: parseFloat(document.getElementById('saldoInicial').value),
        estado: document.getElementById('estado').value,
        clienteId: parseInt(document.getElementById('clienteId').value)
    };
    
    // Validar datos
    if (!formData.numeroCuenta || !formData.tipoCuenta || !formData.estado || !formData.clienteId) {
        showError('Por favor, complete todos los campos obligatorios.');
        return;
    }
    
    if (formData.saldoInicial < 0) {
        showError('El saldo inicial no puede ser negativo.');
        return;
    }
    
    // Enviar datos al servidor
    fetch('/cuentas', {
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
            // Limpiar formulario
            document.getElementById('cuentaForm').reset();
            // Actualizar la tabla de cuentas
            cargarCuentas();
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
    
    // Ocultar alerta después de 3 segundos
    setTimeout(() => {
        document.getElementById('successAlert').classList.add('d-none');
    }, 3000);
}

function showError(message) {
    document.getElementById('errorMessage').textContent = message;
    document.getElementById('errorAlert').classList.remove('d-none');
    document.getElementById('successAlert').classList.add('d-none');
    
    // Ocultar alerta después de 3 segundos
    setTimeout(() => {
        document.getElementById('errorAlert').classList.add('d-none');
    }, 3000);
}

// Validación en tiempo real del número de cuenta
document.getElementById('numeroCuenta').addEventListener('input', function(e) {
    // Solo permitir números
    e.target.value = e.target.value.replace(/[^0-9]/g, '');
});

// Validación en tiempo real del saldo
document.getElementById('saldoInicial').addEventListener('input', function(e) {
    // Asegurar que sea un número válido
    if (e.target.value < 0) {
        e.target.value = 0;
    }
});

// Función para cargar todas las cuentas
function cargarCuentas() {
    fetch('/cuentas')
        .then(response => response.json())
        .then(data => {
            cuentas = data;
            mostrarCuentas(data);
        })
        .catch(error => {
            showError('Error al cargar la lista de cuentas.');
        });
}

// Función para mostrar las cuentas en la tabla
function mostrarCuentas(cuentas) {
    const tbody = document.getElementById('cuentasTableBody');
    
    if (cuentas.length === 0) {
        tbody.innerHTML = `
            <tr>
                <td colspan="8" class="text-center text-muted">
                    <i class="bi bi-inbox"></i> No hay cuentas registradas
                </td>
            </tr>
        `;
        return;
    }
    
    tbody.innerHTML = cuentas.map(cuenta => `
        <tr id="cuenta-${cuenta.id}">
            <td>${cuenta.id}</td>
            <td>
                <span class="numero-display" data-cuenta-id="${cuenta.id}">
                    ${cuenta.numeroCuenta}
                </span>
                <input type="text" class="form-control numero-input d-none" 
                       value="${cuenta.numeroCuenta}" data-cuenta-id="${cuenta.id}">
            </td>
            <td>
                <span class="tipo-display" data-cuenta-id="${cuenta.id}">
                    ${cuenta.tipoCuenta}
                </span>
                <select class="form-select tipo-input d-none" data-cuenta-id="${cuenta.id}">
                    <option value="Ahorros" ${cuenta.tipoCuenta === 'Ahorros' ? 'selected' : ''}>Ahorros</option>
                    <option value="Corriente" ${cuenta.tipoCuenta === 'Corriente' ? 'selected' : ''}>Corriente</option>
                    <option value="Plazo Fijo" ${cuenta.tipoCuenta === 'Plazo Fijo' ? 'selected' : ''}>Plazo Fijo</option>
                    <option value="Empresarial" ${cuenta.tipoCuenta === 'Empresarial' ? 'selected' : ''}>Empresarial</option>
                </select>
            </td>
            <td>
                <span class="saldo-display" data-cuenta-id="${cuenta.id}">
                    $${cuenta.saldoInicial}
                </span>
                <input type="number" class="form-control saldo-input d-none" 
                       value="${cuenta.saldoInicial}" step="0.01" min="0" data-cuenta-id="${cuenta.id}">
            </td>
            <td>
                <span class="estado-display" data-cuenta-id="${cuenta.id}">
                    <span class="badge ${cuenta.estado === 'Activa' ? 'bg-success' : 'bg-danger'}">
                        ${cuenta.estado}
                    </span>
                </span>
                <select class="form-select estado-input d-none" data-cuenta-id="${cuenta.id}">
                    <option value="Activa" ${cuenta.estado === 'Activa' ? 'selected' : ''}>Activa</option>
                    <option value="Inactiva" ${cuenta.estado === 'Inactiva' ? 'selected' : ''}>Inactiva</option>
                    <option value="Bloqueada" ${cuenta.estado === 'Bloqueada' ? 'selected' : ''}>Bloqueada</option>
                    <option value="Cerrada" ${cuenta.estado === 'Cerrada' ? 'selected' : ''}>Cerrada</option>
                </select>
            </td>
            <td>${cuenta.clienteId}</td>
            <td>${cuenta.fechaCreacion ? new Date(cuenta.fechaCreacion).toLocaleDateString() : 'N/A'}</td>
            <td>
                <div class="btn-group" role="group">
                    <button type="button" class="btn btn-sm btn-outline-primary" 
                            onclick="editarCuenta(${cuenta.id})" title="Editar">
                        <i class="bi bi-pencil"></i>
                    </button>
                    <button type="button" class="btn btn-sm btn-outline-success d-none" 
                            onclick="guardarCuenta(${cuenta.id})" title="Guardar">
                        <i class="bi bi-check"></i>
                    </button>
                    <button type="button" class="btn btn-sm btn-outline-secondary d-none" 
                            onclick="cancelarEdicion(${cuenta.id})" title="Cancelar">
                        <i class="bi bi-x"></i>
                    </button>
                    <button type="button" class="btn btn-sm btn-outline-danger" 
                            onclick="eliminarCuenta(${cuenta.id})" title="Eliminar">
                        <i class="bi bi-trash"></i>
                    </button>
                </div>
            </td>
        </tr>
    `).join('');
}

// Función para editar una cuenta
function editarCuenta(cuentaId) {
    const row = document.getElementById(`cuenta-${cuentaId}`);
    
    // Mostrar inputs de edición
    row.querySelector('.numero-display').classList.add('d-none');
    row.querySelector('.numero-input').classList.remove('d-none');
    row.querySelector('.tipo-display').classList.add('d-none');
    row.querySelector('.tipo-input').classList.remove('d-none');
    row.querySelector('.saldo-display').classList.add('d-none');
    row.querySelector('.saldo-input').classList.remove('d-none');
    row.querySelector('.estado-display').classList.add('d-none');
    row.querySelector('.estado-input').classList.remove('d-none');
    
    // Mostrar botones de guardar y cancelar
    row.querySelector('.btn-outline-primary').classList.add('d-none');
    row.querySelector('.btn-outline-success').classList.remove('d-none');
    row.querySelector('.btn-outline-secondary').classList.remove('d-none');
}

// Función para guardar cambios de una cuenta
function guardarCuenta(cuentaId) {
    const row = document.getElementById(`cuenta-${cuentaId}`);
    const nuevoNumero = row.querySelector('.numero-input').value;
    const nuevoTipo = row.querySelector('.tipo-input').value;
    const nuevoSaldo = parseFloat(row.querySelector('.saldo-input').value);
    const nuevoEstado = row.querySelector('.estado-input').value;
    
    if (!nuevoNumero.trim()) {
        showError('El número de cuenta no puede estar vacío.');
        return;
    }
    
    if (nuevoSaldo < 0) {
        showError('El saldo inicial no puede ser negativo.');
        return;
    }
    
    const cuentaOriginal = cuentas.find(c => c.id === cuentaId);
    if (!cuentaOriginal) {
        showError('Cuenta no encontrada.');
        return;
    }
    
    // Preparar datos para enviar al servidor
    const datosActualizacion = {
        numeroCuenta: nuevoNumero,
        tipoCuenta: nuevoTipo,
        saldoInicial: nuevoSaldo,
        estado: nuevoEstado
    };
    
    // Enviar actualización al servidor
    fetch(`/cuentas/${cuentaId}`, {
        method: 'PUT',
        headers: {
            'Content-Type': 'application/json',
        },
        body: JSON.stringify(datosActualizacion)
    })
    .then(response => response.json())
    .then(data => {
        // Actualizar datos localmente
        cuentaOriginal.numeroCuenta = nuevoNumero;
        cuentaOriginal.tipoCuenta = nuevoTipo;
        cuentaOriginal.saldoInicial = nuevoSaldo;
        cuentaOriginal.estado = nuevoEstado;
        
        cancelarEdicion(cuentaId);
        mostrarCuentas(cuentas);
        showSuccess('Cuenta actualizada exitosamente.');
    })
    .catch(error => {
        showError('Error al conectar con el servidor para actualizar la cuenta.');
    });
}

// Función para cancelar la edición
function cancelarEdicion(cuentaId) {
    const row = document.getElementById(`cuenta-${cuentaId}`);
    
    // Ocultar inputs de edición
    row.querySelector('.numero-display').classList.remove('d-none');
    row.querySelector('.numero-input').classList.add('d-none');
    row.querySelector('.tipo-display').classList.remove('d-none');
    row.querySelector('.tipo-input').classList.add('d-none');
    row.querySelector('.saldo-display').classList.remove('d-none');
    row.querySelector('.saldo-input').classList.add('d-none');
    row.querySelector('.estado-display').classList.remove('d-none');
    row.querySelector('.estado-input').classList.add('d-none');
    
    // Mostrar botón de editar
    row.querySelector('.btn-outline-primary').classList.remove('d-none');
    row.querySelector('.btn-outline-success').classList.add('d-none');
    row.querySelector('.btn-outline-secondary').classList.add('d-none');
}

// Función para eliminar una cuenta
function eliminarCuenta(cuentaId) {
    const cuenta = cuentas.find(c => c.id === cuentaId);
    if (!cuenta) {
        showError('Cuenta no encontrada.');
        return;
    }
    
    // Mostrar confirmación
    const confirmacion = confirm(`¿Está seguro de que desea eliminar la cuenta con ID ${cuentaId}?\n\nNúmero: ${cuenta.numeroCuenta}\nTipo: ${cuenta.tipoCuenta}\nEstado: ${cuenta.estado}\n\nEsta acción no se puede deshacer.`);
    
    if (!confirmacion) {
        return;
    }
    
    // Enviar solicitud de eliminación al servidor
    fetch(`/cuentas/${cuentaId}`, {
        method: 'DELETE'
    })
    .then(response => {
        if (response.ok) {
            // Eliminar cuenta de la lista local
            const indice = cuentas.findIndex(c => c.id === cuentaId);
            if (indice !== -1) {
                cuentas.splice(indice, 1);
            }
            
            // Actualizar la tabla
            mostrarCuentas(cuentas);
            showSuccess('Cuenta eliminada exitosamente.');
        } else {
            showError('Error al eliminar la cuenta.');
        }
    })
    .catch(error => {
        showError('Error al conectar con el servidor para eliminar la cuenta.');
    });
}
