

package tn.esen.fixit.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tn.esen.fixit.model.Notification;
import tn.esen.fixit.service.NotificationService;

import java.io.IOException;
import java.util.List;

@WebServlet("/admin/notifications")
public class NotificationAdminServlet extends HttpServlet {

    private final NotificationService notificationService = new NotificationService();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        String statut = request.getParameter("statut");

        List<Notification> notifications =
                notificationService.trouverToutesLesNotifications();

        if (statut != null && !statut.isBlank()) {
            notifications = notifications.stream()
                    .filter(n -> statut.equals(String.valueOf(n.getStatut())))
                    .toList();
        }

        request.setAttribute("historiqueNotifications", notifications);

        request.getRequestDispatcher("/WEB-INF/views/admin/notifications.jsp")
                .forward(request, response);
    }
}

