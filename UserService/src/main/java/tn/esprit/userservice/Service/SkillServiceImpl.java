
package tn.esprit.userservice.Service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.userservice.Dto.SkillRequestDTO;
import tn.esprit.userservice.Dto.SkillResponseDTO;
import tn.esprit.userservice.Entities.Skill;
import tn.esprit.userservice.Entities.User;
import tn.esprit.userservice.Exceptions.ConflictException;
import tn.esprit.userservice.Exceptions.ResourceNotFoundException;
import tn.esprit.userservice.Repositories.SkillRepository;
import tn.esprit.userservice.Repositories.UserRepository;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class SkillServiceImpl implements SkillService {

    private final SkillRepository skillRepository;
    private final UserRepository userRepository;

    @Override
    public SkillResponseDTO addSkill(UUID userId, SkillRequestDTO skillDTO) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Utilisateur introuvable"));

        if (skillRepository.existsByUserIdAndNameIgnoreCase(
                userId, skillDTO.name())) {
            throw new ConflictException(
                    "Cette compétence existe déjà pour cet utilisateur");
        }

        Skill skill = new Skill();
        skill.setName(skillDTO.name());
        skill.setLevel(skillDTO.level());
        skill.setUser(user);

        Skill savedSkill = skillRepository.save(skill);

        return mapToResponse(savedSkill);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SkillResponseDTO> getSkillsByUser(UUID userId) {

        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException(
                    "Utilisateur introuvable");
        }

        return skillRepository.findByUserId(userId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public SkillResponseDTO updateSkill(
            UUID skillId, SkillRequestDTO skillDTO) {

        Skill existingSkill = skillRepository.findById(skillId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Compétence introuvable"));

        UUID userId = existingSkill.getUser().getId();

        if (!existingSkill.getName().equalsIgnoreCase(skillDTO.name())
                && skillRepository.existsByUserIdAndNameIgnoreCase(
                userId, skillDTO.name())) {
            throw new ConflictException(
                    "Cette compétence existe déjà pour cet utilisateur");
        }

        existingSkill.setName(skillDTO.name());
        existingSkill.setLevel(skillDTO.level());

        Skill updatedSkill = skillRepository.save(existingSkill);

        return mapToResponse(updatedSkill);
    }

    @Override
    public void deleteSkill(UUID skillId) {

        Skill skill = skillRepository.findById(skillId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Compétence introuvable"));

        skillRepository.delete(skill);
    }

    private SkillResponseDTO mapToResponse(Skill skill) {

        return new SkillResponseDTO(
                skill.getId(),
                skill.getName(),
                skill.getLevel(),
                skill.getUser().getId()
        );
    }
}
