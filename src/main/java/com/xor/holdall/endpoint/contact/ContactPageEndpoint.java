package com.xor.holdall.endpoint.contact;

import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.xor.groundwork.result.OperationResult;
import com.xor.holdall.config.AppMailSenderHelper;
import com.xor.holdall.data.model.contact.ContactFormData;
import com.xor.holdall.data.model.contact.NewsletterSubscriber;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.repository.contact.NewsletterSubscriberRepository;
import dev.hilla.Endpoint;
import dev.hilla.Nonnull;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.security.RolesAllowed;
import java.util.List;
import java.util.Objects;

@Endpoint
@AnonymousAllowed
public class ContactPageEndpoint {

    private final AppMailSenderHelper mailSenderHelper;
    private final NewsletterSubscriberRepository newsletterSubscriberRepository;

    public ContactPageEndpoint(AppMailSenderHelper mailSenderHelper, NewsletterSubscriberRepository newsletterSubscriberRepository) {
        this.mailSenderHelper = mailSenderHelper;
        this.newsletterSubscriberRepository = newsletterSubscriberRepository;
    }

    @Nonnull
    public boolean sendContactMail(@Nonnull ContactFormData contactData) {
        if (Objects.isNull(contactData)) {
            return false;
        }

        try {
            new Thread(new Runnable() {
                @Override
                public void run() {
                    StringBuilder data = new StringBuilder();
                    data.append("<div>Name: " + contactData.getName() + "</div>");
                    data.append("<div>Email: " + contactData.getEmail() + "</div>");
                    data.append("<div>Contact No: " + contactData.getPhone() + "</div>");
                    data.append("<div>" + contactData.getDescription() + "</div>");

//                    mailSenderHelper.sendMail(contactData.getSubject(), data.toString(), true,
//                            "finolex@brand-bucket.com");
                }
            }).start();
        } catch (Exception e) {
        }

        return true;
    }
    public OperationResult<Boolean> subscribeNewsLetter(NewsletterSubscriber newsletterSubscriber) {
        var foundNewsletterSubscriber = newsletterSubscriberRepository.findByMailId(newsletterSubscriber.getMailId());
        if (Objects.isNull(foundNewsletterSubscriber)) {
            newsletterSubscriberRepository.save(newsletterSubscriber);
            return OperationResult.ok(true);
        }

        return OperationResult.error("Already subscribed!");
    }

}
