package com.xor.holdall.data.repository.salesorder;

import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.postal.PostalWard;
import com.xor.holdall.data.model.salesorder.SalesOrder;
import com.xor.holdall.data.model.salesorder.SalesOrderStatus;
import com.xor.holdall.data.model.user.customer.Customer;
import com.xor.holdall.data.model.warehouse.Warehouse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface SalesOrderRepository extends GWPagingSortingAndSearchRepo<SalesOrder, Long> {

    /* New Methods */
    @Query("select count(salesOrder.id) from SalesOrder salesOrder where salesOrder.orderStatus in (?1) and salesOrder.orderDate between ?2 and ?3 and salesOrder.warehouse in (?4)")
    public int getTotalOrdersForDate(List<SalesOrderStatus> orderStatus, LocalDate startDate, LocalDate endDate, List<Warehouse> warehouses);

    /* End New Methods */


    public Long countAllByCouponAppliedAndOrderStatusIn(String couponCode, List<SalesOrderStatus> salesOrderStatuses);

    public Long countAllByCouponAppliedAndCustomerIdAndOrderStatusIn(String couponCode, Long customerId, List<SalesOrderStatus> salesOrderStatuses);

    public List<SalesOrder> findAllByCustomerIdAndOrderStatusInOrderByCreationDateDesc(Long id,
                                                                                       List<SalesOrderStatus> status);

    public Page<SalesOrder> findAllByCustomerIdAndOrderStatusInOrderByCreationDateDesc(Long id,
                                                                                       List<SalesOrderStatus> status,
                                                                                       Pageable page);

    public List<SalesOrder> findByOrderStatusAndWarehouseIn(SalesOrderStatus status, List<Warehouse> warehouses);

    public SalesOrder findByPaymentInfoOrderId(String orderId);

    @Query("select sum(so.orderSubTotal) from SalesOrder so where so.orderDate between ?1 and ?2 and so.orderStatus in (?3) and so.warehouse in (?4)")
    public Double getOrdersTotalByDateAndStatusAndWarehouseIn(LocalDate startDate, LocalDate endDate,
                                                              List<SalesOrderStatus> status, List<Warehouse> warehouses);

    @Query("select sum(so.totalDiscount) from SalesOrder so where so.orderDate between ?1 and ?2 and so.orderStatus in (?3) and so.warehouse in (?4)")
    public Double getOrdersTotalDiscountByDateAndStatusAndWarehouseIn(LocalDate startDate, LocalDate endDate,
                                                                      List<SalesOrderStatus> status, List<Warehouse> warehouses);

    @Query("select sum(so.orderSubTotal - so.totalDiscount) from SalesOrder so where so.orderDate between ?1 and ?2 and so.orderStatus in (?3) and so.warehouse in (?4)")
    public Double getOrdersTotalCustomerSaleByDateAndStatusAndWarehouseIn(LocalDate startDate, LocalDate endDate,
                                                                          List<SalesOrderStatus> status, List<Warehouse> warehouses);

    @Query("select so from SalesOrder so where so.orderDate between ?1 and ?2 and so.orderStatus in (?3) and so.warehouse in (?4) order by so.creationDate DESC")
    public List<SalesOrder> getOrdersByDateListAndStatusAndWarehouseIn(LocalDate startDate, LocalDate endDate,
                                                                       List<SalesOrderStatus> status, List<Warehouse> warehouses);

    @Query("select count(so) from SalesOrder so where so.orderDate between ?1 and ?2 and so.orderStatus in (?3) and so.warehouse in (?4) order by so.creationDate DESC")
    public int countOrdersByDateListAndStatusAndWarehouseIn(LocalDate startDate, LocalDate endDate,
                                                            List<SalesOrderStatus> status, List<Warehouse> warehouses);

    @Query("select so from SalesOrder so where so.orderDate between ?1 and ?2 and so.orderStatus in (?3) and so.warehouse in (?4) and so.isExchangeOrder = (?5) order by so.creationDate DESC")
    public Page<SalesOrder> getOrdersByDateAndStatusAndWarehouseIn(LocalDate startDate, LocalDate endDate,
                                                                   List<SalesOrderStatus> status, List<Warehouse> warehouses, boolean fetchExchangeOrders, Pageable page);

    @Query("select so from SalesOrder so where so.orderDate between ?1 and ?2 and so.orderStatus in (?3) and so.warehouse in (?4) order by so.creationDate DESC")
    public Page<SalesOrder> getOrdersByDateAndStatusAndWarehouseIn(LocalDate startDate, LocalDate endDate,
                                                                   List<SalesOrderStatus> status, List<Warehouse> warehouses, Pageable page);

    @Query("select count(so.id) from SalesOrder so where so.orderDate between ?1 and ?2 and so.orderStatus in (?3) and so.warehouse in (?4) and so.isExchangeOrder = (?5) order by so.creationDate DESC")
    public long countOrdersByDateAndStatusAndWarehouseIn(LocalDate startDate, LocalDate endDate,
                                                         List<SalesOrderStatus> status, List<Warehouse> warehouses, boolean fetchExchangeOrders);

    @Query("select count(so.id) from SalesOrder so where so.orderDate between ?1 and ?2 and so.orderStatus in (?3) and so.warehouse in (?4) order by so.creationDate DESC")
    public long countOrdersByDateAndStatusAndWarehouseIn(LocalDate startDate, LocalDate endDate,
                                                         List<SalesOrderStatus> status, List<Warehouse> warehouses);

    @Query("select so from SalesOrder so where (so.orderNo like (%?1%) or so.customer.firstName like (%?1%) or so.customer.lastName like (%?1%) or so.customer.email like (%?1%) or so.customer.mobileNo like (%?1%)) and so.orderDate between ?2 and ?3 and so.orderStatus in (?4) and so.warehouse in (?5) and so.isExchangeOrder = (?6) order by so.creationDate DESC")
    public Page<SalesOrder> getOrdersByFilter(String name,
                                              LocalDate startDate, LocalDate endDate,
                                              List<SalesOrderStatus> status, List<Warehouse> warehouses, boolean fetchExchangeOrders, Pageable page);

    @Query("select so from SalesOrder so where (so.orderNo like (%?1%) or so.customer.firstName like (%?1%) or so.customer.lastName like (%?1%) or so.customer.email like (%?1%) or so.customer.mobileNo like (%?1%)) and so.orderDate between ?2 and ?3 and so.orderStatus in (?4) and so.warehouse in (?5) order by so.creationDate DESC")
    public Page<SalesOrder> getOrdersByFilter(String name,
                                              LocalDate startDate, LocalDate endDate,
                                              List<SalesOrderStatus> status, List<Warehouse> warehouses, Pageable page);

    @Query("select so from SalesOrder so where (so.orderNo like (%?1%) or so.customer.firstName like (%?1%) or so.customer.lastName like (%?1%) or so.customer.email like (%?1%) or so.customer.mobileNo like (%?1%)) and so.orderDate between ?2 and ?3 and so.orderStatus in (?4) and so.warehouse in (?5) order by so.creationDate DESC")
    public List<SalesOrder> getOrdersByFilter(String name,
                                              LocalDate startDate, LocalDate endDate,
                                              List<SalesOrderStatus> status, List<Warehouse> warehouses);

    @Query("select count(so.id) from SalesOrder so where (so.orderNo like (%?1%) or so.customer.firstName like (%?1%) or so.customer.lastName like (%?1%) or so.customer.email like (%?1%) or so.customer.mobileNo like (%?1%)) and so.orderDate between ?2 and ?3 and so.orderStatus in (?4) and so.warehouse in (?5) and so.isExchangeOrder = (?6) order by so.creationDate DESC")
    public long countOrdersByFilter(String name,
                                    LocalDate startDate, LocalDate endDate,
                                    List<SalesOrderStatus> status, List<Warehouse> warehouses, boolean fetchExchangeOrders);

    @Query("select count(so.id) from SalesOrder so where (so.orderNo like (%?1%) or so.customer.firstName like (%?1%) or so.customer.lastName like (%?1%) or so.customer.email like (%?1%) or so.customer.mobileNo like (%?1%)) and so.orderDate between ?2 and ?3 and so.orderStatus in (?4) and so.warehouse in (?5) order by so.creationDate DESC")
    public long countOrdersByFilter(String name,
                                    LocalDate startDate, LocalDate endDate,
                                    List<SalesOrderStatus> status, List<Warehouse> warehouses);

    @Query("select sum((soItem.price - (soItem.price * (soItem.discount / 100))) * (soItem.quantity)) from SalesOrder so, SalesOrderItem soItem where soItem.order.id = so.id and (so.customer not in (?1) and so.orderDate between ?2 and ?3 and so.orderStatus in (?4) and so.warehouse in (?5)) order by so.creationDate DESC")
    public Double getTotalSalesByCustomersNotIn(List<Customer> customers, LocalDate startDate, LocalDate endDate,
                                                List<SalesOrderStatus> status, List<Warehouse> warehouses);

    @Query("select sum((soItem.price - (soItem.price * (soItem.discount / 100))) * (soItem.quantity)) from SalesOrder so, SalesOrderItem soItem where soItem.order.id = so.id and (so.customer.id in (?1) and so.orderDate between ?2 and ?3 and so.orderStatus in (?4) and so.warehouse in (?5)) order by so.creationDate DESC")
    public Double getTotalSalesByCustomers(List<Long> customers, LocalDate startDate, LocalDate endDate,
                                           List<SalesOrderStatus> status, List<Warehouse> warehouses);

    @Query("select sum((soItem.price - (soItem.price * (soItem.discount / 100))) * (soItem.quantity)) from SalesOrder so, SalesOrderItem soItem where soItem.order.id = so.id and so.orderDate between ?1 and ?2 and so.orderStatus in (?3) and so.warehouse in (?4) order by so.creationDate DESC")
    public Double getTotalSalesByDate(LocalDate startDate, LocalDate endDate,
                                      List<SalesOrderStatus> status, List<Warehouse> warehouses);

    @Query("select min((soItem.price - (soItem.price * (soItem.discount / 100))) * (soItem.quantity)) from SalesOrder so, SalesOrderItem soItem where soItem.order.id = so.id and so.orderDate between ?1 and ?2 and so.orderStatus in (?3) and so.warehouse in (?4) order by so.creationDate DESC")
    public Double getMinOrderValueByDate(LocalDate startDate, LocalDate endDate,
                                         List<SalesOrderStatus> status, List<Warehouse> warehouses);

    @Query("select max((soItem.price - (soItem.price * (soItem.discount / 100))) * (soItem.quantity)) from SalesOrder so, SalesOrderItem soItem where soItem.order.id = so.id and so.orderDate between ?1 and ?2 and so.orderStatus in (?3) and so.warehouse in (?4) order by so.creationDate DESC")
    public Double getMaxOrderValueByDate(LocalDate startDate, LocalDate endDate,
                                         List<SalesOrderStatus> status, List<Warehouse> warehouses);

    @Query("select sum((soItem.price * (soItem.discount / 100)) * (soItem.quantity)) from SalesOrder so, SalesOrderItem soItem where soItem.order.id = so.id and so.orderDate between ?1 and ?2 and so.orderStatus in (?3) and so.warehouse in (?4) order by so.creationDate DESC")
    public Double getTotalDiscountByDate(LocalDate startDate, LocalDate endDate,
                                         List<SalesOrderStatus> status, List<Warehouse> warehouses);

    @Query("select so from SalesOrder so where so.customer.billingAddress.ward in (?1) and so.orderDate between ?2 and ?3 and so.orderStatus in (?4) and so.warehouse in (?5) order by so.creationDate DESC")
    public List<SalesOrder> getOrdersByState(List<PostalWard> wards,
                                             LocalDate startDate, LocalDate endDate,
                                             List<SalesOrderStatus> status, List<Warehouse> warehouses);

    @Query("select sum(so.orderSubTotal - so.totalDiscount - ((select sum(totalRefundAmount) from SalesOrderRefund sorf where sorf.forOrder.id = so.id) + (select sum(totalReturnAmount) from SalesReturn sor where sor.forOrder.id = so.id))) from SalesOrder so where so.billingAddress.ward in (?1) and so.orderDate between ?2 and ?3 and so.orderStatus in (?4) and so.warehouse in (?5) order by so.creationDate DESC")
    public Double getTotalSubTotalByState(List<PostalWard> wards, LocalDate startDate, LocalDate endDate,
                                          List<SalesOrderStatus> status, List<Warehouse> warehouses);

    @Query(value = "select so.customer as customer, sum(so.totalAmount - ((select sum(totalRefundAmount) from SalesOrderRefund sorf where sorf.forOrder.id = so.id) + (select sum(totalReturnAmount) from SalesReturn sor where sor.forOrder.id = so.id))) as total from SalesOrder so where so.orderDate between ?1 and ?2 and so.orderStatus in (?3) and so.warehouse in (?4) group by so.customer order by sum(so.totalAmount) desc")
    public List<TopCustomerDataProjection> getTopCustomerIdsByDate(LocalDate startDate, LocalDate endDate,
                                                                   List<SalesOrderStatus> status, List<Warehouse> warehouses, Pageable pageable);

}