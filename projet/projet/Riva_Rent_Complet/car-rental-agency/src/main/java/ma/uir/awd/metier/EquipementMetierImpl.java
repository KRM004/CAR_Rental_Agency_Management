package ma.uir.awd.metier;
import ma.uir.awd.dao.IEquipementDao;
import ma.uir.awd.model.Equipement;
import java.util.List;
public final class EquipementMetierImpl implements IEquipementMetier {
    private final IEquipementDao dao;
    public EquipementMetierImpl(IEquipementDao dao){this.dao=dao;}
    @Override public List<Equipement> lister(){return dao.findDisponibles();}
}
