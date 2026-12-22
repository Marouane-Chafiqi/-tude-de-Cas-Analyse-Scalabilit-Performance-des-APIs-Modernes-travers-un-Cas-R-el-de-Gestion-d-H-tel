package hotel;
import jakarta.xml.bind.annotation.*;
import org.springframework.ws.server.endpoint.annotation.*;
@Endpoint
public class Soap {
  static final String NS = "http://hotel/ws";
  @XmlAccessorType(XmlAccessType.FIELD)
  public static class Data {
    Long id; String nom, prenom, email, telephone; int chambreId; String dateDebut, dateFin, preferences;
    Resa resa() { return new Resa(id, nom, prenom, email, telephone, chambreId, dateDebut, dateFin, preferences); }
  }
  @XmlRootElement(name = "createRequest", namespace = NS) public static class Create extends Data {}
  @XmlRootElement(name = "getRequest", namespace = NS) public static class Get extends Data {}
  @XmlRootElement(name = "updateRequest", namespace = NS) public static class Update extends Data {}
  @XmlRootElement(name = "deleteRequest", namespace = NS) public static class Delete extends Data {}
  @XmlRootElement(name = "reservationResponse", namespace = NS) public static class Reply extends Data {}
  private final Repo repo;
  Soap(Repo repo) { this.repo = repo; }
  private static Reply reply(Resa r) {
    Reply x = new Reply();
    x.id = r.id(); x.nom = r.nom(); x.prenom = r.prenom(); x.email = r.email(); x.telephone = r.telephone();
    x.chambreId = r.chambreId(); x.dateDebut = r.dateDebut(); x.dateFin = r.dateFin(); x.preferences = r.preferences();
    return x;
  }
  @PayloadRoot(namespace = NS, localPart = "createRequest") @ResponsePayload
  public Reply create(@RequestPayload Create q) { return reply(repo.create(q.resa())); }
  @PayloadRoot(namespace = NS, localPart = "getRequest") @ResponsePayload
  public Reply get(@RequestPayload Get q) { return reply(repo.get(q.id)); }
  @PayloadRoot(namespace = NS, localPart = "updateRequest") @ResponsePayload
  public Reply update(@RequestPayload Update q) { return reply(repo.update(q.id, q.resa())); }
  @PayloadRoot(namespace = NS, localPart = "deleteRequest") @ResponsePayload
  public Reply delete(@RequestPayload Delete q) { repo.delete(q.id); Reply x = new Reply(); x.id = q.id; return x; }
}
