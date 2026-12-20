package tn.esen.fixit.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import tn.esen.fixit.util.CsrfUtil;

    public abstract class BaseServlet extends HttpServlet {

        private static final String VUES = "/WEB-INF/views/";

        protected void render(HttpServletRequest req, HttpServletResponse resp, String vue)
                throws ServletException, IOException {
            HttpSession s = req.getSession();
            CsrfUtil.token(s);
            Object flash = s.getAttribute("flash");
            if (flash != null) {
                req.setAttribute("flash", flash);
                s.removeAttribute("flash");
            }
            req.getRequestDispatcher(VUES + vue).forward(req, resp);
        }

        protected void redirect(HttpServletRequest req, HttpServletResponse resp, String chemin) throws IOException {
            resp.sendRedirect(req.getContextPath() + chemin);
        }

        protected void flash(HttpServletRequest req, String message) {
            req.getSession().setAttribute("flash", message);
        }

        protected Long userId(HttpServletRequest req) {
            HttpSession s = req.getSession(false);
            return (s == null) ? null : (Long) s.getAttribute("userId");
        }

        protected boolean csrfInvalide(HttpServletRequest req, HttpServletResponse resp) throws IOException {
            if (!CsrfUtil.isValid(req)) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                return true;
            }
            return false;
        }
    }

