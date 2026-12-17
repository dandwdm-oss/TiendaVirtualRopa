<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <base href="${pageContext.request.contextPath}/">
    <title>Pruebas servlets</title>
</head>
<body>

<h3>Resultado</h3>
<p>Usuario: ${sessionScope.usuario.email} (${sessionScope.rol})</p>
<p style="color:red">${error} ${sessionScope.errorCarrito}</p>
<p style="color:green">${mensaje}</p>
<p>
    Productos: ${productos.size()} | Categorias: ${categorias.size()} | Producto: ${producto.nombre} ${producto.precio}<br>
    Carrito: ${sessionScope.carrito.size()} productos | Total carrito: ${total}<br>
    Pedidos: ${pedidos.size()} | Pedido: ${pedido.id} ${pedido.estado} ${pedido.total} | Lineas: ${lineas.size()}
</p>
<hr>

<h3>Registro</h3>
<form action="RegistroServlet" method="post">
    <input name="nombre" placeholder="nombre">
    <input name="apellidos" placeholder="apellidos">
    <input name="email" placeholder="email">
    <input name="password" type="password" placeholder="contraseña">
    <input name="password2" type="password" placeholder="repetir contraseña">
    <button>Registrar</button>
</form>

<h3>Login</h3>
<form action="LoginServlet" method="post">
    <input name="email" placeholder="email">
    <input name="password" type="password" placeholder="contraseña">
    <button>Entrar</button>
</form>

<h3>Logout</h3>
<a href="LogoutServlet">Cerrar sesion</a>

<h3>Productos</h3>
<a href="ProductoServlet">Listado</a> |
<a href="ProductoServlet/1">Detalle 1</a> |
<a href="ProductoServlet?q=camiseta">Buscar camiseta</a> |
<a href="ProductoServlet?categoria=1">Categoria 1</a> |
<a href="ProductoServlet?min=20&max=50">Precio 20-50</a>

<h3>Carrito</h3>
<a href="CarritoServblet">Ver carrito</a> |
<a href="CarritoServblet/add/1?cantidad=2">Añadir producto 1</a> |
<a href="CarritoServblet/add/9">Añadir producto 9 (sin stock)</a> |
<a href="CarritoServblet/remove/1">Quitar producto 1</a> |
<a href="CarritoServblet/clear">Vaciar</a>
<form action="CarritoServblet/update/1" method="post">
    <input name="cantidad" value="3" size="3">
    <button>Cambiar cantidad producto 1</button>
</form>

<h3>Pedidos</h3>
<a href="PedidoServlet">Mis pedidos</a> |
<a href="PedidoServlet?id=1">Pedido 1</a> |
<a href="PedidoServlet?estado=PAGADO">Pagados (admin)</a>
<form action="PedidoServlet" method="post">
    <button>Confirmar compra</button>
</form>

</body>
</html>
