package com.xor.holdall.data.service.inventory;

import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.groundwork.springboot.data.service.AbstractEntityFilterableCrudService;
import com.xor.holdall.data.model.inventory.inventoryrequest.InventoryRequest;
import com.xor.holdall.data.model.salespackage.SalesOrderPackage;
import com.xor.holdall.data.repository.inventory.InventoryRequestRepository;
import org.springframework.stereotype.Service;

@Service
public class InventoryRequestService extends AbstractEntityFilterableCrudService<InventoryRequest, String> {
    protected InventoryRequestService(InventoryRequestRepository repo) {
        super(repo);
    }

}
