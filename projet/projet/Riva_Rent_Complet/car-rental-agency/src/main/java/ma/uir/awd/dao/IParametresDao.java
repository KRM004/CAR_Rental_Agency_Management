package ma.uir.awd.dao;
import ma.uir.awd.model.*;
import java.util.*;
import java.time.*;
public interface IParametresDao extends ICrudDao<Parametres> {
    Parametres lockConfiguration();
}
