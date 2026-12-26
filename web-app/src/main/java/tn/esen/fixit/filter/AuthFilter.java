package tn.esen.fixit.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import tn.esen.fixit.service.NotificationService;
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        String path = req.getServletPath();

        if (estPublic(path)) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = req.getSession(false);
        Object userId = (session == null) ? null : session.getAttribute("userId");
        if (userId == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String role = (String) session.getAttribute("userRole");
        if (path.startsWith("/demandeur/") && !"DEMANDEUR".equals(role)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        if (path.startsWith("/admin/") && !"ADMIN".equals(role)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        if (path.startsWith("/technicien/") && !"TECHNICIEN".equals(role)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        if (path.startsWith("/admin/")) {
            NotificationService notificationService = new NotificationService();

            req.setAttribute(
                    "notifications",
                    notificationService.trouverNotificationsActives()
            );
        }
        chain.doFilter(request, response);
    }

    private boolean estPublic(String path) {
        return path.isEmpty()
                || path.equals("/")
                || path.equals("/login")
                || path.equals("/logout")
                || path.equals("/register")
                || path.equals("/admin/activer-compte")
                || path.startsWith("/css/")
                || path.startsWith("/assets/")
                || path.startsWith("/js/");
    }
}