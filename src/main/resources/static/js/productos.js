const API = '/api/productos';

const ICON_EDIT = '<svg class="icon" viewBox="0 0 24 24"><path d="M12 3H5a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"/><path d="M18.375 2.625a1 1 0 0 1 3 3l-9.013 9.014a2 2 0 0 1-.853.505l-2.873.84a.5.5 0 0 1-.62-.62l.84-2.873a2 2 0 0 1 .506-.852z"/></svg>';
const ICON_POWER = '<svg class="icon" viewBox="0 0 24 24"><path d="M12 2v10"/><path d="M18.4 6.6a9 9 0 1 1-12.77.04"/></svg>';

let endpointActual = API;
let productos = [];

const $ = (id) => document.getElementById(id);

function esc(v) {
    return String(v ?? '').replace(/[&<>"']/g, (c) => (
        { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]
    ));
}

/* Usuario activo en la barra superior (guardado por el login) */
function cargarUsuario() {
    try {
        const u = JSON.parse(localStorage.getItem('usuarioActivo'));
        if (!u) return;
        const nombre = u.nombre || u.nombre_completo || u.correo;
        const rol = (u.rol && (u.rol.nombre_rol || u.rol.nombre)) || u.rol;
        if (nombre) {
            $('userName').textContent = nombre;
            $('userAvatar').textContent = nombre.trim().split(/\s+/).slice(0, 2).map(p => p[0]).join('').toUpperCase();
        }
        if (typeof rol === 'string') $('userRole').textContent = rol;
    } catch (_) { /* sin sesión guardada: se deja el texto por defecto */ }
}

async function cargarCatalogos() {
    const [resCat, resProv] = await Promise.all([
        fetch('/api/categorias'),
        fetch('/api/proveedores')
    ]);
    const categorias = await resCat.json();
    const proveedores = await resProv.json();

    $('id_categoria').innerHTML =
        '<option value="">-- Selecciona categoría --</option>' +
        categorias.map(c => `<option value="${c.id_categoria}">${esc(c.nombre_categoria)}</option>`).join('');

    $('id_proveedor').innerHTML =
        '<option value="">-- Selecciona proveedor --</option>' +
        proveedores.map(p => `<option value="${p.id_proveedor}">${esc(p.nombre_empresa)}</option>`).join('');
}

function ajustarUnidad() {
    const mod = $('modalidad_venta').value;
    const unidad = $('unidad_medida');
    if (mod === 'pieza') {
        unidad.value = 'pieza';
    } else if (unidad.value === 'pieza') {
        unidad.value = '';
        unidad.placeholder = 'metro, kg, litro...';
    }
}

async function cargarProductos(endpoint = endpointActual) {
    endpointActual = endpoint;
    document.querySelectorAll('.toolbar [data-endpoint]').forEach(b =>
        b.classList.toggle('is-active', b.dataset.endpoint === endpoint));

    const res = await fetch(endpoint);
    productos = await res.json();

    $('tabla').innerHTML = productos.length ? productos.map(p => `
        <tr class="${p.activo ? '' : 'inactivo'}">
          <td>${esc(p.codigo_interno)}</td>
          <td>${esc(p.nombre)}</td>
          <td>${p.categoria ? esc(p.categoria.nombre_categoria) : ''}</td>
          <td>${p.proveedor ? esc(p.proveedor.nombre_empresa) : ''}</td>
          <td>${esc(p.modalidad_venta)} (${esc(p.unidad_medida)})</td>
          <td>$${esc(p.precio_proveedor)}</td>
          <td>$${esc(p.precio_venta)}</td>
          <td>${esc(p.venta_minima)}</td>
          <td><strong>${esc(p.existencia)}</strong></td>
          <td>${esc(p.ubicacion) || '-'}</td>
          <td><span class="badge">${p.activo ? 'Activo' : 'Inactivo'}</span></td>
          <td>
            <div class="row-actions">
              <button type="button" class="icon-btn" data-accion="editar" data-id="${p.id_producto}" title="Editar" aria-label="Editar">${ICON_EDIT}</button>
              <button type="button" class="icon-btn" data-accion="estado" data-id="${p.id_producto}" title="${p.activo ? 'Desactivar' : 'Activar'}" aria-label="${p.activo ? 'Desactivar' : 'Activar'}">${ICON_POWER}</button>
            </div>
          </td>
        </tr>
    `).join('') : '<tr><td colspan="12" class="empty">No hay productos para mostrar.</td></tr>';
}

function editar(p) {
    $('id_producto').value = p.id_producto;
    $('codigo_interno').value = p.codigo_interno;
    $('nombre').value = p.nombre;
    $('id_categoria').value = p.categoria.id_categoria;
    $('id_proveedor').value = p.proveedor.id_proveedor;
    $('modalidad_venta').value = p.modalidad_venta;
    $('unidad_medida').value = p.unidad_medida;
    $('precio_proveedor').value = p.precio_proveedor;
    $('precio_venta').value = p.precio_venta;
    $('venta_minima').value = p.venta_minima;
    $('existencia').value = p.existencia;
    $('ubicacion').value = p.ubicacion || '';
    $('activo').value = String(p.activo);
    $('nombre').scrollIntoView({ behavior: 'smooth', block: 'center' });
}

function limpiar() {
    $('formProd').reset();
    $('id_producto').value = '';
    $('unidad_medida').value = 'pieza';
    $('venta_minima').value = '1';
    $('existencia').value = '0';
}

async function toggleEstado(id, nuevoEstado) {
    const res = await fetch(`${API}/${id}/estado`, {
        method: 'PATCH',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ activo: nuevoEstado })
    });
    if (!res.ok) {
        const err = await res.json();
        alert(err.error);
        return;
    }
    cargarProductos();
}

/* Eventos */
$('modalidad_venta').addEventListener('change', ajustarUnidad);
$('btnCancelar').addEventListener('click', limpiar);

document.querySelector('.toolbar').addEventListener('click', (e) => {
    const btn = e.target.closest('[data-endpoint]');
    if (btn) cargarProductos(btn.dataset.endpoint);
});

$('tabla').addEventListener('click', (e) => {
    const btn = e.target.closest('[data-accion]');
    if (!btn) return;
    const p = productos.find(x => String(x.id_producto) === btn.dataset.id);
    if (!p) return;
    if (btn.dataset.accion === 'editar') editar(p);
    else toggleEstado(p.id_producto, !p.activo);
});

$('formProd').addEventListener('submit', async (e) => {
    e.preventDefault();
    const id = $('id_producto').value;
    const body = {
        codigo_interno: $('codigo_interno').value,
        nombre: $('nombre').value,
        categoria: { id_categoria: Number($('id_categoria').value) },
        proveedor: { id_proveedor: Number($('id_proveedor').value) },
        modalidad_venta: $('modalidad_venta').value,
        unidad_medida: $('unidad_medida').value,
        precio_proveedor: Number($('precio_proveedor').value),
        precio_venta: Number($('precio_venta').value),
        venta_minima: Number($('venta_minima').value),
        existencia: Number($('existencia').value),
        ubicacion: $('ubicacion').value,
        activo: $('activo').value === 'true'
    };

    const res = await fetch(id ? `${API}/${id}` : API, {
        method: id ? 'PUT' : 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(body)
    });

    if (!res.ok) {
        const err = await res.json();
        alert(err.error);
        return;
    }

    limpiar();
    cargarProductos();
});

cargarUsuario();
cargarCatalogos();
cargarProductos();
