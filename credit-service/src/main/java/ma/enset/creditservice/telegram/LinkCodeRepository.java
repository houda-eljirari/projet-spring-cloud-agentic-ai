package ma.enset.creditservice.telegram;

import org.springframework.data.jpa.repository.JpaRepository;

public interface LinkCodeRepository extends JpaRepository<LinkCode, String> {
    void deleteByClientId(String clientId);
}
