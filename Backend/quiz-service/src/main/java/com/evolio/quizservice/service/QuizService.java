package com.evolio.quizservice.service;

import com.evolio.quizservice.entity.Option;
import com.evolio.quizservice.entity.Question;
import com.evolio.quizservice.entity.Quiz;
import com.evolio.quizservice.repository.AttemptRepository;
import com.evolio.quizservice.repository.QuizRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class QuizService {

    private final QuizRepository quizRepository;
    private final AttemptRepository attemptRepository;

    @Transactional(readOnly = true)
    public List<Quiz> findAll(Long courseId) {
        return courseId == null ? quizRepository.findAll() : quizRepository.findByCourseId(courseId);
    }

    @Transactional(readOnly = true)
    public Quiz findById(Long id) {
        return quizRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Quiz introuvable : " + id));
    }

    public Quiz create(Quiz quiz) {
        quiz.setId(null);
        if (quiz.getQuestions() == null) {
            quiz.setQuestions(new java.util.ArrayList<>());
        }
        linkChildren(quiz, quiz.getQuestions());
        return quizRepository.save(quiz);
    }

    public Quiz update(Long id, Quiz data) {
        Quiz quiz = findById(id);
        quiz.setTitle(data.getTitle());
        quiz.setCourseId(data.getCourseId());
        quiz.setDuration(data.getDuration());
        quiz.setPassingScore(data.getPassingScore());
        // Remplace les questions (orphanRemoval supprime les anciennes), sauf si des étudiants y ont déjà répondu.
        // Sans "questions" (ou liste vide) dans le JSON, seules les informations générales sont modifiées
        // (Jackson ne peut pas distinguer les deux : la liste est initialisée par défaut dans l'entité).
        if (data.getQuestions() != null && !data.getQuestions().isEmpty()) {
            ensureNoAttempts(id, "remplacer les questions");
            quiz.getQuestions().clear();
            quiz.getQuestions().addAll(data.getQuestions());
            linkChildren(quiz, data.getQuestions());
        }
        return quizRepository.saveAndFlush(quiz);
    }

    public void delete(Long id) {
        Quiz quiz = findById(id);
        ensureNoAttempts(id, "supprimer le quiz");
        quizRepository.delete(quiz);
    }

    // Protège l'historique des tentatives : les réponses des étudiants référencent les questions
    private void ensureNoAttempts(Long quizId, String action) {
        if (attemptRepository.existsByQuizId(quizId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Impossible de " + action + " : des tentatives existent déjà pour le quiz " + quizId);
        }
    }

    public Quiz addQuestion(Long quizId, Question question) {
        Quiz quiz = findById(quizId);
        quiz.getQuestions().add(question);
        linkChildren(quiz, List.of(question));
        return quizRepository.saveAndFlush(quiz);
    }

    // Les références inverses (@JsonIgnore) ne viennent pas du JSON : on les rétablit ici,
    // et on ignore les ids envoyés pour toujours créer de nouvelles lignes.
    private void linkChildren(Quiz quiz, List<Question> questions) {
        for (Question question : questions) {
            question.setId(null);
            question.setQuiz(quiz);
            if (question.getOptions() == null) {
                question.setOptions(new java.util.ArrayList<>());
            }
            for (Option option : question.getOptions()) {
                option.setId(null);
                option.setQuestion(question);
            }
        }
    }
}
