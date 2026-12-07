package tn.esen.fixit.util;

import jakarta.persistence.*;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.function.Function;

/** Fabrique unique d'EntityManager (exigence de l'énoncé : une seule fabrique). */
public final class JpaUtil {
    private static final EntityManagerFactory EMF = creer();

    private JpaUtil() {}

    private static EntityManagerFactory creer() {
        // Identifiants lus dans db.properties (fichier local, non versionné)
        Map<String, Object> config = new HashMap<>();
        try (InputStream in = JpaUtil.class.getResourceAsStream("/db.properties")) {
            if (in == null) {
                throw new IllegalStateException(
                        "db.properties introuvable : copier db.properties.example en db.properties dans src/main/resources");
            }
            Properties p = new Properties();
            p.load(in);
            p.forEach((k, v) -> config.put(k.toString(), v));
        } catch (IOException e) {
            throw new IllegalStateException("Lecture de db.properties impossible", e);
        }
        return Persistence.createEntityManagerFactory("fixitPU", config);
    }

    /** Un EntityManager par opération. */
    public static EntityManager em() { return EMF.createEntityManager(); }

    /** Exécute un traitement dans une transaction (commit, ou rollback en cas d'erreur). */
    public static <T> T tx(Function<EntityManager, T> work) {
        EntityManager em = em();
        EntityTransaction t = em.getTransaction();
        try {
            t.begin();
            T result = work.apply(em);
            t.commit();
            return result;
        } catch (RuntimeException e) {
            if (t.isActive()) t.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public static void close() { if (EMF.isOpen()) EMF.close(); }
}