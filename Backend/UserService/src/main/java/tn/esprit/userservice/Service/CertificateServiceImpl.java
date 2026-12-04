
package tn.esprit.userservice.Service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.userservice.Dto.CertificateRequestDTO;
import tn.esprit.userservice.Dto.CertificateResponseDTO;
import tn.esprit.userservice.Entities.Certificate;
import tn.esprit.userservice.Entities.User;
import tn.esprit.userservice.Exceptions.ResourceNotFoundException;
import tn.esprit.userservice.Repositories.CertificateRepository;
import tn.esprit.userservice.Repositories.UserRepository;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class CertificateServiceImpl implements CertificateService {

    private final CertificateRepository certificateRepository;
    private final UserRepository userRepository;

    @Override
    public CertificateResponseDTO addCertificate(
            UUID userId,
            CertificateRequestDTO certificateDTO) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Utilisateur introuvable"));

        Certificate certificate = new Certificate();

        certificate.setName(certificateDTO.name());
        certificate.setIssuingOrganization(
                certificateDTO.issuingOrganization());
        certificate.setIssueDate(certificateDTO.issueDate());
        certificate.setExpirationDate(
                certificateDTO.expirationDate());
        certificate.setCredentialUrl(
                certificateDTO.credentialUrl());
        certificate.setUser(user);

        Certificate savedCertificate =
                certificateRepository.save(certificate);

        return mapToResponse(savedCertificate);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CertificateResponseDTO> getCertificatesByUser(
            UUID userId) {

        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException(
                    "Utilisateur introuvable");
        }

        return certificateRepository.findByUserId(userId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public CertificateResponseDTO updateCertificate(
            UUID certificateId,
            CertificateRequestDTO certificateDTO) {

        Certificate existingCertificate =
                certificateRepository.findById(certificateId)
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Certificat introuvable"));

        existingCertificate.setName(certificateDTO.name());

        existingCertificate.setIssuingOrganization(
                certificateDTO.issuingOrganization());

        existingCertificate.setIssueDate(
                certificateDTO.issueDate());

        existingCertificate.setExpirationDate(
                certificateDTO.expirationDate());

        existingCertificate.setCredentialUrl(
                certificateDTO.credentialUrl());

        Certificate updatedCertificate =
                certificateRepository.save(existingCertificate);

        return mapToResponse(updatedCertificate);
    }

    @Override
    public void deleteCertificate(UUID certificateId) {

        Certificate certificate =
                certificateRepository.findById(certificateId)
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Certificat introuvable"));

        certificateRepository.delete(certificate);
    }

    private CertificateResponseDTO mapToResponse(
            Certificate certificate) {

        return new CertificateResponseDTO(
                certificate.getId(),
                certificate.getName(),
                certificate.getIssuingOrganization(),
                certificate.getIssueDate(),
                certificate.getExpirationDate(),
                certificate.getCredentialUrl(),
                certificate.getUser().getId()
        );
    }
}
