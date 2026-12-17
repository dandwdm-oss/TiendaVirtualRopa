package Controlador;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;


import DAOimplement.ProductoDAOImpl;
import Modelo.Producto;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet (name =   "CarritoServlet" ,urlPatterns = {"/CarritoServblet", "/CarritoServblet/*"})
public class CarritoServlet extends HttpServlet {


  private ProductoDAOImpl productoDAO;

    @Override public void init() throws ServletException {
        productoDAO = (ProductoDAOImpl) getServletContext().getAttribute("productoDAO");
        if (productoDAO == null) productoDAO = new ProductoDAOImpl();
    }

    @SuppressWarnings("unchecked")
    private Map<Integer, Item> carrito(HttpSession s) {
        Map<Integer, Item> c = (Map<Integer, Item>) s.getAttribute("carrito");
        if (c == null) { c = new LinkedHashMap<>(); s.setAttribute("carrito", c); }
        return c;
    }

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getPathInfo();
        if (action == null || action.equals("/")) ver(req, resp);
        else if (action.startsWith("/add/")) add(req, resp, action);
        else if (action.startsWith("/remove/")) remove(req, resp, action);
        else if (action.equals("/clear")) clear(req, resp);
        else resp.sendError(404);
    }

    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        if (req.getPathInfo() != null && req.getPathInfo().startsWith("/update/")) {
            update(req, resp);
        } else resp.sendError(404);
    }

    private void ver(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Map<Integer, Item> c = carrito(req.getSession());
        BigDecimal total = c.values().stream().map(Item::subtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        req.setAttribute("items", c.values());
        req.setAttribute("total", total);
        req.getRequestDispatcher("/index.jsp").forward(req, resp);
    }

    private void add(HttpServletRequest req, HttpServletResponse resp, String action)
            throws IOException {
        int id = Integer.parseInt(action.substring(5));
        int cant = Math.max(1, parseInt(req.getParameter("cantidad"), 1));
        Producto p = productoDAO.buscarID(id).orElse(null);
        if (p == null || p.getStock() < cant) {
            resp.sendRedirect(req.getHeader("Referer") != null ? req.getHeader("Referer") : req.getContextPath() + "/index.jsp");
            return;
        }
        Map<Integer, Item> c = carrito(req.getSession(true));
        c.merge(id, new Item(p, cant), (old, nw) -> {
            old.cant = Math.min(old.cant + nw.cant, p.getStock());
            return old;
        });
        resp.sendRedirect(req.getHeader("Referer") != null ? req.getHeader("Referer") : req.getContextPath() + "/index.jsp");
    }

    private void update(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        int id = Integer.parseInt(req.getPathInfo().substring(8));
        int cant = Math.max(0, parseInt(req.getParameter("cantidad"), 0));
        Map<Integer, Item> c = carrito(req.getSession());
        if (cant == 0) c.remove(id);
        else if (c.containsKey(id)) c.get(id).cant = Math.min(cant, c.get(id).prod.getStock());

        boolean ajax = "XMLHttpRequest".equals(req.getHeader("X-Requested-With"));
        if (ajax) {
            BigDecimal tot = c.values().stream().map(Item::subtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
            resp.setContentType("application/json");
            resp.getWriter().write("{\"ok\":true,\"total\":\"" + tot + "\"}");
        } else resp.sendRedirect(req.getContextPath() + "/CarritoServblet");
    }

    private void remove(HttpServletRequest req, HttpServletResponse resp, String action)
            throws IOException { carrito(req.getSession()).remove(Integer.parseInt(action.substring(8))); resp.sendRedirect(req.getContextPath() + "/CarritoServblet"); }

    private void clear(HttpServletRequest req, HttpServletResponse resp)
            throws IOException { carrito(req.getSession()).clear(); resp.sendRedirect(req.getContextPath() + "/CarritoServblet"); }

    private int parseInt(String s, int d) { try { return Integer.parseInt(s); } catch (Exception e) { return d; } }

    static class Item {
        final Producto prod; int cant;
        Item(Producto p, int c) { prod = p; cant = c; }
        BigDecimal subtotal() { return prod.getPrecio().multiply(BigDecimal.valueOf(cant)); }
    }

    
}
