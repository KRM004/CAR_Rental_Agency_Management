package ma.uir.awd.metier;
import ma.uir.awd.dao.*;
import ma.uir.awd.model.*;
import ma.uir.awd.metier.ml.*;
import org.tribuo.*;
import org.tribuo.classification.*;
import org.tribuo.classification.dtree.CARTClassificationTrainer;
import org.tribuo.impl.ArrayExample;
import org.tribuo.provenance.SimpleDataSourceProvenance;
import java.util.*;
import java.time.*;
import java.io.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.logging.Logger;

public final class MLMetierImpl implements IMLMetier {
    private static final Logger LOG=Logger.getLogger(MLMetierImpl.class.getName());
    private static final String RETARD="RETARD",ATEMPS="A_TEMPS";
    private static final LabelFactory LABELS=new LabelFactory();
    private final IModeleMLDao modeles;private final ILocationDao locations;private final IReservationDao reservations;
    private final ITransactionDao tx;private final Acces acces;private final Clock clock;
    private record Actif(Model<Label> model,InfoModele info){}
    private volatile Actif actif;
    private volatile boolean charge;
    public MLMetierImpl(IModeleMLDao m,ILocationDao l,IReservationDao r,IUtilisateurDao u,ITransactionDao tx,Clock c){
        modeles=m;locations=l;reservations=r;acces=new Acces(u);this.tx=tx;clock=c;}
    @Override public synchronized void chargerAuDemarrage(){
        if(charge)return;
        ModeleML enBase=modeles.dernier();
        if(enBase!=null){
            try(ByteArrayInputStream stream=new ByteArrayInputStream(enBase.getModele())){
                Model<Label> model=Model.deserializeFromStream(stream).castModel(Label.class);
                actif=new Actif(model,info(enBase));
            }catch(IOException|RuntimeException e){
                LOG.warning("Le dernier modèle n'est pas lisible ; réentraînement administrateur nécessaire.");
            }
        }
        charge=true;
    }
    private void charger(){if(!charge)chargerAuDemarrage();}
    private static InfoModele info(ModeleML e){return new InfoModele(true,e.getVersion(),e.getDateEntrainement(),e.getMetriques());}
    @Override public InfoModele consulter(Integer aid){acces.exiger(aid,Role.ADMIN);charger();Actif a=actif;return a==null?InfoModele.absent():a.info();}
    @Override public synchronized InfoModele entrainer(Integer aid){
        acces.exiger(aid,Role.ADMIN);
        LocalDateTime maintenant=LocalDateTime.now(clock);
        List<HistoriqueLocation> data=locations.findHistorique().stream().filter(h->h.retour().isBefore(maintenant)).toList();
        if(data.size()<20)throw ErreurMetier.conflit("error.ml.insufficient");
        PartitionChronologique split=PartitionChronologique.diviser(data);
        long positifs=split.train().stream().filter(HistoriqueLocation::enRetard).count();
        if(split.train().size()<10||split.test().isEmpty()||positifs==0||positifs==split.train().size())
            throw ErreurMetier.conflit("error.ml.insufficient.classes");
        // Tous les exemples ne connaissent que les retours antérieurs à leur départ effectif.
        Map<Integer,List<HistoriqueLocation>> parClient=data.stream().collect(Collectors.groupingBy(HistoriqueLocation::clientId));
        Function<HistoriqueLocation,Example<Label>> convertir=h->exemple(LABELS.generateOutput(h.enRetard()?RETARD:ATEMPS),
            Features.calculer(h.categorieId(),h.debutPrevu(),h.finPrevue(),h.depart(),h.nombreEquipements(),parClient.getOrDefault(h.clientId(),List.of())));
        List<Example<Label>> train=split.train().stream().map(convertir).toList();
        MutableDataset<Label> dataset=new MutableDataset<>(train,new SimpleDataSourceProvenance("Historique MySQL AWD",OffsetDateTime.now(clock),LABELS),LABELS);
        CARTClassificationTrainer trainer=new CARTClassificationTrainer(5,1.0f,false,42L);
        Model<Label> candidat=trainer.train(dataset);
        List<Boolean> reels=new ArrayList<>(),predictions=new ArrayList<>(),baseline=new ArrayList<>();
        boolean majoritaire=positifs*2>split.train().size();
        for(HistoriqueLocation h:split.test()){
            reels.add(h.enRetard());predictions.add(RETARD.equals(candidat.predict(convertir.apply(h)).getOutput().getLabel()));baseline.add(majoritaire);
        }
        Mesures eval=Mesures.compter(reels,predictions),base=Mesures.compter(reels,baseline);
        String metrics="train="+split.train().size()+";test="+split.test().size()+";coupure="+split.coupure()
            +";exclus="+split.nonTermineesACoupure()+";baseline_classe="+(majoritaire?RETARD:ATEMPS)
            +"\nCART: "+eval.texte()+"\nBASELINE: "+base.texte();
        byte[] bytes;
        try(ByteArrayOutputStream out=new ByteArrayOutputStream()){
            candidat.serializeToStream(out);bytes=out.toByteArray();
        }catch(IOException e){throw new IllegalStateException("Impossible de sérialiser le modèle",e);}
        // Ne publier le candidat qu'après validation atomique de la transaction DB.
        InfoModele resultat=tx.dansTransaction(()->{
            acces.exiger(aid,Role.ADMIN);
            ModeleML e=new ModeleML();e.setVersion(modeles.prochaineVersion());e.setDateEntrainement(LocalDateTime.now(clock));
            e.setMetriques(metrics);e.setModele(bytes);modeles.save(e);return info(e);
        });
        actif=new Actif(candidat,resultat);charge=true;return resultat;
    }
    @Override public PredictionRetard predire(Integer aid,Integer rid){
        acces.exiger(aid,Role.AGENT);
        Reservation r=Regles.requis(reservations.findDetail(rid),"error.reservation.notfound");
        if(r.getStatut()!=StatutReservation.CONFIRMEE)throw ErreurMetier.conflit("error.ml.reservation.status");
        charger();Actif a=actif;if(a==null)return PredictionRetard.indisponible();
        LocalDateTime maintenant=LocalDateTime.now(clock);
        List<HistoriqueLocation> historique=locations.findHistoriqueClient(r.getClient().getId(),maintenant);
        Map<String,Double> f=Features.calculer(r.getCategorieSnapshot().getId(),r.getDateDebut(),r.getDateFin(),
                                             maintenant,r.getEquipements().size(),historique);
        boolean retard=RETARD.equals(a.model().predict(exemple(LABELS.getUnknownOutput(),f)).getOutput().getLabel());
        return new PredictionRetard(true,retard,a.info().version(),retard?"Prédiction : risque de retard élevé":"Prédiction : risque de retard faible");
    }
    private static Example<Label> exemple(Label label,Map<String,Double> f){
        return new ArrayExample<>(label,f.keySet().toArray(String[]::new),f.values().stream().mapToDouble(Double::doubleValue).toArray());
    }
}
