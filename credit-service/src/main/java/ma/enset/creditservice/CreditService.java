package ma.enset.creditservice;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class CreditService {

    public record Dashboard(long pending, long accepted, long rejected, Double averageDecisionMinutes) {}

    private static final ZoneId ZONE = ZoneId.of("Africa/Casablanca");
    private final CreditRepository repository;

    private final ApplicationEventPublisher events;

    public CreditService(CreditRepository repository, ApplicationEventPublisher events) {
        this.repository = repository;
        this.events = events;
    }

    // Point d'entree unique pour les deux canaux (Angular, puis Telegram via MCP)
    public CreditRequest create(String clientId, String username, BigDecimal amount,
                                int months, Channel channel) {
        if (amount == null || amount.compareTo(BigDecimal.valueOf(1000)) < 0
                || amount.compareTo(BigDecimal.valueOf(1_000_000)) > 0 || months < 6 || months > 360) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Montant entre 1000 et 1000000, duree entre 6 et 360 mois");
        }
        CreditRequest saved = repository.save(new CreditRequest(clientId, username, amount, months, channel));
        events.publishEvent(CreditEvent.of("CREATED", saved));
        return saved;
    }

    public CreditRequest get(String reference) {
        return repository.findByReference(reference)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Demande introuvable"));
    }

    public List<CreditRequest> ofClient(String clientId) {
        return repository.findByClientIdOrderByCreatedAtDesc(clientId);
    }

    public List<CreditRequest> all() {
        return repository.findAllByOrderByCreatedAtDesc();
    }

    public CreditRequest decide(String reference, boolean accepted, String reason, String conseiller) {
        CreditRequest credit = get(reference);
        if (credit.getStatus() != CreditStatus.EN_ATTENTE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Demande deja traitee");
        }
        credit.decide(accepted, reason, conseiller);
        events.publishEvent(CreditEvent.of("DECIDED", credit));
        return credit;
    }

    public Dashboard dashboard(LocalDate from, LocalDate to) {
        LocalDate start = from != null ? from : LocalDate.of(2000, 1, 1);
        LocalDate end = to != null ? to : LocalDate.now(ZONE);
        List<CreditRequest> list = repository.findByCreatedAtBetween(
                start.atStartOfDay(ZONE).toInstant(),
                end.plusDays(1).atStartOfDay(ZONE).toInstant().minusNanos(1000));
        var delays = list.stream()
                .filter(c -> c.getDecidedAt() != null)
                .mapToLong(c -> Duration.between(c.getCreatedAt(), c.getDecidedAt()).toSeconds())
                .average();
        return new Dashboard(
                count(list, CreditStatus.EN_ATTENTE),
                count(list, CreditStatus.ACCEPTEE),
                count(list, CreditStatus.REFUSEE),
                delays.isPresent() ? delays.getAsDouble() / 60 : null);
    }

    private long count(List<CreditRequest> list, CreditStatus status) {
        return list.stream().filter(c -> c.getStatus() == status).count();
    }
}
