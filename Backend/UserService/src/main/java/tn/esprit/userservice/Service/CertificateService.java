
package tn.esprit.userservice.Service;

import tn.esprit.userservice.Dto.CertificateRequestDTO;
import tn.esprit.userservice.Dto.CertificateResponseDTO;

import java.util.List;
import java.util.UUID;

public interface CertificateService {

    CertificateResponseDTO addCertificate(
            UUID userId,
            CertificateRequestDTO certificateDTO
    );

    List<CertificateResponseDTO> getCertificatesByUser(UUID userId);

    CertificateResponseDTO updateCertificate(
            UUID certificateId,
            CertificateRequestDTO certificateDTO
    );

    void deleteCertificate(UUID certificateId);
}
