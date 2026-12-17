package ma.enset.creditservice;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class CreditController {

    public record NewCredit(@NotNull BigDecimal amount, @NotNull Integer durationMonths) {}
    public record Decision(@NotNull Boolean accepted, @NotBlank @Size(max = 500) String reason) {}

    private final CreditService service;

    public CreditController(CreditService service) {
        this.service = service;
    }

    // L'identite vient toujours du token, jamais du corps de la requete
    @PostMapping("/credits")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('CLIENT')")
    public CreditRequest create(@Valid @RequestBody NewCredit body, JwtAuthenticationToken auth) {
        return service.create(auth.getToken().getSubject(), username(auth),
                body.amount(), body.durationMonths(), Channel.ANGULAR);
    }

    @GetMapping("/credits/mine")
    @PreAuthorize("hasRole('CLIENT')")
    public List<CreditRequest> mine(JwtAuthenticationToken auth) {
        return service.ofClient(auth.getToken().getSubject());
    }

    @GetMapping("/credits/{reference}")
    @PreAuthorize("hasAnyRole('CLIENT','CONSEILLER')")
    public CreditRequest one(@PathVariable String reference, JwtAuthenticationToken auth) {
        CreditRequest credit = service.get(reference);
        boolean conseiller = auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority).anyMatch("ROLE_CONSEILLER"::equals);
        if (!conseiller && !credit.getClientId().equals(auth.getToken().getSubject())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acces interdit");
        }
        return credit;
    }

    @GetMapping("/credits")
    @PreAuthorize("hasRole('CONSEILLER')")
    public List<CreditRequest> all() {
        return service.all();
    }

    @PostMapping("/credits/{reference}/decision")
    @PreAuthorize("hasRole('CONSEILLER')")
    public CreditRequest decide(@PathVariable String reference, @Valid @RequestBody Decision body,
                                JwtAuthenticationToken auth) {
        return service.decide(reference, body.accepted(), body.reason(), username(auth));
    }

    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('CONSEILLER')")
    public CreditService.Dashboard dashboard(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return service.dashboard(from, to);
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public void concurrentDecision() {}

    private String username(JwtAuthenticationToken auth) {
        return auth.getToken().getClaimAsString("preferred_username");
    }
}
