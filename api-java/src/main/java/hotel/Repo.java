package hotel;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.DataClassRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
@Repository
public class Repo {
  private final JdbcTemplate db;
  Repo(JdbcTemplate db) { this.db = db; }
  private int client(Resa r) {
    return db.queryForObject("INSERT INTO client(nom,prenom,email,telephone) VALUES(?,?,?,?) ON CONFLICT(email) DO UPDATE SET nom=EXCLUDED.nom, prenom=EXCLUDED.prenom, telephone=EXCLUDED.telephone RETURNING id",
        Integer.class, r.nom(), r.prenom(), r.email(), r.telephone());
  }
  @Transactional
  public Resa create(Resa r) {
    long id = db.queryForObject("INSERT INTO reservation(client_id,chambre_id,date_debut,date_fin,preferences) VALUES(?,?,?::date,?::date,?) RETURNING id",
        Long.class, client(r), r.chambreId(), r.dateDebut(), r.dateFin(), r.preferences());
    return get(id);
  }
  public Resa get(long id) {
    return db.query("SELECT r.id,c.nom,c.prenom,c.email,c.telephone,r.chambre_id,r.date_debut::text AS date_debut,r.date_fin::text AS date_fin,r.preferences FROM reservation r JOIN client c ON c.id=r.client_id WHERE r.id=?",
        new DataClassRowMapper<>(Resa.class), id).stream().findFirst()
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
  }
  @Transactional
  public Resa update(long id, Resa r) {
    db.update("UPDATE reservation SET client_id=?,chambre_id=?,date_debut=?::date,date_fin=?::date,preferences=? WHERE id=?",
        client(r), r.chambreId(), r.dateDebut(), r.dateFin(), r.preferences(), id);
    return get(id);
  }
  public void delete(long id) { db.update("DELETE FROM reservation WHERE id=?", id); }
}
