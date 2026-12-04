
package tn.esprit.userservice.Service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.userservice.Dto.LearningAnswerRequestDTO;
import tn.esprit.userservice.Dto.LearningAnswerResponseDTO;
import tn.esprit.userservice.Dto.LearningProfileResponseDTO;
import tn.esprit.userservice.Dto.LearningQuizRequestDTO;

import tn.esprit.userservice.Entities.Enums.LearningDimension;
import tn.esprit.userservice.Entities.LearningAnswer;
import tn.esprit.userservice.Entities.LearningProfile;
import tn.esprit.userservice.Entities.User;

import tn.esprit.userservice.Exceptions.ConflictException;
import tn.esprit.userservice.Exceptions.ResourceNotFoundException;

import tn.esprit.userservice.Repositories.LearningProfileRepository;
import tn.esprit.userservice.Repositories.UserRepository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class LearningProfileServiceImpl implements LearningProfileService {

    private final LearningProfileRepository profileRepository;
    private final UserRepository userRepository;

    // Informations associées à chaque réponse
    private record AnswerDefinition(
            LearningDimension dimension,
            String preference,
            String label
    ) {}

    // Résultat dominant d'une dimension
    private record DimensionResult(
            String preference,
            String label
    ) {}

    // ==========================================
    // 1. SOUMETTRE LE QUIZ
    // ==========================================

    @Override
    public LearningProfileResponseDTO submitQuiz(
            UUID userId,
            LearningQuizRequestDTO quizDTO) {

        // Vérifier que l'utilisateur existe
        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Utilisateur introuvable"
                        ));

        // Vérifier les 8 questions sans doublons
        validateQuestions(quizDTO.answers());

        // Trier les réponses par numéro de question
        List<LearningAnswerRequestDTO> sortedAnswers =
                quizDTO.answers().stream()
                        .sorted(Comparator.comparing(
                                LearningAnswerRequestDTO::questionNumber
                        ))
                        .toList();

        // Compter les préférences de chaque dimension
        Map<LearningDimension, Map<String, Integer>> scores =
                new EnumMap<>(LearningDimension.class);

        for (LearningDimension dimension : LearningDimension.values()) {
            scores.put(dimension, new LinkedHashMap<>());
        }

        // Préparer le profil
        LearningProfile profile = new LearningProfile();
        profile.setUser(user);

        List<LearningAnswer> answers = new ArrayList<>();

        // Parcourir les réponses
        for (LearningAnswerRequestDTO answerDTO : sortedAnswers) {

            AnswerDefinition definition = resolveAnswer(
                    answerDTO.questionNumber(),
                    answerDTO.answerCode()
            );

            // Ajouter un point à la préférence correspondante
            Map<String, Integer> dimensionScores =
                    scores.get(definition.dimension());

            dimensionScores.merge(
                    definition.preference(),
                    1,
                    Integer::sum
            );

            // Enregistrer la réponse
            LearningAnswer answer = LearningAnswer.builder()
                    .questionNumber(answerDTO.questionNumber())
                    .dimension(definition.dimension())
                    .answerCode(answerDTO.answerCode().toUpperCase())
                    .answerLabel(definition.label())
                    .learningProfile(profile)
                    .build();

            answers.add(answer);
        }

        profile.setAnswers(answers);

        // Calculer les préférences dominantes
        DimensionResult style = getDominantPreference(
                scores.get(LearningDimension.STYLE),
                LearningDimension.STYLE
        );

        DimensionResult rhythm = getDominantPreference(
                scores.get(LearningDimension.RYTHME),
                LearningDimension.RYTHME
        );

        DimensionResult moment = getDominantPreference(
                scores.get(LearningDimension.MOMENT),
                LearningDimension.MOMENT
        );

        DimensionResult motivation = getDominantPreference(
                scores.get(LearningDimension.MOTIVATION),
                LearningDimension.MOTIVATION
        );

        // Générer le persona
        String persona = generatePersona(
                style.preference(),
                rhythm.preference(),
                moment.preference()
        );

        // Générer les conseils
        String advice = generateAdvice(
                style,
                rhythm,
                moment,
                motivation
        );

        // Remplir le profil
        profile.setDominantStyle(style.label());
        profile.setDominantRhythm(rhythm.label());
        profile.setDominantMoment(moment.label());
        profile.setDominantMotivation(motivation.label());
        profile.setPersona(persona);
        profile.setAdvice(advice);

        // Enregistrer le profil et ses réponses
        LearningProfile savedProfile =
                profileRepository.save(profile);

        return mapToResponse(savedProfile);
    }

    // ==========================================
    // 2. VALIDATION DES 8 QUESTIONS
    // ==========================================

    private void validateQuestions(
            List<LearningAnswerRequestDTO> answers) {

        if (answers == null || answers.size() != 8) {
            throw new ConflictException(
                    "Le quiz doit contenir exactement 8 réponses"
            );
        }

        Set<Integer> questionNumbers = new HashSet<>();

        for (LearningAnswerRequestDTO answer : answers) {

            if (answer.questionNumber() == null
                    || answer.questionNumber() < 1
                    || answer.questionNumber() > 8) {

                throw new ConflictException(
                        "Numéro de question invalide"
                );
            }

            if (!questionNumbers.add(answer.questionNumber())) {
                throw new ConflictException(
                        "Une question ne peut être répondue qu'une seule fois"
                );
            }

            if (answer.answerCode() == null
                    || !answer.answerCode().trim()
                    .toUpperCase()
                    .matches("[ABCD]")) {

                throw new ConflictException(
                        "Code de réponse invalide. Choisissez A, B, C ou D"
                );
            }
        }
    }

    // ==========================================
    // 3. ASSOCIER CHAQUE REPONSE A SA DIMENSION
    // ==========================================

    private AnswerDefinition resolveAnswer(
            Integer questionNumber,
            String answerCode) {

        String code = answerCode.trim().toUpperCase();

        return switch (questionNumber) {

            // STYLE
            case 1 -> switch (code) {
                case "A" -> new AnswerDefinition(
                        LearningDimension.STYLE,
                        "TEXTUEL",
                        "Lire un cours détaillé"
                );
                case "B" -> new AnswerDefinition(
                        LearningDimension.STYLE,
                        "VISUEL",
                        "Regarder une vidéo ou un schéma"
                );
                case "C" -> new AnswerDefinition(
                        LearningDimension.STYLE,
                        "PRATIQUE",
                        "Pratiquer directement avec des exercices"
                );
                case "D" -> new AnswerDefinition(
                        LearningDimension.STYLE,
                        "AUDITIF",
                        "Écouter une explication"
                );
                default -> throw new ConflictException(
                        "Réponse invalide pour la question 1"
                );
            };

            case 2 -> switch (code) {
                case "A" -> new AnswerDefinition(
                        LearningDimension.STYLE,
                        "TEXTUEL",
                        "Écrire des résumés et des notes"
                );
                case "B" -> new AnswerDefinition(
                        LearningDimension.STYLE,
                        "VISUEL",
                        "Visualiser des diagrammes et des exemples"
                );
                case "C" -> new AnswerDefinition(
                        LearningDimension.STYLE,
                        "PRATIQUE",
                        "Résoudre des exercices"
                );
                case "D" -> new AnswerDefinition(
                        LearningDimension.STYLE,
                        "COLLABORATIF",
                        "Expliquer la notion à quelqu'un"
                );
                default -> throw new ConflictException(
                        "Réponse invalide pour la question 2"
                );
            };

            // RYTHME
            case 3 -> switch (code) {
                case "A" -> new AnswerDefinition(
                        LearningDimension.RYTHME,
                        "REGULIER",
                        "Séances courtes et régulières"
                );
                case "B" -> new AnswerDefinition(
                        LearningDimension.RYTHME,
                        "APPROFONDI",
                        "Séances longues et approfondies"
                );
                case "C" -> new AnswerDefinition(
                        LearningDimension.RYTHME,
                        "RAPIDE",
                        "Apprendre rapidement plusieurs notions"
                );
                case "D" -> new AnswerDefinition(
                        LearningDimension.RYTHME,
                        "PROGRESSIF",
                        "Avancer progressivement à son rythme"
                );
                default -> throw new ConflictException(
                        "Réponse invalide pour la question 3"
                );
            };

            case 4 -> switch (code) {
                case "A" -> new AnswerDefinition(
                        LearningDimension.RYTHME,
                        "REGULIER",
                        "Réviser plusieurs fois"
                );
                case "B" -> new AnswerDefinition(
                        LearningDimension.RYTHME,
                        "APPROFONDI",
                        "Bien comprendre avant de continuer"
                );
                case "C" -> new AnswerDefinition(
                        LearningDimension.RYTHME,
                        "RAPIDE",
                        "Chercher rapidement plusieurs exemples"
                );
                case "D" -> new AnswerDefinition(
                        LearningDimension.RYTHME,
                        "PROGRESSIF",
                        "Demander de l'aide et reprendre plus tard"
                );
                default -> throw new ConflictException(
                        "Réponse invalide pour la question 4"
                );
            };

            // MOMENT
            case 5 -> switch (code) {
                case "A" -> new AnswerDefinition(
                        LearningDimension.MOMENT,
                        "MATIN",
                        "Tôt le matin"
                );
                case "B" -> new AnswerDefinition(
                        LearningDimension.MOMENT,
                        "JOURNEE",
                        "Pendant la journée"
                );
                case "C" -> new AnswerDefinition(
                        LearningDimension.MOMENT,
                        "SOIR",
                        "Le soir"
                );
                case "D" -> new AnswerDefinition(
                        LearningDimension.MOMENT,
                        "NUIT",
                        "La nuit"
                );
                default -> throw new ConflictException(
                        "Réponse invalide pour la question 5"
                );
            };

            case 6 -> switch (code) {
                case "A" -> new AnswerDefinition(
                        LearningDimension.MOMENT,
                        "MATIN",
                        "Avant de commencer la journée"
                );
                case "B" -> new AnswerDefinition(
                        LearningDimension.MOMENT,
                        "JOURNEE",
                        "Entre deux activités"
                );
                case "C" -> new AnswerDefinition(
                        LearningDimension.MOMENT,
                        "SOIR",
                        "Après les cours"
                );
                case "D" -> new AnswerDefinition(
                        LearningDimension.MOMENT,
                        "NUIT",
                        "Tard dans la nuit"
                );
                default -> throw new ConflictException(
                        "Réponse invalide pour la question 6"
                );
            };

            // MOTIVATION
            case 7 -> switch (code) {
                case "A" -> new AnswerDefinition(
                        LearningDimension.MOTIVATION,
                        "RESULTATS",
                        "Obtenir de bonnes notes"
                );
                case "B" -> new AnswerDefinition(
                        LearningDimension.MOTIVATION,
                        "COMPETENCES",
                        "Acquérir de nouvelles compétences"
                );
                case "C" -> new AnswerDefinition(
                        LearningDimension.MOTIVATION,
                        "DEFIS",
                        "Réussir des défis et atteindre des objectifs"
                );
                case "D" -> new AnswerDefinition(
                        LearningDimension.MOTIVATION,
                        "CARRIERE",
                        "Préparer son avenir professionnel"
                );
                default -> throw new ConflictException(
                        "Réponse invalide pour la question 7"
                );
            };

            case 8 -> switch (code) {
                case "A" -> new AnswerDefinition(
                        LearningDimension.MOTIVATION,
                        "RESULTATS",
                        "Voir mes progrès"
                );
                case "B" -> new AnswerDefinition(
                        LearningDimension.MOTIVATION,
                        "COMPETENCES",
                        "Découvrir quelque chose de nouveau"
                );
                case "C" -> new AnswerDefinition(
                        LearningDimension.MOTIVATION,
                        "DEFIS",
                        "Atteindre un objectif"
                );
                case "D" -> new AnswerDefinition(
                        LearningDimension.MOTIVATION,
                        "CARRIERE",
                        "Savoir que cela aidera ma carrière"
                );
                default -> throw new ConflictException(
                        "Réponse invalide pour la question 8"
                );
            };

            default -> throw new ConflictException(
                    "Numéro de question invalide"
            );
        };
    }

    // ==========================================
    // 4. CALCULER LA PREFERENCE DOMINANTE
    // ==========================================

    private DimensionResult getDominantPreference(
            Map<String, Integer> scores,
            LearningDimension dimension) {

        String dominantPreference = null;
        int maxScore = -1;

        // En cas d'égalité, la première préférence rencontrée
        // dans l'ordre des questions est conservée.
        for (Map.Entry<String, Integer> entry : scores.entrySet()) {

            if (entry.getValue() > maxScore) {
                maxScore = entry.getValue();
                dominantPreference = entry.getKey();
            }
        }

        if (dominantPreference == null) {
            throw new ConflictException(
                    "Impossible de calculer la dimension " + dimension
            );
        }

        return new DimensionResult(
                dominantPreference,
                getPreferenceLabel(dimension, dominantPreference)
        );
    }

    // ==========================================
    // 5. CONVERTIR LES PREFERENCES EN LIBELLES
    // ==========================================

    private String getPreferenceLabel(
            LearningDimension dimension,
            String preference) {

        return switch (dimension) {

            case STYLE -> switch (preference) {
                case "TEXTUEL" -> "Textuel";
                case "VISUEL" -> "Visuel";
                case "PRATIQUE" -> "Pratique";
                case "AUDITIF" -> "Auditif";
                case "COLLABORATIF" -> "Collaboratif";
                default -> "Polyvalent";
            };

            case RYTHME -> switch (preference) {
                case "REGULIER" -> "Séances courtes et régulières";
                case "APPROFONDI" -> "Séances longues et approfondies";
                case "RAPIDE" -> "Apprentissage rapide";
                case "PROGRESSIF" -> "Progression à son rythme";
                default -> "Rythme flexible";
            };

            case MOMENT -> switch (preference) {
                case "MATIN" -> "Matin";
                case "JOURNEE" -> "Journée";
                case "SOIR" -> "Soir";
                case "NUIT" -> "Nuit";
                default -> "Moment flexible";
            };

            case MOTIVATION -> switch (preference) {
                case "RESULTATS" -> "Résultats et progrès";
                case "COMPETENCES" -> "Acquisition de compétences";
                case "DEFIS" -> "Défis et objectifs";
                case "CARRIERE" -> "Avenir professionnel";
                default -> "Motivation personnelle";
            };
        };
    }

    // ==========================================
    // 6. GENERER LE PERSONA
    // ==========================================

    private String generatePersona(
            String style,
            String rhythm,
            String moment) {

        if (moment.equals("SOIR")) {
            return "Explorateur du soir";
        }

        if (moment.equals("NUIT")) {
            return "Veilleur nocturne";
        }

        if (style.equals("VISUEL")) {
            return "Esprit visuel";
        }

        if (style.equals("PRATIQUE")) {
            return "Apprenant pratique";
        }

        if (rhythm.equals("REGULIER")) {
            return "Stratège organisé";
        }

        if (style.equals("COLLABORATIF")) {
            return "Apprenant collaboratif";
        }

        return "Apprenant polyvalent";
    }

    // ==========================================
    // 7. GENERER LES CONSEILS PERSONNALISES
    // ==========================================

    private String generateAdvice(
            DimensionResult style,
            DimensionResult rhythm,
            DimensionResult moment,
            DimensionResult motivation) {

        StringBuilder advice = new StringBuilder();

        advice.append("Votre style d'apprentissage préféré est : ")
                .append(style.label()).append(". ");

        switch (style.preference()) {
            case "TEXTUEL" ->
                    advice.append(
                            "Utilisez des fiches de révision, des résumés et des notes. "
                    );
            case "VISUEL" ->
                    advice.append(
                            "Privilégiez les schémas, les cartes mentales et les vidéos explicatives. "
                    );
            case "PRATIQUE" ->
                    advice.append(
                            "Apprenez en réalisant des exercices et des mini-projets. "
                    );
            case "AUDITIF" ->
                    advice.append(
                            "Essayez les explications audio et reformulez les cours à voix haute. "
                    );
            case "COLLABORATIF" ->
                    advice.append(
                            "Travaillez en groupe et expliquez les notions à vos camarades. "
                    );
        }

        advice.append("Votre rythme préféré : ")
                .append(rhythm.label()).append(". ");

        switch (rhythm.preference()) {
            case "REGULIER" ->
                    advice.append(
                            "Planifiez de courtes séances de révision régulières. "
                    );
            case "APPROFONDI" ->
                    advice.append(
                            "Prévoyez des séances longues pour approfondir chaque notion. "
                    );
            case "RAPIDE" ->
                    advice.append(
                            "Fixez des objectifs courts et variez les exercices. "
                    );
            case "PROGRESSIF" ->
                    advice.append(
                            "Avancez étape par étape et accordez-vous des pauses. "
                    );
        }

        advice.append("Votre moment préféré : ")
                .append(moment.label()).append(". ");

        advice.append("Votre principale motivation : ")
                .append(motivation.label()).append(". ");

        advice.append(
                "Gardez cette motivation en définissant des objectifs d'apprentissage réguliers."
        );

        return advice.toString();
    }

    // ==========================================
    // 8. RECUPERER LE DERNIER PROFIL
    // ==========================================

    @Override
    @Transactional(readOnly = true)
    public LearningProfileResponseDTO getLatestProfile(UUID userId) {

        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException(
                    "Utilisateur introuvable"
            );
        }

        LearningProfile profile =
                profileRepository
                        .findFirstByUserIdOrderByCompletedAtDesc(userId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Aucun profil Learning DNA trouvé"
                                ));

        return mapToResponse(profile);
    }

    // ==========================================
    // 9. RECUPERER L'HISTORIQUE
    // ==========================================

    @Override
    @Transactional(readOnly = true)
    public List<LearningProfileResponseDTO> getProfileHistory(UUID userId) {

        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException(
                    "Utilisateur introuvable"
            );
        }

        return profileRepository
                .findByUserIdOrderByCompletedAtDesc(userId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // ==========================================
    // 10. CONVERTIR ENTITY EN DTO
    // ==========================================

    private LearningProfileResponseDTO mapToResponse(
            LearningProfile profile) {

        List<LearningAnswerResponseDTO> answerDTOs =
                profile.getAnswers().stream()
                        .map(answer ->
                                new LearningAnswerResponseDTO(
                                        answer.getQuestionNumber(),
                                        answer.getDimension(),
                                        answer.getAnswerCode(),
                                        answer.getAnswerLabel()
                                )
                        )
                        .toList();

        return new LearningProfileResponseDTO(
                profile.getId(),
                profile.getUser().getId(),
                profile.getDominantStyle(),
                profile.getDominantRhythm(),
                profile.getDominantMoment(),
                profile.getDominantMotivation(),
                profile.getPersona(),
                profile.getAdvice(),
                profile.getCompletedAt(),
                answerDTOs
        );
    }
}
