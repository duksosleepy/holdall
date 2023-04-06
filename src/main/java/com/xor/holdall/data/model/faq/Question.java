package com.xor.holdall.data.model.faq;

import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.sdaf.SoftDeleteAndFetch;
import com.xor.groundwork.domain.model.entities.UIOrdredAuditableEntity;
import dev.hilla.Nonnull;
import org.springframework.data.domain.Sort.Direction;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.validation.constraints.NotBlank;

@Entity
@SoftDeleteAndFetch
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = { "question" }, defaultSortProperties = {
        "uiOrder" }, defaultSortDirection = Direction.ASC)
public class Question extends UIOrdredAuditableEntity {

    @Nonnull
    @NotBlank
    @Column(columnDefinition = "text default ''")
    private String question;

    @Nonnull
    @NotBlank
    @Column(columnDefinition = "MEDIUMTEXT default ''")
    private String answer;

    public String getQuestion() {
        return this.question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public String getAnswer() {
        return this.answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }
}
