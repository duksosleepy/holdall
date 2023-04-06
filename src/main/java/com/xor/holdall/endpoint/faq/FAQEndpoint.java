package com.xor.holdall.endpoint.faq;

import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.springboot.data.service.FilterableCrudService;
import com.xor.holdall.data.model.faq.Question;
import com.xor.holdall.data.repository.faq.QuestionRepository;
import dev.hilla.Endpoint;
import dev.hilla.Nonnull;

import java.util.List;

@Endpoint
@AnonymousAllowed
public class FAQEndpoint {

    private final FilterableCrudService<Question, String> service;

    FAQEndpoint(QuestionRepository faqRepo) {
        this.service = FilterableCrudService.createService(faqRepo);
    }

    @Nonnull
    public List<@Nonnull Question> getFaqs() {
        return CommonUtils.iterableToList(this.service.findAll());
    }
}
