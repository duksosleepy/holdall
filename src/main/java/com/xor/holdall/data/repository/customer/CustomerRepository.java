package com.xor.holdall.data.repository.customer;

import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.salesorder.SalesOrderStatus;
import com.xor.holdall.data.model.user.customer.Customer;
import com.xor.holdall.data.model.warehouse.Warehouse;
import com.xor.holdall.data.repository.salesorder.TopCustomerOnlineDataProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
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


    @Query("select cust as customer, (" +
            "(select COALESCE(sum(COALESCE(so.totalAmount, 0) - ((select COALESCE(sum(totalRefundAmount), 0) from SalesOrderRefund sorf where sorf.forOrder.id = so.id) + (select COALESCE(sum(totalReturnAmount), 0) from SalesReturn sor where sor.forOrder.id = so.id))), 0) from SalesOrder so where so.customer = cust and so.orderDate between ?1 and ?2 and so.warehouse in (?3) and so.orderStatus in (?4))" +
            " + " +
            "(select COALESCE(sum(invoice.totalAmount) , 0) from SalesInvoice invoice where invoice.customer = cust and invoice.invoiceDate between ?1 and ?2 and invoice.warehouse in ?3))" +
            " as total from Customer cust order by total desc ")
    public List<TopCustomerOnlineDataProjection> getTopCustomers(LocalDate startDate, LocalDate endDate,
                                                                 List<Warehouse> warehouses, List<SalesOrderStatus> status, Pageable pageable);

    @Query("select cust as customer, " +
            "(select COALESCE(sum(COALESCE(so.totalAmount, 0) - ((select COALESCE(sum(totalRefundAmount), 0) from SalesOrderRefund sorf where sorf.forOrder.id = so.id) + (select COALESCE(sum(totalReturnAmount), 0) from SalesReturn sor where sor.forOrder.id = so.id))), 0) from SalesOrder so where so.customer = cust and so.orderDate between ?1 and ?2 and so.warehouse in (?3) and so.orderStatus in (?4))" +
            " as total from Customer cust order by total desc ")
    public List<TopCustomerOnlineDataProjection> getOnlineTopCustomers(LocalDate startDate, LocalDate endDate,
                                                                 List<Warehouse> warehouses, List<SalesOrderStatus> status, Pageable pageable);

    @Query("select cust as customer, " +
            "(select COALESCE(sum(invoice.totalAmount) , 0) from SalesInvoice invoice where invoice.customer = cust and invoice.invoiceDate between ?1 and ?2 and invoice.warehouse in ?3)" +
            " as total from Customer cust order by total desc ")
    public List<TopCustomerOnlineDataProjection> getOfflineTopCustomers(LocalDate startDate, LocalDate endDate,
                                                                 List<Warehouse> warehouses, List<SalesOrderStatus> status, Pageable pageable);

}


//    select cust as customer, (((select COALESCE(sum(so.totalAmount), 0) from com.xor.holdall.data.model.salesorder.SalesOrder so where so.orderDate between ?1 and ?2 and so.orderStatus in (?3) and so.warehouse in (?4) so.customer = cust)) + 0) as total from com.xor.holdall.data.model.user.customer.Customer cust order by total desc