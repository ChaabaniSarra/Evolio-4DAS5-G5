
package tn.esprit.userservice.Service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.userservice.Dto.PublicPortfolioRequestDTO;
import tn.esprit.userservice.Dto.PublicPortfolioResponseDTO;
import tn.esprit.userservice.Entities.PublicPortfolio;
import tn.esprit.userservice.Entities.User;
import tn.esprit.userservice.Exceptions.ConflictException;
import tn.esprit.userservice.Exceptions.ResourceNotFoundException;
import tn.esprit.userservice.Repositories.PublicPortfolioRepository;
import tn.esprit.userservice.Repositories.UserRepository;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class PublicPortfolioServiceImpl
        implements PublicPortfolioService {

    private final PublicPortfolioRepository portfolioRepository;
    private final UserRepository userRepository;

    @Override
    public PublicPortfolioResponseDTO createPortfolio(
            UUID userId,
            PublicPortfolioRequestDTO portfolioDTO) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Utilisateur introuvable"));

        if (portfolioRepository.existsByUserId(userId)) {
            throw new ConflictException(
                    "Cet utilisateur possède déjà un portfolio");
        }

        if (portfolioRepository.existsByPublicSlug(
                portfolioDTO.publicSlug())) {
            throw new ConflictException(
                    "Cet identifiant public est déjà utilisé");
        }

        PublicPortfolio portfolio = new PublicPortfolio();

        portfolio.setTitle(portfolioDTO.title());
        portfolio.setAbout(portfolioDTO.about());
        portfolio.setPublicSlug(portfolioDTO.publicSlug());
        portfolio.setShowProfile(portfolioDTO.showProfile());
        portfolio.setShowSkills(portfolioDTO.showSkills());
        portfolio.setShowCertificates(
                portfolioDTO.showCertificates());
        portfolio.setUser(user);

        PublicPortfolio savedPortfolio =
                portfolioRepository.save(portfolio);

        return mapToResponse(savedPortfolio);
    }

    @Override
    @Transactional(readOnly = true)
    public PublicPortfolioResponseDTO getPortfolioByUser(
            UUID userId) {

        PublicPortfolio portfolio =
                portfolioRepository.findByUserId(userId)
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Portfolio introuvable pour cet utilisateur"));

        return mapToResponse(portfolio);
    }

    @Override
    @Transactional(readOnly = true)
    public PublicPortfolioResponseDTO getPublicPortfolio(
            String publicSlug) {

        PublicPortfolio portfolio =
                portfolioRepository.findByPublicSlug(publicSlug)
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Portfolio public introuvable"));

        return mapToResponse(portfolio);
    }

    @Override
    public PublicPortfolioResponseDTO updatePortfolio(
            UUID portfolioId,
            PublicPortfolioRequestDTO portfolioDTO) {

        PublicPortfolio existingPortfolio =
                portfolioRepository.findById(portfolioId)
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Portfolio introuvable"));

        if (!existingPortfolio.getPublicSlug().equals(
                portfolioDTO.publicSlug())
                && portfolioRepository.existsByPublicSlug(
                portfolioDTO.publicSlug())) {

            throw new ConflictException(
                    "Cet identifiant public est déjà utilisé");
        }

        existingPortfolio.setTitle(portfolioDTO.title());
        existingPortfolio.setAbout(portfolioDTO.about());
        existingPortfolio.setPublicSlug(portfolioDTO.publicSlug());
        existingPortfolio.setShowProfile(portfolioDTO.showProfile());
        existingPortfolio.setShowSkills(portfolioDTO.showSkills());
        existingPortfolio.setShowCertificates(
                portfolioDTO.showCertificates());

        PublicPortfolio updatedPortfolio =
                portfolioRepository.save(existingPortfolio);

        return mapToResponse(updatedPortfolio);
    }

    @Override
    public void deletePortfolio(UUID portfolioId) {

        PublicPortfolio portfolio =
                portfolioRepository.findById(portfolioId)
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Portfolio introuvable"));

        portfolioRepository.delete(portfolio);
    }

    private PublicPortfolioResponseDTO mapToResponse(
            PublicPortfolio portfolio) {

        return new PublicPortfolioResponseDTO(
                portfolio.getId(),
                portfolio.getTitle(),
                portfolio.getAbout(),
                portfolio.getPublicSlug(),
                portfolio.getShowProfile(),
                portfolio.getShowSkills(),
                portfolio.getShowCertificates(),
                portfolio.getUser().getId()
        );
    }
}
