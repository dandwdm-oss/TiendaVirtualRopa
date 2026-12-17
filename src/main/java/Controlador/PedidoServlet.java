package Controlador;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.proxy.HibernateProxy;

import DAOimplement.LineaPedidoDAOImpl;
import DAOimplement.PedidoDAOImpl;
import DAOimplement.ProductoDAOImpl;
import Modelo.LineaPedido;
import Modelo.Pedido;
import Modelo.Producto;
import Modelo.Usuario;
import Utilidades.HibernateUtil;
import jakarta.persistence.LockModeType;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet(name = "PedidoServlet", urlPatterns = { "/PedidoServlet" })
public class PedidoServlet extends HttpServlet {

    private PedidoDAOImpl pedidoDAO;
    private LineaPedidoDAOImpl lineaPedidoDAO;
    private ProductoDAOImpl productoDAO;

    private static final List<String> ESTADOS =
            List.of("PENDIENTE", "PAGADO", "ENVIADO", "ENTREGADO", "CANCELADO");

    @Override
    public void init() throws ServletException {
        pedidoDAO = new PedidoDAOImpl();
        lineaPedidoDAO = new LineaPedidoDAOImpl();
        productoDAO = new ProductoDAOImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // solo usuarios logueados
        Usuario u = usuarioLogueado(request);
        if (u == null) {
            response.sendRedirect(request.getContextPath() + "/LoginServlet");
            return;
        }

        String id = request.getParameter("id");

        if (id != null && !id.isBlank()) {
            detalle(request, response, u, id);
        } else {
            listado(request, response, u);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        Usuario u = usuarioLogueado(request);
        if (u == null) {
            response.sendRedirect(request.getContextPath() + "/LoginServlet");
            return;
        }

        // el post es para confirmar la compra del carrito
        confirmar(request, response, u);
    }

    // listado de pedidos
    private void listado(HttpServletRequest request, HttpServletResponse response, Usuario u)
            throws ServletException, IOException {

        String estado = request.getParameter("estado");
        List<Pedido> pedidos;

        // el admin puede filtrar todos los pedidos por estado, el cliente solo ve los suyos
        if (esAdmin(u) && estado != null && ESTADOS.contains(estado)) {
            pedidos = pedidoDAO.buscarEstado(estado);
        } else {
            pedidos = pedidoDAO.buscarUsuario(u);
        }

        request.setAttribute("pedidos", pedidos);
        request.setAttribute("estados", ESTADOS);
        request.setAttribute("selectedEstado", estado);
        request.getRequestDispatcher("/index.jsp").forward(request, response);
    }

    // detalle de un pedido con sus lineas
    private void detalle(HttpServletRequest request, HttpServletResponse response, Usuario u, String idTexto)
            throws ServletException, IOException {

        int id;
        try {
            id = Integer.parseInt(idTexto);
        } catch (NumberFormatException e) {
            error(request, response, "Id de pedido no valido");
            return;
        }

        Pedido p = pedidoDAO.buscarID(id).orElse(null);
        if (p == null) {
            error(request, response, "No existe el pedido " + id);
            return;
        }

        // un cliente no puede ver pedidos de otro
        if (!esAdmin(u)) {
            boolean esSuyo = pedidoDAO.buscarUsuario(u).stream()
                    .anyMatch(ped -> ped.getId().equals(p.getId()));

            if (!esSuyo) {
                error(request, response, "No tienes permiso para ver ese pedido");
                return;
            }
        }

        List<LineaPedido> lineas = lineaPedidoDAO.buscarPedido(p);

        // el producto de la linea es lazy, se carga para poder mostrarlo en la vista
        for (LineaPedido l : lineas) {
            Integer idProducto = idProducto(l);
            if (idProducto != null) {
                productoDAO.buscarID(idProducto).ifPresent(l::setIdProducto);
            }
        }

        if ("1".equals(request.getParameter("ok"))) {
            request.setAttribute("mensaje", "Compra realizada correctamente");
        }

        request.setAttribute("pedido", p);
        request.setAttribute("lineas", lineas);
        request.getRequestDispatcher("/index.jsp").forward(request, response);
    }

    // simulacion de compra: crea el pedido, las lineas y baja el stock en una sola transaccion
    @SuppressWarnings("unchecked")
    private void confirmar(HttpServletRequest request, HttpServletResponse response, Usuario u)
            throws IOException {

        HttpSession httpSession = request.getSession();
        Map<Integer, CarritoServlet.Item> carrito =
                (Map<Integer, CarritoServlet.Item>) httpSession.getAttribute("carrito");

        if (carrito == null || carrito.isEmpty()) {
            httpSession.setAttribute("errorCarrito", "El carrito esta vacio");
            response.sendRedirect(request.getContextPath() + "/CarritoServblet");
            return;
        }

        Pedido pedido;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            Transaction tx = session.beginTransaction();

            try {
                Usuario usuario = session.getReference(Usuario.class, u.getId());
                pedido = new Pedido(usuario, Instant.now(), BigDecimal.ZERO, "PAGADO");

                BigDecimal total = BigDecimal.ZERO;
                List<LineaPedido> lineas = new ArrayList<>();

                for (CarritoServlet.Item item : carrito.values()) {

                    // se bloquea la fila para que nadie toque el stock a la vez
                    Producto p = session.find(Producto.class, item.prod.getId(), LockModeType.PESSIMISTIC_WRITE);

                    if (p == null) {
                        throw new IllegalStateException("Un producto del carrito ya no existe");
                    }

                    if (p.getStock() < item.cant) {
                        throw new IllegalStateException("No hay stock suficiente de " + p.getNombre()
                                + " (quedan " + p.getStock() + ")");
                    }

                    // bajar stock, al estar en la sesion se actualiza en el commit
                    p.setStock(p.getStock() - item.cant);

                    // precio actual de la bd, no el que se guardo en el carrito
                    BigDecimal precio = p.getPrecio();
                    total = total.add(precio.multiply(BigDecimal.valueOf(item.cant)));

                    lineas.add(new LineaPedido(pedido, p, item.cant, precio));
                }

                pedido.setTotal(total);
                session.persist(pedido);

                for (LineaPedido l : lineas) {
                    session.persist(l);
                }

                tx.commit();

            } catch (IllegalStateException e) {

                if (tx.isActive()) {
                    tx.rollback();
                }

                // no se ha comprado nada, se vuelve al carrito con el error
                httpSession.setAttribute("errorCarrito", e.getMessage());
                response.sendRedirect(request.getContextPath() + "/CarritoServblet");
                return;

            } catch (RuntimeException e) {

                if (tx.isActive()) {
                    tx.rollback();
                }

                throw e;
            }
        }

        // compra hecha, se vacia el carrito
        carrito.clear();
        httpSession.removeAttribute("errorCarrito");

        response.sendRedirect(request.getContextPath() + "/PedidoServlet?id=" + pedido.getId() + "&ok=1");
    }

    private void error(HttpServletRequest request, HttpServletResponse response, String error)
            throws ServletException, IOException {
        request.setAttribute("error", error);
        request.getRequestDispatcher("/index.jsp").forward(request, response);
    }

    private Usuario usuarioLogueado(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session == null ? null : (Usuario) session.getAttribute("usuario");
    }

    private boolean esAdmin(Usuario u) {
        return "ADMIN".equals(u.getRol());
    }

    // saca el id del producto sin inicializar el proxy (la sesion ya esta cerrada)
    private Integer idProducto(LineaPedido l) {
        Object prod = l.getIdProducto();

        if (prod == null) {
            return null;
        }

        if (prod instanceof HibernateProxy proxy) {
            return (Integer) proxy.getHibernateLazyInitializer().getIdentifier();
        }

        return ((Producto) prod).getId();
    }
}
