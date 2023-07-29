package com.xor.holdall.data.repository.purchase;

import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.product.Product;
import com.xor.holdall.data.model.purchase.Vendor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface VendorRepository extends GWPagingSortingAndSearchRepo<Vendor, Long> {

    @Query("select vendor from Vendor vendor where (vendor.contactPersonName like '%filter%' or vendor.companyName like '%filter%')")
    public List<Vendor> findAllByFilter(String filter);

    @Query("select vendor from Vendor vendor where vendor.id in (select inward.vendor.id from InventoryInward inward where inward.id in (select inwardItem.order.id from InventoryInwardItem inwardItem where inwardItem.product = ?1))")
    public List<Vendor> findAllByProduct(Product product);

    @Query("select vendor from Vendor vendor where (vendor.contactPersonName like '%filter%' or vendor.companyName like '%filter%') and  vendor.id in (select inward.vendor.id from InventoryInward inward where inward.id in (select inwardItem.order.id from InventoryInwardItem inwardItem where inwardItem.product = ?2))")
    public List<Vendor> findAllByFilterAndProduct(String filter, Product product);

    @Query("select count(vendor) from Vendor vendor where (vendor.contactPersonName like '%filter%' or vendor.companyName like '%filter%')")
    public int countAllByFilter(String filter);

    @Query("select count(vendor) from Vendor vendor where vendor.id in (select inward.vendor.id from InventoryInward inward where inward.id in (select inwardItem.order.id from InventoryInwardItem inwardItem where inwardItem.product = ?1))")
    public int countAllByProduct(Product product);

    @Query("select count(vendor) from Vendor vendor where (vendor.contactPersonName like '%filter%' or vendor.companyName like '%filter%') and  vendor.id in (select inward.vendor.id from InventoryInward inward where inward.id in (select inwardItem.order.id from InventoryInwardItem inwardItem where inwardItem.product = ?2))")
    public int countAllByFilterAndProduct(String filter, Product product);
}