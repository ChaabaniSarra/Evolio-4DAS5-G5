
package tn.esprit.userservice.Service;

import tn.esprit.userservice.Dto.PublicPortfolioRequestDTO;
import tn.esprit.userservice.Dto.PublicPortfolioResponseDTO;

import java.util.UUID;

public interface PublicPortfolioService {

    PublicPortfolioResponseDTO createPortfolio(
            UUID userId,
            PublicPortfolioRequestDTO portfolioDTO
    );

    PublicPortfolioResponseDTO getPortfolioByUser(UUID userId);

    PublicPortfolioResponseDTO getPublicPortfolio(String publicSlug);

    PublicPortfolioResponseDTO updatePortfolio(
            UUID portfolioId,
            PublicPortfolioRequestDTO portfolioDTO
    );

    void deletePortfolio(UUID portfolioId);
}
