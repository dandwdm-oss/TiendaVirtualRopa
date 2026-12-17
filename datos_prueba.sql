-- datos de prueba para tienda_virtual
-- ejecutar despues del script que crea las tablas
--
-- usuarios de prueba:
--   admin@tienda.com  / Admin1234   (ADMIN)
--   laura@correo.com  / Cliente123  (CLIENTE)
--   carlos@correo.com / Cliente123  (CLIENTE)
--   marta@correo.com  / Cliente123  (CLIENTE)
--
-- las contraseñas estan cifradas con PasswordUtil (PBKDF2), si se cambian hay que
-- generarlas otra vez con PasswordUtil.cifrar() o registrarse desde la web

USE tienda_virtual;

SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE linea_pedido;
TRUNCATE TABLE pedido;
TRUNCATE TABLE producto;
TRUNCATE TABLE categoria;
TRUNCATE TABLE usuario;
SET FOREIGN_KEY_CHECKS = 1;

-- usuarios
INSERT INTO usuario (id, nombre, apellidos, email, password, rol, fecha_registro) VALUES
  (1, 'Admin', 'Tienda', 'admin@tienda.com', '65536:AU43P4+6MkGqMUXVu5s2ww==:QqnjJwVTcoryNhu/j02zSbzjiaAUutebLM67DIFk6oU=', 'ADMIN', '2026-10-01 09:00:00'),
  (2, 'Laura', 'García López', 'laura@correo.com', '65536:mgVxJxzpSHU6bGNzhgwfkQ==:LUPjgdz3F0AfUaWigsw7/1v5H7Aor+DLlCeAFwI4FV4=', 'CLIENTE', '2026-10-15 17:22:00'),
  (3, 'Carlos', 'Martínez Ruiz', 'carlos@correo.com', '65536:7PoMTyWn7NPTUUYkrnnWmg==:sVDQG1xRKKZ5mcpJxzZ1sHOJ3pG4kikLyBCrxmbIVrY=', 'CLIENTE', '2026-11-02 11:05:00'),
  (4, 'Marta', 'Sánchez Gil', 'marta@correo.com', '65536:M41mD4zS0NZpvzwsOPWU3A==:8GpojMLfx7hUBXVmM0cQUyNsF8zkUwJCAQEj8hIS73U=', 'CLIENTE', '2026-12-03 20:48:00');

-- categorias
INSERT INTO categoria (id, nombre) VALUES
  (1, 'Camisetas'),
  (2, 'Pantalones'),
  (3, 'Sudaderas'),
  (4, 'Chaquetas'),
  (5, 'Vestidos'),
  (6, 'Calzado'),
  (7, 'Accesorios');

-- productos (el 7 y el 19 tienen poco stock y el 9 esta agotado, para probar errores de stock)
INSERT INTO producto (id, nombre, descripcion, precio, stock, imagen, categoria) VALUES
  (1, 'Camiseta básica blanca', 'Camiseta de algodón 100% de manga corta, corte regular.', 12.99, 50, 'img/productos/camiseta-blanca.jpg', 1),
  (2, 'Camiseta básica negra', 'Camiseta de algodón 100% de manga corta, corte regular.', 12.99, 45, 'img/productos/camiseta-negra.jpg', 1),
  (3, 'Camiseta estampada vintage', 'Camiseta con estampado frontal de estilo retro.', 19.95, 20, 'img/productos/camiseta-vintage.jpg', 1),
  (4, 'Polo piqué azul marino', 'Polo de punto piqué con cuello y tapeta de dos botones.', 24.90, 15, 'img/productos/polo-marino.jpg', 1),
  (5, 'Vaquero slim fit', 'Pantalón vaquero elástico de corte ajustado, lavado medio.', 39.95, 30, 'img/productos/vaquero-slim.jpg', 2),
  (6, 'Pantalón chino beige', 'Pantalón chino de algodón con bolsillos laterales.', 34.50, 25, 'img/productos/chino-beige.jpg', 2),
  (7, 'Jogger deportivo gris', 'Pantalón jogger de felpa con puños en el tobillo.', 29.99, 2, 'img/productos/jogger-gris.jpg', 2),
  (8, 'Sudadera con capucha negra', 'Sudadera de felpa perchada con capucha y bolsillo canguro.', 39.90, 18, 'img/productos/sudadera-capucha.jpg', 3),
  (9, 'Sudadera cuello redondo verde', 'Sudadera básica de cuello redondo y puños elásticos.', 34.90, 0, 'img/productos/sudadera-verde.jpg', 3),
  (10, 'Chaqueta vaquera', 'Chaqueta denim clásica con botones metálicos.', 59.95, 10, 'img/productos/chaqueta-vaquera.jpg', 4),
  (11, 'Cazadora de cuero sintético', 'Cazadora biker de polipiel con cremalleras.', 89.00, 5, 'img/productos/cazadora-cuero.jpg', 4),
  (12, 'Abrigo de paño largo', 'Abrigo de paño de lana con solapa y cierre de botones.', 129.00, 3, 'img/productos/abrigo-pano.jpg', 4),
  (13, 'Vestido midi floral', 'Vestido midi de viscosa con estampado de flores.', 45.00, 12, 'img/productos/vestido-floral.jpg', 5),
  (14, 'Vestido negro de punto', 'Vestido ajustado de punto con manga larga.', 39.99, 8, 'img/productos/vestido-punto.jpg', 5),
  (15, 'Zapatillas urbanas blancas', 'Zapatillas de piel sintética con suela de goma.', 64.95, 20, 'img/productos/zapatillas-blancas.jpg', 6),
  (16, 'Botines de piel marrón', 'Botines de piel con cremallera lateral y tacón bajo.', 89.95, 6, 'img/productos/botines-marron.jpg', 6),
  (17, 'Gorra de béisbol', 'Gorra de algodón con cierre ajustable.', 14.99, 40, 'img/productos/gorra.jpg', 7),
  (18, 'Bufanda de lana', 'Bufanda larga de lana con flecos.', 19.99, 25, 'img/productos/bufanda.jpg', 7),
  (19, 'Cinturón de piel', 'Cinturón de piel con hebilla metálica.', 24.95, 1, 'img/productos/cinturon.jpg', 7);

-- pedidos (uno de cada estado)
INSERT INTO pedido (id, id_usuario, fecha, total, estado) VALUES
  (1, 2, '2026-11-20 10:15:00', 65.93, 'ENTREGADO'),
  (2, 2, '2026-12-05 18:40:00', 64.99, 'ENVIADO'),
  (3, 3, '2026-12-01 12:00:00', 104.85, 'PAGADO'),
  (4, 3, '2026-12-10 09:30:00', 89.00, 'CANCELADO'),
  (5, 4, '2026-12-15 20:05:00', 54.89, 'PENDIENTE');

-- lineas de pedido
INSERT INTO linea_pedido (id, id_pedido, id_producto, cantidad, precio_unitario) VALUES
  (1, 1, 1, 2, 12.99),
  (2, 1, 5, 1, 39.95),
  (3, 2, 13, 1, 45.00),
  (4, 2, 18, 1, 19.99),
  (5, 3, 8, 1, 39.90),
  (6, 3, 15, 1, 64.95),
  (7, 4, 11, 1, 89.00),
  (8, 5, 3, 2, 19.95),
  (9, 5, 17, 1, 14.99);
