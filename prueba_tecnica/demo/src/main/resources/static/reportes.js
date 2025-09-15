// Variables globales
let reportesData = [];

// Inicialización de la página
document.addEventListener('DOMContentLoaded', function() {
    // Configurar validación en tiempo real para la cédula
    document.getElementById('cedula').addEventListener('input', function(e) {
        // Solo permitir números
        e.target.value = e.target.value.replace(/[^0-9]/g, '');
    });
});

// Manejar envío del formulario de búsqueda
document.getElementById('reporteForm').addEventListener('submit', function(e) {
    e.preventDefault();
    
    const cedula = document.getElementById('cedula').value.trim();
    
    // Validar que se haya ingresado una cédula
    if (!cedula) {
        showError('Por favor, ingrese un número de cédula válido.');
        return;
    }
    
    // Validar que la cédula tenga al menos 7 dígitos
    if (cedula.length < 7) {
        showError('La cédula debe tener al menos 7 dígitos.');
        return;
    }
    
    // Realizar búsqueda
    buscarReportePorCedula(cedula);
});

// Función para buscar reporte por cédula
function buscarReportePorCedula(cedula) {
    // Mostrar indicador de carga
    const btnBuscar = document.getElementById('btnBuscar');
    const textoOriginal = btnBuscar.innerHTML;
    btnBuscar.innerHTML = '<i class="bi bi-hourglass-split"></i> Buscando...';
    btnBuscar.disabled = true;
    
    // Ocultar alertas anteriores
    hideAlerts();
    
    // Realizar búsqueda real en el backend
    fetch(`/reportes/cedula/${cedula}`)
        .then(response => {
            if (!response.ok) {
                return response.text().then(text => {
                    throw new Error(text || 'Error en la búsqueda');
                });
            }
            return response.json();
        })
        .then(data => {
            mostrarResultados(data);
        })
        .catch(error => {
            console.error('Error:', error);
            showError(error.message || 'Error al buscar el reporte');
        })
        .finally(() => {
            // Restaurar botón
            btnBuscar.innerHTML = textoOriginal;
            btnBuscar.disabled = false;
        });
}

// Función para generar datos de ejemplo (eliminar en producción)
function generarDatosEjemplo(cedula) {
    const tiposMovimiento = ['DEPOSITO', 'RETIRO', 'TRANSFERENCIA'];
    const tiposCuenta = ['Ahorros', 'Corriente', 'Plazo Fijo', 'Empresarial'];
    const estados = ['Activa', 'Inactiva', 'Bloqueada'];
    
    const datos = [];
    
    // Generar 3-5 registros de ejemplo
    const numRegistros = Math.floor(Math.random() * 3) + 3;
    
    for (let i = 0; i < numRegistros; i++) {
        const saldoInicial = Math.floor(Math.random() * 100000) + 10000;
        const monto = Math.floor(Math.random() * 50000) + 1000;
        const tipoMov = tiposMovimiento[Math.floor(Math.random() * tiposMovimiento.length)];
        
        let saldoNuevo = saldoInicial;
        if (tipoMov === 'DEPOSITO') {
            saldoNuevo = saldoInicial + monto;
        } else if (tipoMov === 'RETIRO' || tipoMov === 'TRANSFERENCIA') {
            saldoNuevo = Math.max(0, saldoInicial - monto);
        }
        
        datos.push({
            nombre: `Persona ${cedula}`,
            edad: Math.floor(Math.random() * 40) + 25,
            telefono: `09${Math.floor(Math.random() * 90000000) + 10000000}`,
            contrasena: '****',
            estado: estados[Math.floor(Math.random() * estados.length)],
            numero_cuenta: Math.floor(Math.random() * 900000) + 100000,
            tipo_cuenta: tiposCuenta[Math.floor(Math.random() * tiposCuenta.length)],
            saldo_inicial: saldoInicial,
            monto: monto,
            tipo_movimiento: tipoMov,
            saldo_nuevo: saldoNuevo
        });
    }
    
    return datos;
}

// Función para mostrar los resultados
function mostrarResultados(datos) {
    reportesData = datos;
    
    if (datos.length === 0) {
        showError('No se encontraron registros para la cédula ingresada.');
        return;
    }
    
    // Mostrar la tarjeta de resultados
    document.getElementById('resultadosCard').style.display = 'block';
    
    // Actualizar contador
    document.getElementById('totalRegistros').textContent = `${datos.length} registro${datos.length !== 1 ? 's' : ''} encontrado${datos.length !== 1 ? 's' : ''}`;
    
    // Mostrar datos en la tabla
    mostrarDatosEnTabla(datos);
    
    // Mostrar mensaje de éxito
    showSuccess(`Reporte generado exitosamente. Se encontraron ${datos.length} registro${datos.length !== 1 ? 's' : ''}.`);
}

