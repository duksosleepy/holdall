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
    /** name + role **/
    @Query("select u from Customer u where ((CONCAT(TRIM(u.firstName), ' ', TRIM(u.lastName)) like %?1%) or u.username like %?1% or u.mobileNo like %?1%) and u.id in (select apur.user.id from AppUserRole apur where apur.role in ?2)")
    public List<Customer> findDistinctByFilters(String filter, List<String> roles);

    /** name + role **/
    @Query("select u from Customer u where ((CONCAT(TRIM(u.firstName), ' ', TRIM(u.lastName)) like %?1%) or u.username like %?1% or u.mobileNo like %?1%) and u.id in (select apur.user.id from AppUserRole apur where apur.role in ?2)")
    public Page<Customer> findDistinctByFilters(String filter, List<String> roles, Pageable pageable);

    /** only roles **/
    @Query("select u from Customer u where u.id in (select apurd.user.id from AppUserRole apurd where apurd.role in ?1)")
    public Page<Customer> findDistinctByRoleRoleIn(List<String> roles, Pageable pageable);

    /** only roles **/
    @Query("select u from Customer u where u.id in (select apurd.user.id from AppUserRole apurd where apurd.role in ?1)")
    public List<Customer> findDistinctByRoleRoleIn(List<String> roles);

    /** name + role **/
    @Query("select count(u) from Customer u where ((CONCAT(TRIM(u.firstName), ' ', TRIM(u.lastName)) like %?1%) or u.username like %?1% or u.mobileNo like %?1%) and u.id in (select apurd.user.id from AppUserRole apurd where apurd.role in ?2)")
    public long countDistinctByUsernameNameAndRoles(String username, List<String> roles);

    /** only roles **/
    @Query("select count(u) from Customer u where u.id in (select apurd.user.id from AppUserRole apurd where apurd.role in ?1)")
    public long countDistinctByRoleRoleIn(List<String> roles);

    /** total by roles and regn date **/
    @Query("select count(u) from Customer u where u.id in (select apurd.user.id from AppUserRole apurd where apurd.role in ?1) and u.creationDate between ?2 and ?3")
    public Long countDistinctByRoleRoleInAndRegDate(List<String> roles, LocalDateTime startDate, LocalDateTime endDate);

}
