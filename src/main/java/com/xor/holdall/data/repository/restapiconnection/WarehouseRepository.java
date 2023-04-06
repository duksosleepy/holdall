package com.xor.holdall.data.repository.restapiconnection;

import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.restapiconnection.RestConnection;
import com.xor.holdall.data.model.restapiconnection.Warehouse;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WarehouseRepository extends GWPagingSortingAndSearchRepo<Warehouse, Long> {
    public List<Warehouse> findAllByConnection(RestConnection connection);
}
