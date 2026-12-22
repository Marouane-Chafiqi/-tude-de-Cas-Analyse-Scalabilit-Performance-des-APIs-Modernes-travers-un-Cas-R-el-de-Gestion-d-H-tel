package hotel;
public record Resa(Long id, String nom, String prenom, String email, String telephone,
                   int chambreId, String dateDebut, String dateFin, String preferences) {}
