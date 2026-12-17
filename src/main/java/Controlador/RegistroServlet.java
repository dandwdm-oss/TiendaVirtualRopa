package Controlador;

import java.io.IOException;
import java.time.Instant;

import DAOimplement.UsuarioDAOImpl;
import Modelo.Usuario;
import Utilidades.PasswordUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet(name = "RegistroServlet", urlPatterns = { "/RegistroServlet" })
public class RegistroServlet extends HttpServlet {

    private UsuarioDAOImpl usuarioDAO;

    private static final String EMAIL_REGEX = "^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)*\\.[a-zA-Z]{2,}$";
    private static final int PASSWORD_MIN = 8;

    @Override
    public void init() throws ServletException {
        usuarioDAO = new UsuarioDAOImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // si ya esta logueado no tiene sentido registrarse
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("usuario") != null) {
            response.sendRedirect(request.getContextPath() + "/index.jsp");
            return;
        }

        request.getRequestDispatcher("/index.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        // datos del formulario
        String nombre = limpiar(request.getParameter("nombre"));
        String apellidos = limpiar(request.getParameter("apellidos"));
        String email = limpiar(request.getParameter("email")).toLowerCase();
        String password = request.getParameter("password");
        String password2 = request.getParameter("password2");

        // validacion de datos
        String error = validar(nombre, apellidos, email, password, password2);

        // comprobar que el email no este ya registrado
        if (error == null && usuarioDAO.buscarEmail(email) != null) {
            error = "Ya existe una cuenta con ese email";
        }

        if (error != null) {
            volverAlFormulario(request, response, error, nombre, apellidos, email);
            return;
        }

        // se crea el usuario con la contraseña cifrada, siempre como CLIENTE
        Usuario u = new Usuario(nombre, apellidos, email,
                PasswordUtil.cifrar(password), "CLIENTE", Instant.now());

        try {
            usuarioDAO.guardar(u);
        } catch (RuntimeException e) {
            // por si salta el unique del email
            volverAlFormulario(request, response, "No se ha podido completar el registro",
                    nombre, apellidos, email);
            return;
        }

        // registrado, al login
        response.sendRedirect(request.getContextPath() + "/LoginServlet?registro=ok");
    }

    private String validar(String nombre, String apellidos, String email,
            String password, String password2) {

        if (nombre.isEmpty() || apellidos.isEmpty() || email.isEmpty()
                || password == null || password.isEmpty()) {
            return "Todos los campos son obligatorios";
        }

        if (nombre.length() > 100) {
            return "El nombre no puede superar los 100 caracteres";
        }

        if (apellidos.length() > 150) {
            return "Los apellidos no pueden superar los 150 caracteres";
        }

        if (email.length() > 150 || !email.matches(EMAIL_REGEX)) {
            return "El email no es valido";
        }

        if (password.length() < PASSWORD_MIN) {
            return "La contraseña debe tener al menos " + PASSWORD_MIN + " caracteres";
        }

        if (!password.matches(".*[A-Za-z].*") || !password.matches(".*\\d.*")) {
            return "La contraseña debe tener al menos una letra y un numero";
        }

        if (!password.equals(password2)) {
            return "Las contraseñas no coinciden";
        }

        return null;
    }

    private void volverAlFormulario(HttpServletRequest request, HttpServletResponse response,
            String error, String nombre, String apellidos, String email)
            throws ServletException, IOException {

        // se devuelven los datos para no tener que escribirlos otra vez (la contraseña no)
        request.setAttribute("error", error);
        request.setAttribute("nombre", nombre);
        request.setAttribute("apellidos", apellidos);
        request.setAttribute("email", email);
        request.getRequestDispatcher("/index.jsp").forward(request, response);
    }

    private String limpiar(String s) {
        return s == null ? "" : s.trim();
    }
}
