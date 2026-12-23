package ma.uir.awd.metier;
public interface IMLMetier {
    void chargerAuDemarrage();
    InfoModele consulter(Integer adminId);
    InfoModele entrainer(Integer adminId);
    PredictionRetard predire(Integer agentId,Integer reservationId);
}
