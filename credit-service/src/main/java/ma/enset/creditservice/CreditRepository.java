package ma.enset.creditservice;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CreditRepository extends JpaRepository<CreditRequest, Long> {
    Optional<CreditRequest> findByReference(String reference);
    List<CreditRequest> findByClientIdOrderByCreatedAtDesc(String clientId);
    List<CreditRequest> findAllByOrderByCreatedAtDesc();
    List<CreditRequest> findByCreatedAtBetween(Instant from, Instant to);
}
