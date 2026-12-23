package ma.uir.awd.model;

import javax.persistence.*;
import org.hibernate.proxy.HibernateProxy;

@MappedSuperclass
public abstract class BaseEntite {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    @Column(name="id")
    private Integer id;
    public Integer getId() { return id; }

    private static Class<?> type(Object o) {
        return o instanceof HibernateProxy p ? p.getHibernateLazyInitializer().getPersistentClass() : o.getClass();
    }
    private static Object identite(BaseEntite e) {
        return e instanceof HibernateProxy p ? p.getHibernateLazyInitializer().getIdentifier() : e.getId();
    }
    @Override public final boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BaseEntite e) || type(this) != type(e)) return false;
        Object i = identite(this);
        return i != null && i.equals(identite(e));
    }
    @Override public final int hashCode() { return type(this).hashCode(); }
}
