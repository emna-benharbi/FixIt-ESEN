
package tn.esen.fixit.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.util.UUID;
import java.io.IOException;

@WebServlet("/admin/dashboard/*")
public class DashboardServlet extends HttpServlet {
    private static final String CSRF_SESSION_KEY = "csrfTokenUtilisateurs";
    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getPathInfo();

        // Afficher le formulaire d'attribution des droits ADMIN
        if ("/attribuer-droits".equals(path)) {

            preparerTokenCsrf(request);

            request.getRequestDispatcher(
                    "/WEB-INF/views/admin/attribuer-droits-admin.jsp"
            ).forward(request, response);

            return;
        }

        // Afficher le dashboard
        if (path == null || "/".equals(path)) {

            request.getRequestDispatcher(
                    "/WEB-INF/views/admin/dashboard.jsp"
            ).forward(request, response);

            return;
        }

        response.sendError(HttpServletResponse.SC_NOT_FOUND);
    }
    private void preparerTokenCsrf(HttpServletRequest request) {

        HttpSession session = request.getSession();

        String csrfToken = (String) session.getAttribute(CSRF_SESSION_KEY);

        if (csrfToken == null) {
            csrfToken = UUID.randomUUID().toString();

            session.setAttribute(CSRF_SESSION_KEY, csrfToken);
        }

        request.setAttribute("csrfToken", csrfToken);
    }
}
