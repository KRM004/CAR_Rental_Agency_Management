package ma.uir.awd.dao;
import ma.uir.awd.model.*;
import java.util.*;
import java.time.*;
public interface IModeleMLDao extends ICrudDao<ModeleML> {
    ModeleML dernier();
    int prochaineVersion();
}
