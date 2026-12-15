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

@WebServlet(name = "ProdutoServlet", urlPatterns = { "/ProductoServlet" })
public class ProductoServlet extends HttpServlet {
    private ProductoDAOImpl productoDAO;
    private CategoriaDAOImpl categoriaDAO;
    private static final int PAGE_SIZE = 12;
     Session sesion =  (Session)  HibernateUtil.getSessionFactory();
    @Override
    public void init() throws ServletException {
       
        ServletContext sc = getServletContext();
        productoDAO = (ProductoDAOImpl) sc.getAttribute("ProductoDAOImpl");
        categoriaDAO = (CategoriaDAOImpl) sc.getAttribute("CategoriaDAOImpl");
    }

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");

    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int page = Math.max(1, parseInt(request.getParameter("page"), 1));
        String q = request.getParameter("q");
        String catId = request.getParameter("categoria");
        String min = request.getParameter("min");
        String max = request.getParameter("max");

        List<Producto> ListaProductos;
        long total;

        if (q != null && !q.isBlank()) {
            ListaProductos = productoDAO.buscarNombre(q);
            total = ListaProductos.size();
            ListaProductos = paginar(ListaProductos, page);
        } else if (catId != null && !catId.isBlank()) {
            Categoria cat = categoriaDAO.buscarPorId(Integer.parseInt(catId));
            if (cat != null) {
                ListaProductos = productoDAO.buscarCategoria(cat);
                total = ListaProductos.size();
                ListaProductos = paginar(ListaProductos, page);
            } else {
                ListaProductos = allActivos();
                total = ListaProductos.size();
                ListaProductos = paginar(ListaProductos, page);
            }
        } else if (min != null || max != null) {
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

        request.setAttribute("productos", ListaProductos);
        request.setAttribute("categorias", findAll());
        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", (int)Math.ceil((double)total / PAGE_SIZE));
        request.setAttribute("q", q);
        request.setAttribute("selectedCat", catId);
        request.setAttribute("min", min);
        request.setAttribute("max", max);

    }
    public List<Categoria> findAll() {
    return sesion.createQuery("from Categoria order by nombre", Categoria.class).list();
    }

       private List<Producto> allActivos() {
        return productoDAO.buscarPrecioEntre(0, Double.MAX_VALUE);
    }

    private List<Producto> paginar(List<Producto> l, int p) {
        return l.stream().skip((p-1)*PAGE_SIZE).limit(PAGE_SIZE).collect(Collectors.toList());
    
    }

    private int parseInt(String s, int d) {
        try {
            return Integer.parseInt(s);
        } catch (Exception e) {
            return d;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // TODO Auto-generated method stub
        super.doPost(request, response);
    }

}
