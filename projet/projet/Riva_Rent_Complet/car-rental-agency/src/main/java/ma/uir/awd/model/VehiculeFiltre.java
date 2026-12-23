package ma.uir.awd.model;
import java.time.LocalDate;
import java.math.BigDecimal;
public record VehiculeFiltre(Integer categorieId, String carburant, String boite,
                            BigDecimal prixMin, BigDecimal prixMax, LocalDate debut, LocalDate fin) {}
