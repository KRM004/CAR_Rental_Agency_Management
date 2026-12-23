package ma.uir.awd.util;

import org.hibernate.*;
import org.hibernate.cfg.Configuration;
import java.util.function.Function;
import java.util.function.Supplier;

/** Une fabrique par application, une session par unité de travail. */
public final class HibernateUtil {
    private static volatile SessionFactory factory;
    private static final ThreadLocal<Session> COURANTE = new ThreadLocal<>();
    private HibernateUtil() {}

    public static synchronized SessionFactory getSessionFactory() {
        if (factory == null || factory.isClosed()) {
            Configuration cfg = new Configuration().configure();
            configurer(cfg,"hibernate.connection.url","AWD_DB_URL");
            configurer(cfg,"hibernate.connection.username","AWD_DB_USER");
            configurer(cfg,"hibernate.connection.password","AWD_DB_PASSWORD");
            configurer(cfg,"hibernate.dialect","AWD_DB_DIALECT");
            factory = cfg.buildSessionFactory(); // échec récupérable au prochain appel
        }
        return factory;
    }
    private static void configurer(Configuration cfg, String property, String env) {
        String value = System.getProperty(property);
        if(value == null) value = System.getenv(env);
        if(value != null) cfg.setProperty(property,value);
    }

    public static <T> T transaction(Supplier<T> travail) {
        if (COURANTE.get() != null) return travail.get();
        try (Session session = getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            COURANTE.set(session);
            try {
                T resultat = travail.get();
                tx.commit();
                return resultat;
            } catch (RuntimeException | Error e) {
                try { if (tx.isActive()) tx.rollback(); }
                catch (RuntimeException rollback) { e.addSuppressed(rollback); }
                throw e;
            } finally {
                COURANTE.remove();
            }
        }
    }
    public static <T> T session(Function<Session,T> travail) {
        Session session = COURANTE.get();
        if (session != null) return travail.apply(session);
        return transaction(() -> travail.apply(COURANTE.get()));
    }
    public static Session sessionTransactionnelle() {
        Session s=COURANTE.get();
        if(s==null) throw new IllegalStateException("Verrou hors transaction métier");
        return s;
    }
    /** À appeler à l'arrêt de Tomcat, après la fin des requêtes. */
    public static synchronized void fermer() {
        if(factory!=null) { factory.close(); factory=null; }
    }
}
