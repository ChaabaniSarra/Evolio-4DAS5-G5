
package tn.esprit.userservice.Service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.userservice.Dto.SkillEndorsementRequestDTO;
import tn.esprit.userservice.Dto.SkillEndorsementResponseDTO;

import tn.esprit.userservice.Entities.Skill;
import tn.esprit.userservice.Entities.SkillEndorsement;
import tn.esprit.userservice.Entities.User;

import tn.esprit.userservice.Exceptions.ConflictException;
import tn.esprit.userservice.Exceptions.ResourceNotFoundException;

import tn.esprit.userservice.Repositories.SkillEndorsementRepository;
import tn.esprit.userservice.Repositories.SkillRepository;
import tn.esprit.userservice.Repositories.UserRepository;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class SkillEndorsementServiceImpl
        implements SkillEndorsementService {

    private final SkillEndorsementRepository endorsementRepository;
    private final SkillRepository skillRepository;
    private final UserRepository userRepository;

    @Override
    public SkillEndorsementResponseDTO createEndorsement(
            UUID skillId,
            UUID endorsedByUserId,
            SkillEndorsementRequestDTO dto) {

        // 1. Vérifier que la compétence existe
        Skill skill = skillRepository.findById(skillId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Compétence introuvable"
                        ));

        // 2. Vérifier que l'utilisateur existe
        User endorsedBy = userRepository.findById(endorsedByUserId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Utilisateur introuvable"
                        ));

        // 3. Interdire l'auto-recommandation
        if (skill.getUser().getId().equals(endorsedByUserId)) {
            throw new ConflictException(
                    "Vous ne pouvez pas recommander votre propre compétence"
            );
        }

        // 4. Vérifier que la recommandation n'existe pas déjà
        if (endorsementRepository.existsBySkill_IdAndEndorsedBy_Id(
                skillId, endorsedByUserId)) {

            throw new ConflictException(
                    "Vous avez déjà recommandé cette compétence"
            );
        }

        // 5. Créer la recommandation
        SkillEndorsement endorsement = SkillEndorsement.builder()
                .skill(skill)
                .endorsedBy(endorsedBy)
                .comment(dto.comment())
                .build();

        SkillEndorsement saved =
                endorsementRepository.save(endorsement);

        return mapToResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SkillEndorsementResponseDTO> getEndorsementsBySkill(
            UUID skillId) {

        // Vérifier que la compétence existe
        if (!skillRepository.existsById(skillId)) {
            throw new ResourceNotFoundException(
                    "Compétence introuvable"
            );
        }

        return endorsementRepository.findBySkill_Id(skillId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public void deleteEndorsement(
            UUID endorsementId,
            UUID endorsedByUserId) {

        // 1. Chercher la recommandation
        SkillEndorsement endorsement =
                endorsementRepository.findById(endorsementId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Recommandation introuvable"
                                ));

        // 2. Seul l'auteur peut supprimer sa recommandation
        if (!endorsement.getEndorsedBy().getId()
                .equals(endorsedByUserId)) {

            throw new ConflictException(
                    "Vous ne pouvez supprimer que vos propres recommandations"
            );
        }

        // 3. Supprimer
        endorsementRepository.delete(endorsement);
    }

    private SkillEndorsementResponseDTO mapToResponse(
            SkillEndorsement endorsement) {

        return new SkillEndorsementResponseDTO(
                endorsement.getId(),
                endorsement.getSkill().getId(),
                endorsement.getSkill().getName(),
                endorsement.getEndorsedBy().getId(),
                endorsement.getComment(),
                endorsement.getCreatedAt()
        );
    }
}
