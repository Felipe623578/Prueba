// Variables globales
let movimientos = [];

// Inicialización de la página
document.addEventListener('DOMContentLoaded', function() {
    cargarMovimientos(); // Cargar movimientos al iniciar la página
    // Establecer fecha actual por defecto
    const now = new Date();
    const fechaActual = now.toISOString().slice(0, 16);
    document.getElementById('fechaMovimiento').value = fechaActual;
});

// Manejar envío del formulario
document.getElementById('movimientoForm').addEventListener('submit', function(e) {
    e.preventDefault();
    
    // Verificar si el botón está deshabilitado
    if (document.getElementById('btnGuardar').disabled) {
        showError('No tiene saldo');
        return;
    }
    
    // Obtener datos del formulario
    const formData = {
        cuentaId: parseInt(document.getElementById('cuentaId').value),
        tipoMovimiento: document.getElementById('tipoMovimiento').value,
        monto: parseFloat(document.getElementById('monto').value),
        descripcion: document.getElementById('descripcion').value,
        fechaMovimiento: document.getElementById('fechaMovimiento').value,
        saldoAnterior: parseFloat(document.getElementById('saldoAnterior').value) || 0,
        saldoNuevo: parseFloat(document.getElementById('saldoNuevo').value) || 0
    };
    
    // Validar datos
    if (!formData.cuentaId || !formData.tipoMovimiento || !formData.monto) {
        showError('Por favor, complete todos los campos obligatorios.');
        return;
    }
    
    // Validar que se haya obtenido el saldo anterior para retiros y transferencias
    if ((formData.tipoMovimiento === 'RETIRO' || formData.tipoMovimiento === 'TRANSFERENCIA') && !formData.saldoAnterior) {
        showError('Debe obtener el saldo de la cuenta primero. Haga clic en "Obtener Saldo".');
        return;
    }
    
    if (formData.monto <= 0) {
        showError('El monto debe ser mayor a cero.');
        return;
    }
    
    // Validar saldo disponible para retiros y transferencias
    if ((formData.tipoMovimiento === 'RETIRO' || formData.tipoMovimiento === 'TRANSFERENCIA') && formData.monto > formData.saldoAnterior) {
        showError(`No tiene saldo. Saldo disponible: $${formData.saldoAnterior}, Monto solicitado: $${formData.monto}`);
        return;
    }
    
    // Enviar datos al servidor
    fetch('/movimientos', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
        },
        body: JSON.stringify(formData)
    })
    .then(response => response.json())
    .then(data => {
        if (data.id) {
            showSuccess('Movimiento registrado exitosamente con ID: ' + data.id);
            // Limpiar formulario
            document.getElementById('movimientoForm').reset();
            // Restablecer fecha actual
            const now = new Date();
            const fechaActual = now.toISOString().slice(0, 16);
            document.getElementById('fechaMovimiento').value = fechaActual;
            // Limpiar campos calculados
            document.getElementById('saldoAnterior').value = '';
            document.getElementById('saldoNuevo').value = '';
            // Actualizar la tabla de movimientos
            cargarMovimientos();
        } else {
            showError('Error al registrar el movimiento.');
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

// Validación en tiempo real del monto
document.getElementById('monto').addEventListener('input', function(e) {
    // Asegurar que sea un número válido
    if (e.target.value < 0) {
        e.target.value = 0.01;
    }
    // Calcular saldo nuevo y validar
    calcularSaldoNuevo();
});

// Validación en tiempo real del tipo de movimiento
document.getElementById('tipoMovimiento').addEventListener('change', function(e) {
    calcularSaldoNuevo();
});

// Función para validar saldo disponible en tiempo real
function validarSaldoDisponible() {
    const tipoMovimiento = document.getElementById('tipoMovimiento').value;
    const monto = parseFloat(document.getElementById('monto').value) || 0;
    const saldoAnterior = parseFloat(document.getElementById('saldoAnterior').value) || 0;
    const montoInput = document.getElementById('monto');
    const saldoAlert = document.getElementById('saldoAlert');
    const btnGuardar = document.getElementById('btnGuardar');
    
    // Limpiar estilos y alertas previas
    montoInput.classList.remove('saldo-insuficiente', 'saldo-suficiente');
    saldoAlert.classList.add('d-none');
    document.getElementById('errorAlert').classList.add('d-none');
    
    // Habilitar botón por defecto
    btnGuardar.disabled = false;
    btnGuardar.classList.remove('btn-secondary');
    btnGuardar.classList.add('btn-success');
    
    // Validar para retiros y transferencias
    if ((tipoMovimiento === 'RETIRO' || tipoMovimiento === 'TRANSFERENCIA') && monto > saldoAnterior && saldoAnterior > 0) {
        // Actualizar mensaje de la alerta
        document.getElementById('saldoAlertText').textContent = `No tiene saldo. Saldo disponible: $${saldoAnterior}, Monto solicitado: $${monto}`;
        
        // Mostrar alerta y deshabilitar botón
        saldoAlert.classList.remove('d-none');
        montoInput.classList.add('saldo-insuficiente');
        btnGuardar.disabled = true;
        btnGuardar.classList.remove('btn-success');
        btnGuardar.classList.add('btn-secondary');
        
        return false;
    } else if (monto > 0 && saldoAnterior > 0) {
        // Saldo suficiente
        montoInput.classList.add('saldo-suficiente');
    }
    return true;
}

// Función para obtener el saldo actual de una cuenta
function obtenerSaldoCuenta(cuentaId) {
    if (!cuentaId) return;
    
    fetch(`/cuentas/${cuentaId}`)
        .then(response => {
            if (!response.ok) {
                throw new Error('Cuenta no encontrada');
            }
            return response.json();
        })
        .then(cuenta => {
            if (cuenta && cuenta.saldoInicial !== undefined) {
                document.getElementById('saldoAnterior').value = cuenta.saldoInicial;
                // Calcular saldo nuevo basado en el tipo de movimiento
                calcularSaldoNuevo();
            } else {
                showError('Cuenta no encontrada o sin saldo');
                document.getElementById('saldoAnterior').value = '';
                document.getElementById('saldoNuevo').value = '';
            }
        })
        .catch(error => {
            showError('Error al obtener información de la cuenta');
            document.getElementById('saldoAnterior').value = '';
            document.getElementById('saldoNuevo').value = '';
        });
}

// Función para calcular el saldo nuevo
function calcularSaldoNuevo() {
    const tipoMovimiento = document.getElementById('tipoMovimiento').value;
    const monto = parseFloat(document.getElementById('monto').value) || 0;
    const saldoAnterior = parseFloat(document.getElementById('saldoAnterior').value) || 0;
    
    let saldoNuevo = saldoAnterior;
    
    if (tipoMovimiento === 'DEPOSITO') {
        saldoNuevo = saldoAnterior + monto;
    } else if (tipoMovimiento === 'RETIRO') {
        saldoNuevo = saldoAnterior - monto;
    } else if (tipoMovimiento === 'TRANSFERENCIA') {
        // Para transferencias, asumimos que es un retiro (se puede modificar según lógica de negocio)
        saldoNuevo = saldoAnterior - monto;
    }
    
    document.getElementById('saldoNuevo').value = saldoNuevo.toFixed(2);
    
    // Validar saldo disponible
    validarSaldoDisponible();
}

// Event listener para obtener saldo cuando se ingresa ID de cuenta
document.getElementById('cuentaId').addEventListener('blur', function(e) {
    const cuentaId = parseInt(e.target.value);
    if (cuentaId && !isNaN(cuentaId)) {
        obtenerSaldoCuenta(cuentaId);
    } else {
        document.getElementById('saldoAnterior').value = '';
        document.getElementById('saldoNuevo').value = '';
        // Limpiar validaciones
        validarSaldoDisponible();
    }
});

// Event listener para limpiar validaciones cuando se cambie el ID de cuenta
document.getElementById('cuentaId').addEventListener('input', function(e) {
    // Limpiar campos de saldo y validaciones
    document.getElementById('saldoAnterior').value = '';
    document.getElementById('saldoNuevo').value = '';
    validarSaldoDisponible();
});

// Función para obtener saldo manualmente
function obtenerSaldoManual() {
    const cuentaId = parseInt(document.getElementById('cuentaId').value);
    if (!cuentaId || isNaN(cuentaId)) {
        showError('Por favor, ingrese un ID de cuenta válido.');
        return;
    }
    obtenerSaldoCuenta(cuentaId);
}

// Función para cargar todos los movimientos
function cargarMovimientos() {
    fetch('/movimientos')
        .then(response => response.json())
        .then(data => {
            movimientos = data;
            mostrarMovimientos(data);
        })
        .catch(error => {
            showError('Error al cargar la lista de movimientos.');
        });
}

// Función para mostrar los movimientos en la tabla
function mostrarMovimientos(movimientos) {
    const tbody = document.getElementById('movimientosTableBody');
    
    if (movimientos.length === 0) {
        tbody.innerHTML = `
            <tr>
                <td colspan="9" class="text-center text-muted">
                    <i class="bi bi-inbox"></i> No hay movimientos registrados
                </td>
            </tr>
        `;
        return;
    }
    
    tbody.innerHTML = movimientos.map(movimiento => `
        <tr id="movimiento-${movimiento.id}">
            <td>${movimiento.id}</td>
            <td>${movimiento.cuentaId}</td>
            <td>
                <span class="badge ${getTipoBadgeClass(movimiento.tipoMovimiento)}">
                    ${movimiento.tipoMovimiento}
                </span>
            </td>
            <td>
                <span class="${getMontoClass(movimiento.tipoMovimiento)}">
                    ${movimiento.tipoMovimiento === 'RETIRO' ? '-' : '+'}$${movimiento.monto}
                </span>
            </td>
            <td>$${movimiento.saldoAnterior || 0}</td>
            <td>$${movimiento.saldoNuevo || 0}</td>
            <td>${formatDateTime(movimiento.fechaMovimiento)}</td>
            <td>${movimiento.descripcion || 'Sin descripción'}</td>
            <td>
                <div class="btn-group" role="group">
                    <button type="button" class="btn btn-sm btn-outline-info" 
                            onclick="verDetalleMovimiento(${movimiento.id})" title="Ver Detalle">
                        <i class="bi bi-eye"></i>
                    </button>
                    <button type="button" class="btn btn-sm btn-outline-danger" 
                            onclick="eliminarMovimiento(${movimiento.id})" title="Eliminar">
                        <i class="bi bi-trash"></i>
                    </button>
                </div>
            </td>
        </tr>
    `).join('');
}

// Función para obtener la clase CSS del badge según el tipo de movimiento
function getTipoBadgeClass(tipo) {
    switch(tipo) {
        case 'DEPOSITO': return 'bg-success';
        case 'RETIRO': return 'bg-danger';
        case 'TRANSFERENCIA': return 'bg-info';
        default: return 'bg-secondary';
    }
}

// Función para obtener la clase CSS del monto según el tipo de movimiento
function getMontoClass(tipo) {
    switch(tipo) {
        case 'DEPOSITO': return 'text-success fw-bold';
        case 'RETIRO': return 'text-danger fw-bold';
        case 'TRANSFERENCIA': return 'text-info fw-bold';
        default: return 'text-secondary';
    }
}

// Función para formatear fecha y hora
function formatDateTime(dateTimeString) {
    if (!dateTimeString) return 'N/A';
    const date = new Date(dateTimeString);
    return date.toLocaleString('es-ES');
}

// Función para ver detalle de un movimiento
function verDetalleMovimiento(movimientoId) {
    const movimiento = movimientos.find(m => m.id === movimientoId);
    if (!movimiento) {
        showError('Movimiento no encontrado.');
        return;
    }
    
    const detalle = `
ID: ${movimiento.id}
Cuenta ID: ${movimiento.cuentaId}
Tipo: ${movimiento.tipoMovimiento}
Monto: $${movimiento.monto}
Saldo Anterior: $${movimiento.saldoAnterior || 0}
Saldo Nuevo: $${movimiento.saldoNuevo || 0}
Fecha: ${formatDateTime(movimiento.fechaMovimiento)}
Descripción: ${movimiento.descripcion || 'Sin descripción'}
    `;
    
    alert(detalle);
}

// Función para eliminar un movimiento
function eliminarMovimiento(movimientoId) {
    const movimiento = movimientos.find(m => m.id === movimientoId);
    if (!movimiento) {
        showError('Movimiento no encontrado.');
        return;
    }
    
    // Mostrar confirmación
    const confirmacion = confirm(`¿Está seguro de que desea eliminar el movimiento con ID ${movimientoId}?\n\nTipo: ${movimiento.tipoMovimiento}\nMonto: $${movimiento.monto}\nFecha: ${formatDateTime(movimiento.fechaMovimiento)}\n\nEsta acción no se puede deshacer.`);
    
    if (!confirmacion) {
        return;
    }
    
    // Enviar solicitud de eliminación al servidor
    fetch(`/movimientos/${movimientoId}`, {
        method: 'DELETE'
    })
    .then(response => {
        if (response.ok) {
            // Eliminar movimiento de la lista local
            const indice = movimientos.findIndex(m => m.id === movimientoId);
            if (indice !== -1) {
                movimientos.splice(indice, 1);
            }
            
            // Actualizar la tabla
            mostrarMovimientos(movimientos);
            showSuccess('Movimiento eliminado exitosamente.');
        } else {
            showError('Error al eliminar el movimiento.');
        }
    })
    .catch(error => {
        showError('Error al conectar con el servidor para eliminar el movimiento.');
    });
}

// Función para filtrar por tipo
function filtrarPorTipo() {
    const tipos = ['DEPOSITO', 'RETIRO', 'TRANSFERENCIA'];
    const tipo = prompt('Ingrese el tipo de movimiento a filtrar:\n- DEPOSITO\n- RETIRO\n- TRANSFERENCIA');
    
    if (tipos.includes(tipo)) {
        const movimientosFiltrados = movimientos.filter(m => m.tipoMovimiento === tipo);
        mostrarMovimientos(movimientosFiltrados);
        showSuccess(`Mostrando ${movimientosFiltrados.length} movimientos de tipo ${tipo}`);
    } else if (tipo !== null) {
        showError('Tipo de movimiento no válido.');
    }
}

// Función para filtrar por cuenta
function filtrarPorCuenta() {
    const cuentaId = prompt('Ingrese el ID de la cuenta para filtrar movimientos:');
    
    if (cuentaId && !isNaN(cuentaId)) {
        const movimientosFiltrados = movimientos.filter(m => m.cuentaId === parseInt(cuentaId));
        mostrarMovimientos(movimientosFiltrados);
        showSuccess(`Mostrando ${movimientosFiltrados.length} movimientos de la cuenta ${cuentaId}`);
    } else if (cuentaId !== null) {
        showError('ID de cuenta no válido.');
    }
}
