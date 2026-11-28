# Sistema de Gestión para Ferretería

Aplicación web diseñada para administrar las operaciones diarias de una ferretería, incluyendo el control de inventario, catálogo de productos, compras a proveedores, ventas en mostrador y gestión de usuarios.

---

## ¿Cómo funciona el sistema?

El proyecto funciona bajo una arquitectura **API REST** desarrollada con **Spring Boot** y conectada a **MySQL**, acompañada de vistas web para operar cada módulo según el rol del usuario:

1. **Usuarios y Roles:** Permite dar de alta, editar y activar/desactivar cuentas (`Administrador`, `Cajero/Vendedor` y `Almacenista`). Los usuarios desactivados no pueden iniciar sesión ni registrar movimientos.
2. **Catálogos Base:** Administración de **Categorías**, **Proveedores** y **Clientes frecuentes** (en mostrador también se permiten ventas al público general sin cliente registrado).
3. **Productos e Inventario:** Cada producto está vinculado a una categoría y a un **único proveedor**. Se configura su modalidad de venta (**por pieza** o **por unidad de medida** como metros, kilos o litros), precio de proveedor, precio al público, **venta mínima** y existencia actual.
4. **Compras (Entradas):** El área de almacén selecciona un proveedor y registra la entrada únicamente de los productos que ese proveedor surte, sumando automáticamente las cantidades al inventario.
5. **Ventas (Salidas):** El mostrador registra ventas de productos activos validando en automático que haya stock suficiente y que se cumpla la cantidad mínima de venta. Al confirmar, se descuenta el inventario y se conserva el precio cobrado en ese momento.

---

## Control de Versiones (Rama de Trabajo)

* **Rama `dev`:** Es la rama principal de pruebas y desarrollo donde se encuentra la mayor parte del código funcional del sistema. Asegúrate de posicionarte en esta rama antes de ejecutar o probar el proyecto:
  ```bash
  git checkout dev
  ```

---

## Ejecución Rápida

1. Verifica que **MySQL** esté activo en el puerto `3306` (la base de datos `ferreteriaDB` se crea automáticamente al arrancar).
2. Ejecuta el proyecto desde tu IDE o con Maven:
   ```bash
   ./mvnw spring-boot:run
   ```
3. Abre tu navegador en `http://localhost:8080/login.html`.
   * **Credenciales iniciales de prueba:** `admin@ferreteria.com` / `admin123`

---

## Integrantes del Equipo

* **Reyes Casimiro Stanle** *(Lider de equipo)*
* **Aguilar Hernández Judith Desiree**
* **Merales Melgar Charbel Alexis**
* **Vergara Araizaga Miguel Angel**