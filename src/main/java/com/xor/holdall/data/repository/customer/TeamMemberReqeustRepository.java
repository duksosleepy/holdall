package com.xor.holdall.data.repository.customer;

import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.user.customer.Customer;
import com.xor.holdall.data.model.user.customer.business.Business;
import com.xor.holdall.data.model.user.customer.business.TeamMemberRequest;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TeamMemberReqeustRepository extends GWPagingSortingAndSearchRepo<TeamMemberRequest, Long> {
    public List<TeamMemberRequest> findAllByFromEntityAndToEntity(Business fromEntity, Customer toEntity);

    public List<TeamMemberRequest> findAllByFromEntity(Business fromEntity);

    public List<TeamMemberRequest> findAllByToEntity(Customer toEntity);
}