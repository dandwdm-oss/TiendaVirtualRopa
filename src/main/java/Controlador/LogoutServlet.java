package Controlador;



import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet(name = "LogoutServlet", urlPatterns = {"/logout"})
public class LogoutServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req,
                          HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);

        if (session != null) {

            String token = (String) session.getAttribute("csrfToken");

            if (token == null || !token.equals(
                    req.getParameter("csrfToken"))) {

                resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }

            session.invalidate();
        }

        resp.sendRedirect(req.getContextPath() + "/login");
    }
}