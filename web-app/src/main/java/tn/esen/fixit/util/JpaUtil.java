package tn.esen.fixit.util;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.function.Function;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Enumeration;
/**
 * Fabrique unique d'EntityManager.
 * Les identifiants sont lus depuis db.properties.
 */
public final class JpaUtil {

    private static final EntityManagerFactory EMF = creer();

    private JpaUtil() {
    }

    /**
     * Création de l'EntityManagerFactory.
     */
    private static EntityManagerFactory creer() {

        Map<String, Object> config = new HashMap<>();

        try (InputStream in =
                     JpaUtil.class.getResourceAsStream("/db.properties")) {

            if (in == null) {
                throw new IllegalStateException(
                        "db.properties introuvable : copier db.properties.example "
                                + "en db.properties dans src/main/resources"
                );
            }

            Properties p = new Properties();
            p.load(in);

            p.forEach((k, v) ->
                    config.put(k.toString(), v)
            );

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Lecture de db.properties impossible", e
            );
        }

        return Persistence.createEntityManagerFactory(
                "fixitPU", config
        );
    }

    /**
     * Crée un EntityManager pour une opération.
     */
    public static EntityManager em() {

        if (!EMF.isOpen()) {
            throw new IllegalStateException(
                    "La fabrique JPA est fermée."
            );
        }

        return EMF.createEntityManager();
    }

    /**
     * Exécute une opération dans une transaction.
     * Commit en cas de succès, rollback en cas d'erreur.
     */
    public static <T> T tx(Function<EntityManager, T> work) {

        if (work == null) {
            throw new IllegalArgumentException(
                    "Le traitement ne peut pas être null."
            );
        }

        EntityManager em = em();
        EntityTransaction transaction = em.getTransaction();

        RuntimeException erreur = null;

        try {
            transaction.begin();

            T result = work.apply(em);

            transaction.commit();

            return result;

        } catch (RuntimeException e) {

            erreur = e;

            if (transaction.isActive()) {
                try {
                    transaction.rollback();

                } catch (RuntimeException rollbackError) {
                    e.addSuppressed(rollbackError);
                }
            }

            throw e;

        } finally {

            try {
                if (em.isOpen()) {
                    em.close();
                }

            } catch (RuntimeException closeError) {

                if (erreur != null) {
                    erreur.addSuppressed(closeError);
                } else {
                    throw closeError;
                }
            }
        }
    }

    public static void close() {
        if (EMF.isOpen()) {
            EMF.close();
        }

        Enumeration<Driver> drivers = DriverManager.getDrivers();
        while (drivers.hasMoreElements()) {
            Driver driver = drivers.nextElement();

            if (driver.getClass().getName().equals("org.postgresql.Driver")
                    && driver.getClass().getClassLoader() == JpaUtil.class.getClassLoader()) {
                try {
                    DriverManager.deregisterDriver(driver);
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}
