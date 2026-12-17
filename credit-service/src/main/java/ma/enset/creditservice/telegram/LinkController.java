package ma.enset.creditservice.telegram;

import java.security.SecureRandom;
import java.util.Map;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
public class LinkController {

    private final LinkCodeRepository codes;
    private final SecureRandom random = new SecureRandom();

    public LinkController(LinkCodeRepository codes) {
        this.codes = codes;
    }

    // Le code est genere uniquement pour le client authentifie dans Angular
    @PostMapping("/api/telegram/link-code")
    @PreAuthorize("hasRole('CLIENT')")
    @Transactional
    public Map<String, String> create(JwtAuthenticationToken auth) {
        String clientId = auth.getToken().getSubject();
        codes.deleteByClientId(clientId);
        String code = String.format("%08d", random.nextInt(100_000_000));
        codes.save(new LinkCode(code, clientId, auth.getToken().getClaimAsString("preferred_username")));
        return Map.of("code", code);
    }
}
