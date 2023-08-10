package com.xor.holdall.data.model.testimonial;

import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.domain.model.entities.AuditableEntity;
import org.springframework.data.domain.Sort;

import javax.annotation.Nonnull;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.validation.constraints.NotBlank;

@Entity
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = {"clientName"}, defaultSortProperties = {
        "clientName"}, defaultSortDirection = Sort.Direction.ASC)
public class ClientTestimonial extends AuditableEntity {

    @Nonnull
    @NotBlank(message = "Please enter testimonial")
    @Column(columnDefinition = "text default ''")
    private String testimonialText;

    @Nonnull
    @NotBlank(message = "Please enter testimonial VN")
    @Column(columnDefinition = "text default ''")
    private String testimonialTextVN;

    @Nonnull
    @NotBlank(message = "Please enter testimonial")
    private String clientName;

    @Nonnull
    public String getTestimonialText() {
        return testimonialText;
    }

    public void setTestimonialText(@Nonnull String testimonialText) {
        this.testimonialText = testimonialText;
    }

    @Nonnull
    public String getTestimonialTextVN() {
        return testimonialTextVN;
    }

    public void setTestimonialTextVN(@Nonnull String testimonialTextVN) {
        this.testimonialTextVN = testimonialTextVN;
    }

    @Nonnull
    public String getClientName() {
        return clientName;
    }

    public void setClientName(@Nonnull String clientName) {
        this.clientName = clientName;
    }
}
