package Controlador;

import java.io.IOException;

import DAOimplement.UsuarioDAOImpl;
import Modelo.Usuario;
import Utilidades.PasswordUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet(name = "LoginServlet", urlPatterns = { "/LoginServlet" })
public class LoginServlet extends HttpServlet {

    private UsuarioDAOImpl usuarioDAO;

    // 30 minutos de inactividad
    private static final int TIEMPO_SESION = 30 * 60;

    @Override
    public void init() throws ServletException {
        usuarioDAO = new UsuarioDAOImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // si ya hay sesion iniciada se manda a la tienda
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("usuario") != null) {
            redirigirSegunRol(request, response, (Usuario) session.getAttribute("usuario"));
            return;
        }

        if ("ok".equals(request.getParameter("registro"))) {
            request.setAttribute("mensaje", "Registro completado, ya puedes iniciar sesion");
        }

        request.getRequestDispatcher("/index.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String email = request.getParameter("email");
        String password = request.getParameter("password");

        if (email == null || email.isBlank() || password == null || password.isEmpty()) {
            error(request, response, "Introduce el email y la contraseña", email);
            return;
        }

        email = email.trim().toLowerCase();

        // buscar usuario y comprobar contraseña cifrada
        Usuario u = usuarioDAO.buscarEmail(email);

        if (u == null || !PasswordUtil.comprobar(password, u.getPassword())) {
            // mismo mensaje en los dos casos para no dar pistas
            error(request, response, "Email o contraseña incorrectos", email);
            return;
        }

        // se guarda el carrito que hubiera antes de loguearse
        HttpSession anterior = request.getSession(false);
        Object carrito = null;

        if (anterior != null) {
            carrito = anterior.getAttribute("carrito");
            // nueva sesion para evitar fijacion de sesion
            anterior.invalidate();
        }

        HttpSession session = request.getSession(true);
        session.setMaxInactiveInterval(TIEMPO_SESION);
        session.setAttribute("usuario", u);
        session.setAttribute("rol", u.getRol());

        if (carrito != null) {
            session.setAttribute("carrito", carrito);
        }

        redirigirSegunRol(request, response, u);
    }

    private void redirigirSegunRol(HttpServletRequest request, HttpServletResponse response, Usuario u)
            throws IOException {

        // de momento admin y cliente vuelven al index de pruebas
        response.sendRedirect(request.getContextPath() + "/index.jsp");
    }

    private void error(HttpServletRequest request, HttpServletResponse response, String error, String email)
            throws ServletException, IOException {

        request.setAttribute("error", error);
        request.setAttribute("email", email);
        request.getRequestDispatcher("/index.jsp").forward(request, response);
    }
}
