package com.xor.holdall.data.model.product;

import javax.persistence.Column;
import javax.persistence.Embeddable;
import java.io.Serializable;

@Embeddable
public class ProductQuestion implements Serializable {

    @Column(columnDefinition = "text default ''")
    private String question;

    @Column(columnDefinition = "text default ''")
    private String answer;

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }
}