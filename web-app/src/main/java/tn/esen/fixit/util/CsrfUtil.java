package tn.esen.fixit.util;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

public final class CsrfUtil {

    public static final String KEY = "csrfToken";
    private static final SecureRandom RANDOM = new SecureRandom();

    private CsrfUtil() {}

    public static String token(HttpSession session) {
        String t = (String) session.getAttribute(KEY);
        return (t == null) ? regenerate(session) : t;
    }

    public static String regenerate(HttpSession session) {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        String t = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        session.setAttribute(KEY, t);
        return t;
    }

    public static boolean isValid(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        if (s == null) return false;
        String attendu = (String) s.getAttribute(KEY);
        String recu = req.getParameter("_csrf");
        if (attendu == null || recu == null) return false;
        return MessageDigest.isEqual(
                attendu.getBytes(StandardCharsets.UTF_8),
                recu.getBytes(StandardCharsets.UTF_8));
    }
}
