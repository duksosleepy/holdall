package com.xor.holdall.data.repository.salesorder;

import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.postal.PostalState;
import com.xor.holdall.data.model.salesorder.SalesOrder;
import com.xor.holdall.data.model.salesorder.SalesOrderStatus;
import com.xor.holdall.data.model.user.customer.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface SalesOrderRepository extends GWPagingSortingAndSearchRepo<SalesOrder, Long> {
        public Page<SalesOrder> findAllByCustomerIdAndOrderStatusInOrderByCreationDateDesc(Long id,
                        List<SalesOrderStatus> status,
                        Pageable page);

        public List<SalesOrder> findByOrderStatus(SalesOrderStatus status);

        public SalesOrder findByPaymentInfoOrderId(String orderId);

        @Query("select sum(so.orderSubTotal) from SalesOrder so where so.orderDate between ?1 and ?2 and so.orderStatus in (?3)")
        public Double getOrdersTotalByDate(LocalDate startDate, LocalDate endDate,
                        List<SalesOrderStatus> status);

        @Query("select sum(so.totalDiscount) from SalesOrder so where so.orderDate between ?1 and ?2 and so.orderStatus in (?3)")
        public Double getOrdersTotalDiscountByDate(LocalDate startDate, LocalDate endDate,
                        List<SalesOrderStatus> status);

        @Query("select sum(so.orderSubTotal - so.totalDiscount) from SalesOrder so where so.orderDate between ?1 and ?2 and so.orderStatus in (?3)")
        public Double getOrdersTotalCustomerSaleByDate(LocalDate startDate, LocalDate endDate,
                        List<SalesOrderStatus> status);

        @Query("select so from SalesOrder so where so.orderDate between ?1 and ?2 and so.orderStatus in (?3) order by so.creationDate DESC")
        public List<SalesOrder> getOrdersByDateList(LocalDate startDate, LocalDate endDate,
                        List<SalesOrderStatus> status);

        @Query("select count(so) from SalesOrder so where so.orderDate between ?1 and ?2 and so.orderStatus in (?3) order by so.creationDate DESC")
        public int countOrdersByDateList(LocalDate startDate, LocalDate endDate,
                        List<SalesOrderStatus> status);

        @Query("select so from SalesOrder so where so.orderDate between ?1 and ?2 and so.orderStatus in (?3) and so.isExchangeOrder = (?4) order by so.creationDate DESC")
        public Page<SalesOrder> getOrdersByDate(LocalDate startDate, LocalDate endDate,
                        List<SalesOrderStatus> status, boolean fetchExchangeOrders, Pageable page);

        @Query("select so from SalesOrder so where so.orderDate between ?1 and ?2 and so.orderStatus in (?3) order by so.creationDate DESC")
        public Page<SalesOrder> getOrdersByDate(LocalDate startDate, LocalDate endDate,
                        List<SalesOrderStatus> status, Pageable page);

        @Query("select count(so.id) from SalesOrder so where so.orderDate between ?1 and ?2 and so.orderStatus in (?3) and so.isExchangeOrder = (?4) order by so.creationDate DESC")
        public long countOrdersByDate(LocalDate startDate, LocalDate endDate,
                        List<SalesOrderStatus> status, boolean fetchExchangeOrders);

        @Query("select count(so.id) from SalesOrder so where so.orderDate between ?1 and ?2 and so.orderStatus in (?3) order by so.creationDate DESC")
        public long countOrdersByDate(LocalDate startDate, LocalDate endDate,
                        List<SalesOrderStatus> status);

        @Query("select so from SalesOrder so where (so.orderNo like (%?1%) or so.customer.firstName like (%?1%) or so.customer.lastName like (%?1%) or so.customer.username like (%?1%) or so.customer.mobileNo like (%?1%)) and so.orderDate between ?2 and ?3 and so.orderStatus in (?4) and so.isExchangeOrder = (?5) order by so.creationDate DESC")
        public Page<SalesOrder> getOrdersByFilter(String name,
                        LocalDate startDate, LocalDate endDate,
                        List<SalesOrderStatus> status, boolean fetchExchangeOrders, Pageable page);

        @Query("select so from SalesOrder so where (so.orderNo like (%?1%) or so.customer.firstName like (%?1%) or so.customer.lastName like (%?1%) or so.customer.username like (%?1%) or so.customer.mobileNo like (%?1%)) and so.orderDate between ?2 and ?3 and so.orderStatus in (?4) order by so.creationDate DESC")
        public Page<SalesOrder> getOrdersByFilter(String name,
                        LocalDate startDate, LocalDate endDate,
                        List<SalesOrderStatus> status, Pageable page);

        @Query("select so from SalesOrder so where (so.orderNo like (%?1%) or so.customer.firstName like (%?1%) or so.customer.lastName like (%?1%) or so.customer.username like (%?1%) or so.customer.mobileNo like (%?1%)) and so.orderDate between ?2 and ?3 and so.orderStatus in (?4) order by so.creationDate DESC")
        public List<SalesOrder> getOrdersByFilter(String name,
                        LocalDate startDate, LocalDate endDate,
                        List<SalesOrderStatus> status);

        @Query("select count(so.id) from SalesOrder so where (so.orderNo like (%?1%) or so.customer.firstName like (%?1%) or so.customer.lastName like (%?1%) or so.customer.username like (%?1%) or so.customer.mobileNo like (%?1%)) and so.orderDate between ?2 and ?3 and so.orderStatus in (?4) and so.isExchangeOrder = (?5) order by so.creationDate DESC")
        public long countOrdersByFilter(String name,
                        LocalDate startDate, LocalDate endDate,
                        List<SalesOrderStatus> status, boolean fetchExchangeOrders);

        @Query("select count(so.id) from SalesOrder so where (so.orderNo like (%?1%) or so.customer.firstName like (%?1%) or so.customer.lastName like (%?1%) or so.customer.username like (%?1%) or so.customer.mobileNo like (%?1%)) and so.orderDate between ?2 and ?3 and so.orderStatus in (?4) order by so.creationDate DESC")
        public long countOrdersByFilter(String name,
                        LocalDate startDate, LocalDate endDate,
                        List<SalesOrderStatus> status);

        @Query("select sum((soItem.price - (soItem.price * (soItem.discount / 100))) * (soItem.quantity - soItem.refundedQuantity)) from SalesOrder so, SalesOrderItem soItem where soItem.order.id = so.id and (so.customer not in (?1) and so.orderDate between ?2 and ?3 and so.orderStatus in (?4)) order by so.creationDate DESC")
        public Double getTotalSalesByCustomersNotIn(List<Customer> customers, LocalDate startDate, LocalDate endDate,
                        List<SalesOrderStatus> status);

        @Query("select sum((soItem.price - (soItem.price * (soItem.discount / 100))) * (soItem.quantity - soItem.refundedQuantity)) from SalesOrder so, SalesOrderItem soItem where soItem.order.id = so.id and (so.customer.id in (?1) and so.orderDate between ?2 and ?3 and so.orderStatus in (?4)) order by so.creationDate DESC")
        public Double getTotalSalesByCustomers(List<Long> customers, LocalDate startDate, LocalDate endDate,
                        List<SalesOrderStatus> status);

        @Query("select sum((soItem.price - (soItem.price * (soItem.discount / 100))) * (soItem.quantity - soItem.refundedQuantity)) from SalesOrder so, SalesOrderItem soItem where soItem.order.id = so.id and so.orderDate between ?1 and ?2 and so.orderStatus in (?3) order by so.creationDate DESC")
        public Double getTotalSalesByDate(LocalDate startDate, LocalDate endDate,
                        List<SalesOrderStatus> status);

        @Query("select min((soItem.price - (soItem.price * (soItem.discount / 100))) * (soItem.quantity - soItem.refundedQuantity)) from SalesOrder so, SalesOrderItem soItem where soItem.order.id = so.id and so.orderDate between ?1 and ?2 and so.orderStatus in (?3) order by so.creationDate DESC")
        public Double getMinOrderValueByDate(LocalDate startDate, LocalDate endDate,
                        List<SalesOrderStatus> status);

        @Query("select max((soItem.price - (soItem.price * (soItem.discount / 100))) * (soItem.quantity - soItem.refundedQuantity)) from SalesOrder so, SalesOrderItem soItem where soItem.order.id = so.id and so.orderDate between ?1 and ?2 and so.orderStatus in (?3) order by so.creationDate DESC")
        public Double getMaxOrderValueByDate(LocalDate startDate, LocalDate endDate,
                        List<SalesOrderStatus> status);

        @Query("select sum((soItem.price * (soItem.discount / 100)) * (soItem.quantity - soItem.refundedQuantity)) from SalesOrder so, SalesOrderItem soItem where soItem.order.id = so.id and so.orderDate between ?1 and ?2 and so.orderStatus in (?3) order by so.creationDate DESC")
        public Double getTotalDiscountByDate(LocalDate startDate, LocalDate endDate,
                        List<SalesOrderStatus> status);

        @Query("select so from SalesOrder so where so.customer.billingAddress.state = (?1) and so.orderDate between ?2 and ?3 and so.orderStatus in (?4) order by so.creationDate DESC")
        public List<SalesOrder> getOrdersByState(PostalState state,
                        LocalDate startDate, LocalDate endDate,
                        List<SalesOrderStatus> status);

        @Query("select sum(so.orderSubTotal - so.totalDiscount - so.refundedAmount) from SalesOrder so where so.billingAddress.state = (?1) and so.orderDate between ?2 and ?3 and so.orderStatus in (?4) order by so.creationDate DESC")
        public Double getTotalSubTotalByState(PostalState state, LocalDate startDate, LocalDate endDate,
                        List<SalesOrderStatus> status);

        @Query(value = "select so.customer as customer, sum(so.totalAmount- so.refundedAmount) as total from SalesOrder so where so.orderDate between ?1 and ?2 and so.orderStatus in (?3) group by so.customer order by sum(so.totalAmount) desc")
        public List<TopCustomerDataProjection> getTopCustomerIdsByDate(LocalDate startDate, LocalDate endDate,
                        List<SalesOrderStatus> status, Pageable pageable);

}
