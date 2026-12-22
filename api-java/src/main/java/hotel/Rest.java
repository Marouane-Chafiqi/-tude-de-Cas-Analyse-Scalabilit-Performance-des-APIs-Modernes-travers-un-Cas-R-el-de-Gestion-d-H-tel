package hotel;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/reservations")
public class Rest {
  private final Repo repo;
  Rest(Repo repo) { this.repo = repo; }
  @PostMapping Resa create(@RequestBody Resa r) { return repo.create(r); }
  @GetMapping("/{id}") Resa get(@PathVariable long id) { return repo.get(id); }
  @PutMapping("/{id}") Resa update(@PathVariable long id, @RequestBody Resa r) { return repo.update(id, r); }
  @DeleteMapping("/{id}") void delete(@PathVariable long id) { repo.delete(id); }
}
