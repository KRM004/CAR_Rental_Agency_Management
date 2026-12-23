package ma.uir.awd.dao;
import java.util.function.Supplier;
import ma.uir.awd.util.HibernateUtil;
public final class TransactionDaoImpl implements ITransactionDao {
    @Override public <T> T dansTransaction(Supplier<T> travail){return HibernateUtil.transaction(travail);}
}
