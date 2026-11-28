
package tn.esprit.userservice.Controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import tn.esprit.userservice.Dto.PublicPortfolioRequestDTO;
import tn.esprit.userservice.Dto.PublicPortfolioResponseDTO;
import tn.esprit.userservice.Service.PublicPortfolioService;

import java.util.UUID;

@RestController
@RequestMapping("/api/portfolios")
@RequiredArgsConstructor
public class PublicPortfolioController {

    private final PublicPortfolioService portfolioService;

    // Create a portfolio
    @PostMapping("/user/{userId}")
    @ResponseStatus(HttpStatus.CREATED)
    public PublicPortfolioResponseDTO createPortfolio(
            @PathVariable UUID userId,
            @Valid @RequestBody PublicPortfolioRequestDTO portfolioDTO) {

        return portfolioService.createPortfolio(userId, portfolioDTO);
    }

    // Get portfolio by user ID
    @GetMapping("/user/{userId}")
    public PublicPortfolioResponseDTO getPortfolioByUser(
            @PathVariable UUID userId) {

        return portfolioService.getPortfolioByUser(userId);
    }

    // Get public portfolio by slug
    @GetMapping("/public/{publicSlug}")
    public PublicPortfolioResponseDTO getPublicPortfolio(
            @PathVariable String publicSlug) {

        return portfolioService.getPublicPortfolio(publicSlug);
    }

    // Update portfolio
    @PutMapping("/{portfolioId}")
    public PublicPortfolioResponseDTO updatePortfolio(
            @PathVariable UUID portfolioId,
            @Valid @RequestBody PublicPortfolioRequestDTO portfolioDTO) {

        return portfolioService.updatePortfolio(
                portfolioId, portfolioDTO);
    }

    // Delete portfolio
    @DeleteMapping("/{portfolioId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePortfolio(
            @PathVariable UUID portfolioId) {

        portfolioService.deletePortfolio(portfolioId);
    }
}
