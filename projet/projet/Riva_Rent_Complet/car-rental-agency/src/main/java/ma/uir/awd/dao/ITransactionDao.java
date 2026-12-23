package ma.uir.awd.dao;
import java.util.function.Supplier;
public interface ITransactionDao { <T> T dansTransaction(Supplier<T> travail); }
