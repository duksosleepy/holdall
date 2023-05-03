package com.xor.holdall.endpoint.faq;

import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.holdall.data.model.faq.Question;
import com.xor.holdall.data.repository.faq.QuestionRepository;
import dev.hilla.Endpoint;
import dev.hilla.Nonnull;

import javax.annotation.Nullable;
import java.util.List;

@Endpoint
@AnonymousAllowed
public class FAQEndpoint {

    private final QuestionRepository faqRepo;

    FAQEndpoint(QuestionRepository faqRepo) {
        this.faqRepo = faqRepo;
    }

    @Nonnull
    public List<@Nonnull Question> getFaqs() {
        return CommonUtils.iterableToList(this.faqRepo.findAll());
    }

    @Nonnull
    public List<@Nonnull Question> findAllByQuestionContainsOrAnswerContains(String query) {
        return faqRepo.findAllByQuestionContainsOrAnswerContains(query, query);
    }
}
