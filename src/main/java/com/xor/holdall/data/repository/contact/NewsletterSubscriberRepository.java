package com.xor.holdall.data.repository.contact;

import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.contact.NewsletterSubscriber;

public interface NewsletterSubscriberRepository extends GWPagingSortingAndSearchRepo<NewsletterSubscriber, Long> {
    public NewsletterSubscriber findByMailId(String mailId);
}
