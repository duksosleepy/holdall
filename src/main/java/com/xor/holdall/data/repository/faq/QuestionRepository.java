package com.xor.holdall.data.repository.faq;

import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.faq.Question;
import org.springframework.stereotype.Repository;

@Repository
public interface QuestionRepository extends GWPagingSortingAndSearchRepo<Question, Long> {
}
