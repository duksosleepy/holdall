package com.xor.holdall.data.repository.customer.loyaltypoints;

import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.user.customer.loyaltypoint.LoyaltyPointTransaction;
import com.xor.holdall.data.model.user.customer.loyaltypoint.LoyaltyPointTransactionType;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;

public interface LoyaltyPointsTransactionRepository extends GWPagingSortingAndSearchRepo<LoyaltyPointTransaction, Long> {

    public LoyaltyPointTransaction findByReferenceIdAndTransactionTypeAndCustomerId(long referenceId, LoyaltyPointTransactionType transactionType,long customerId);

    public List<LoyaltyPointTransaction> findAllByCustomerIdAndCreationDateBetween(long customerId, LocalDateTime startDate, LocalDateTime endDate);

    public List<LoyaltyPointTransaction> findAllByTransactionTypeAndCustomerIdAndCreationDateBetween(LoyaltyPointTransactionType transactionType, long customerId, LocalDateTime startDate, LocalDateTime endDate);

    @Query("select COALESCE(sum(trn.points), 0) from LoyaltyPointTransaction trn where trn.transactionType = ?1 and trn.customer.id = ?2")
    public double findSumByTransactionTypeForCustomer(LoyaltyPointTransactionType transactionType, long customerId);

    @Query("select COALESCE(sum(trn.points), 0) from LoyaltyPointTransaction trn where trn.transactionType = ?1 and trn.creationDate between ?2 and ?3")
    public double findSumByTransactionTypeForDate(LoyaltyPointTransactionType transactionType, LocalDateTime startDateTime, LocalDateTime endDateTime);

}
