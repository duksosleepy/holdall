package com.xor.holdall.data.repository.customer;

import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.user.customer.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CustomerRepository extends GWPagingSortingAndSearchRepo<Customer, Long> {

    public Customer findByUserAccountId(Long id);

    public Customer findByMobileNo(String mobileNo);

    public Customer findByEmail(String emailId);

    /**
     * name + email + mobile
     **/
    @Query("select u from Customer u where ((CONCAT(TRIM(u.firstName), ' ', TRIM(u.lastName)) like %?1%) or u.email like %?1% or u.mobileNo like %?1%)")
    public List<Customer> findDistinctByFilters(String filter);

    /**
     * name + email + mobile and pageable
     **/
    @Query("select u from Customer u where ((CONCAT(TRIM(u.firstName), ' ', TRIM(u.lastName)) like %?1%) or u.email like %?1% or u.mobileNo like %?1%)")
    public Page<Customer> findDistinctByFilters(String filter, Pageable pageable);

    /**
     * count by name + email + mobile
     **/
    @Query("select count(u) from Customer u where ((CONCAT(TRIM(u.firstName), ' ', TRIM(u.lastName)) like %?1%) or u.email like %?1% or u.mobileNo like %?1%)")
    public long countDistinctByUsername(String username);

    /**
     * total registration date
     **/
    @Query("select count(u) from Customer u where u.creationDate between ?1 and ?2")
    public Long countDistinctByRegDate(LocalDateTime startDate, LocalDateTime endDate);

}
