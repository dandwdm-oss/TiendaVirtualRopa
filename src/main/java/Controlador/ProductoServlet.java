package Controlador;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

import org.hibernate.Session;

import DAOimplement.CategoriaDAOImpl;
import DAOimplement.ProductoDAOImpl;
import Modelo.Categoria;
import Modelo.Producto;
import Utilidades.HibernateUtil;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet(name = "ProdutoServlet", urlPatterns = { "/ProductoServlet", "/ProductoServlet/*" })
public class ProductoServlet extends HttpServlet {
    private ProductoDAOImpl productoDAO;
    private CategoriaDAOImpl categoriaDAO;
    private static final int PAGE_SIZE = 12;

    @Override
    public void init() throws ServletException {

        ServletContext sc = getServletContext();
        productoDAO = (ProductoDAOImpl) sc.getAttribute("ProductoDAOImpl");
        categoriaDAO = (CategoriaDAOImpl) sc.getAttribute("CategoriaDAOImpl");

        // si no estan en el contexto se crean
        if (productoDAO == null) productoDAO = new ProductoDAOImpl();
        if (categoriaDAO == null) categoriaDAO = new CategoriaDAOImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // info del path 
        String path = request.getPathInfo();

        // detalle de un producto 
        if (path != null && !path.equals("/")) {

            int id;
            try {
                id = Integer.parseInt(path.substring(1)); // extraer el ID
            } catch (Exception e) {
                request.setAttribute("error", "Id de producto no valido");
                request.getRequestDispatcher("/index.jsp").forward(request, response);
                return;
            }

            // sacar producto por id 
            Producto p = productoDAO.buscarID(id).orElse(null);
            if (p == null) {
                request.setAttribute("error", "No existe el producto " + id); // si no sale mismo error
                request.getRequestDispatcher("/index.jsp").forward(request, response);
                return;
            }

            // pasar producto a la vista 
            request.setAttribute("producto", p);
            request.getRequestDispatcher("/index.jsp").forward(request, response);
            return;

        }

        // listado de productos
        int page = Math.max(1, parseInt(request.getParameter("page"), 1));
        String q = request.getParameter("q");
        String catId = request.getParameter("categoria");
        String min = request.getParameter("min");
        String max = request.getParameter("max");

        List<Producto> ListaProductos;
        long total; // total sin paginar 

        if (q != null && !q.isBlank()) {
            
            //busqueda por nombre 

            ListaProductos = productoDAO.buscarNombre(q);
            total = ListaProductos.size();
            ListaProductos = paginar(ListaProductos, page); // se pagina 

        } else if (catId != null && !catId.isBlank()) {


            // filtro por categoria
            Categoria cat = categoriaDAO.buscarPorId(Integer.parseInt(catId));
            if (cat != null) {
                ListaProductos = productoDAO.buscarCategoria(cat);
                total = ListaProductos.size();
                ListaProductos = paginar(ListaProductos, page);
            } else {

                // no encuentra fallback a lista completa
                ListaProductos = allActivos();
                total = ListaProductos.size();
                ListaProductos = paginar(ListaProductos, page);
            }
        } else if (min != null || max != null) {


            // filtrado por rango de precio 
            double mn = min != null ? Double.parseDouble(min) : 0;
            double mx = max != null ? Double.parseDouble(max) : Double.MAX_VALUE;
            ListaProductos = productoDAO.buscarPrecioEntre(mn, mx);
            total = ListaProductos.size();
            ListaProductos = paginar(ListaProductos, page);
        } else {
            ListaProductos = allActivos();
            total = ListaProductos.size();
            ListaProductos = paginar(ListaProductos, page);
        }


        // atributos para la vista en jsp
        request.setAttribute("productos", ListaProductos);
        request.setAttribute("categorias", encontrarTodos());
        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", (int) Math.ceil((double) total / PAGE_SIZE));
        request.setAttribute("q", q);
        request.setAttribute("selectedCat", catId);
        request.setAttribute("min", min);
        request.setAttribute("max", max);
        request.getRequestDispatcher("/index.jsp").forward(request, response);

    }

    public List<Categoria> encontrarTodos() {
        return categoriaDAO.listar();
    }

    private List<Producto> allActivos() {
        return productoDAO.buscarPrecioEntre(0, Double.MAX_VALUE);
    }

    private List<Producto> paginar(List<Producto> l, int p) {
        return l.stream().skip((p - 1) * PAGE_SIZE).limit(PAGE_SIZE).collect(Collectors.toList());

    }

    private int parseInt(String s, int d) {
        try {
            return Integer.parseInt(s);
        } catch (Exception e) {
            return d;
        }
    }

}
