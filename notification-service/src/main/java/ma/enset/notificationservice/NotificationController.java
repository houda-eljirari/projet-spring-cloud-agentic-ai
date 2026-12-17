package ma.enset.notificationservice;

import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class NotificationController {

    private final NotificationRepository repository;

    public NotificationController(NotificationRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/api/notifications/mine")
    public List<Notification> mine(@AuthenticationPrincipal Jwt jwt) {
        return repository.findByClientIdOrderByCreatedAtDesc(jwt.getSubject());
    }
}
