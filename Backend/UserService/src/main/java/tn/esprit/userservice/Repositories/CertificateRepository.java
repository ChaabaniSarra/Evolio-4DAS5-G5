
package tn.esprit.userservice.Repositories;

import tn.esprit.userservice.Entities.Certificate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CertificateRepository
        extends JpaRepository<Certificate, UUID> {

    List<Certificate> findByUserId(UUID userId);
}
