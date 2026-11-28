document.getElementById('formLogin').addEventListener('submit', async (e) => {
    e.preventDefault();
    const body = {
        correo: document.getElementById('correo').value,
        contrasena: document.getElementById('contrasena').value
    };

    const res = await fetch('/api/usuarios/login', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(body)
    });

    const data = await res.json();
    if (!res.ok) {
        alert(data.error);
        return;
    }

    localStorage.setItem('usuarioActivo', JSON.stringify(data));
    window.location.href = 'productos.html';
});
