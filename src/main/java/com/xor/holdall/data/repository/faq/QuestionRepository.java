package com.xor.holdall.data.repository.faq;

import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.faq.Question;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuestionRepository extends GWPagingSortingAndSearchRepo<Question, Long> {
    public List<Question> findAllByQuestionContainsOrAnswerContains(String question, String answer);
}