// Función para mostrar datos en la tabla
function mostrarDatosEnTabla(datos) {
    const tbody = document.getElementById('reportesTableBody');
    
    tbody.innerHTML = datos.map(registro => `
        <tr>
            <td>
                <strong>${registro.nombre || 'N/A'}</strong>
            </td>
            <td>
                <span class="badge bg-secondary">${registro.edad || 'N/A'} años</span>
            </td>
            <td>
                <i class="bi bi-telephone"></i> ${registro.telefono || 'N/A'}
            </td>
            <td>
                <code>${registro.contrasena || 'N/A'}</code>
            </td>
            <td>
                <span class="badge ${getEstadoClass(registro.estado)}">
                    ${registro.estado || 'N/A'}
                </span>
            </td>
            <td>
                <strong>${registro.numero_cuenta || 'N/A'}</strong>
            </td>
            <td>
                <span class="badge bg-info">${registro.tipo_cuenta || 'N/A'}</span>
            </td>
            <td>
                <span class="fw-bold text-success">$${(registro.saldo_inicial || 0).toLocaleString()}</span>
            </td>
            <td>
                <span class="fw-bold ${getMontoClass(registro.tipo_movimiento)}">
                    $${(registro.monto || 0).toLocaleString()}
                </span>
            </td>
            <td>
                <span class="badge ${getTipoMovimientoClass(registro.tipo_movimiento)}">
                    ${registro.tipo_movimiento || 'N/A'}
                </span>
            </td>
            <td>
                <span class="fw-bold text-primary">$${(registro.saldo_nuevo || 0).toLocaleString()}</span>
            </td>
        </tr>
    `).join('');
}

// Función para obtener clase CSS del estado
function getEstadoClass(estado) {
    switch (estado) {
        case 'Activa': return 'bg-success';
        case 'Inactiva': return 'bg-warning';
        case 'Bloqueada': return 'bg-danger';
        default: return 'bg-secondary';
    }
}

// Función para obtener clase CSS del tipo de movimiento
function getTipoMovimientoClass(tipo) {
    switch (tipo) {
        case 'DEPOSITO': return 'bg-success';
        case 'RETIRO': return 'bg-danger';
        case 'TRANSFERENCIA': return 'bg-info';
        default: return 'bg-secondary';
    }
}

// Función para obtener clase CSS del monto
function getMontoClass(tipoMovimiento) {
    switch (tipoMovimiento) {
        case 'DEPOSITO': return 'text-success';
        case 'RETIRO': return 'text-danger';
        case 'TRANSFERENCIA': return 'text-info';
        default: return 'text-muted';
    }
}

// Función para exportar reporte
function exportarReporte() {
    if (reportesData.length === 0) {
        showError('No hay datos para exportar.');
        return;
    }
    
    // Crear contenido CSV
    const headers = [
        'Nombre', 'Edad', 'Teléfono', 'Contraseña', 'Estado', 
        'Número Cuenta', 'Tipo Cuenta', 'Saldo Inicial', 
        'Monto', 'Tipo Movimiento', 'Saldo Nuevo'
    ];
    
    const csvContent = [
        headers.join(','),
        ...reportesData.map(registro => [
            registro.nombre,
            registro.edad,
            registro.telefono,
            registro.contrasena,
            registro.estado,
            registro.numero_cuenta,
            registro.tipo_cuenta,
            registro.saldo_inicial,
            registro.monto,
            registro.tipo_movimiento,
            registro.saldo_nuevo
        ].join(','))
    ].join('\n');
    
    // Crear y descargar archivo
    const blob = new Blob([csvContent], { type: 'text/csv;charset=utf-8;' });
    const link = document.createElement('a');
    const url = URL.createObjectURL(blob);
    link.setAttribute('href', url);
    link.setAttribute('download', `reporte_cedula_${document.getElementById('cedula').value}_${new Date().toISOString().split('T')[0]}.csv`);
    link.style.visibility = 'hidden';
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
    
    showSuccess('Reporte exportado exitosamente.');
}

// Función para limpiar resultados
function limpiarResultados() {
    document.getElementById('resultadosCard').style.display = 'none';
    document.getElementById('cedula').value = '';
    document.getElementById('cedula').focus();
    reportesData = [];
    hideAlerts();
}

// Función para mostrar mensaje de éxito
function showSuccess(message) {
    document.getElementById('successMessage').textContent = message;
    document.getElementById('successAlert').classList.remove('d-none');
    document.getElementById('errorAlert').classList.add('d-none');
    
    // Ocultar alerta después de 5 segundos
    setTimeout(() => {
        document.getElementById('successAlert').classList.add('d-none');
    }, 5000);
}

// Función para mostrar mensaje de error
function showError(message) {
    document.getElementById('errorMessage').textContent = message;
    document.getElementById('errorAlert').classList.remove('d-none');
    document.getElementById('successAlert').classList.add('d-none');
    
    // Ocultar alerta después de 5 segundos
    setTimeout(() => {
        document.getElementById('errorAlert').classList.add('d-none');
    }, 5000);
}

// Función para ocultar todas las alertas
function hideAlerts() {
    document.getElementById('successAlert').classList.add('d-none');
    document.getElementById('errorAlert').classList.add('d-none');
}
