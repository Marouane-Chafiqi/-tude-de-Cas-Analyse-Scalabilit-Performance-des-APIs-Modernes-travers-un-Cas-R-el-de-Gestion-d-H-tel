package hotel;
import hotel.grpc.*;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;
@GrpcService
public class Grpc extends ReservationsGrpc.ReservationsImplBase {
  private final Repo repo;
  Grpc(Repo repo) { this.repo = repo; }
  private static Resa in(Reservation q) {
    return new Resa(q.getId(), q.getNom(), q.getPrenom(), q.getEmail(), q.getTelephone(),
        q.getChambreId(), q.getDateDebut(), q.getDateFin(), q.getPreferences());
  }
  private static Reservation out(Resa r) {
    return Reservation.newBuilder().setId(r.id()).setNom(r.nom()).setPrenom(r.prenom()).setEmail(r.email())
        .setTelephone(r.telephone()).setChambreId(r.chambreId()).setDateDebut(r.dateDebut())
        .setDateFin(r.dateFin()).setPreferences(r.preferences()).build();
  }
  private static <T> void send(StreamObserver<T> o, T v) { o.onNext(v); o.onCompleted(); }
  @Override public void create(Reservation q, StreamObserver<Reservation> o) { send(o, out(repo.create(in(q)))); }
  @Override public void get(Id q, StreamObserver<Reservation> o) { send(o, out(repo.get(q.getId()))); }
  @Override public void update(Reservation q, StreamObserver<Reservation> o) { send(o, out(repo.update(q.getId(), in(q)))); }
  @Override public void delete(Id q, StreamObserver<Empty> o) { repo.delete(q.getId()); send(o, Empty.getDefaultInstance()); }
}
