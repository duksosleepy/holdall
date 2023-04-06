package com.xor.holdall.data.repository.user;

import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.user.ForgotPasswordDetails;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ForgotPasswordDetailsRepository extends GWPagingSortingAndSearchRepo<ForgotPasswordDetails, Long> {
    public ForgotPasswordDetails findByUserToken(String token);

    public List<ForgotPasswordDetails> findByForUserId(Long id);
}
