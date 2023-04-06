package com.xor.holdall.data.repository.product;

import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.product.Product;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends GWPagingSortingAndSearchRepo<Product, Long> {
    public Product findBySku(String sku);

    @Query("select prod from Product prod where prod.approvalStatus in (?1) order by (prod.soldTill * prod.price.salePrice) DESC")
    public List<Product> findTopSelling(List<ApprovalStatus> status, Pageable page);

    @Query("select prod from Product prod where prod.approvalStatus in (?1) order by prod.lastInventoryUpdate DESC")
    public List<Product> findNewArrivals(List<ApprovalStatus> status, Pageable page);
}
