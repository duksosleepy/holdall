package com.xor.holdall.data.service.user;

import com.xor.groundwork.springboot.data.service.AbstractEntityFilterableCrudService;
import com.xor.holdall.data.model.user.customer.business.Business;
import com.xor.holdall.data.repository.customer.BusinessRepository;
import org.springframework.stereotype.Service;

@Service
public class BusinessService extends AbstractEntityFilterableCrudService<Business, String> {

    protected BusinessService(BusinessRepository repo) {
        super(repo);
    }

}
