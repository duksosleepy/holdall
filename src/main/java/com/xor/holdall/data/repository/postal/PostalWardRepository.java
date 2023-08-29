package com.xor.holdall.data.repository.postal;

import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.postal.PostalWard;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface PostalWardRepository extends GWPagingSortingAndSearchRepo<PostalWard, Long> {
    public List<PostalWard> findByWardName(String code);

    public PostalWard findByWardCodeAndDistrictId(String code, long districtId);

    public PostalWard findByWardNameAndDistrictId(String name, long districtId);

    public Page<PostalWard> findByDistrictId(Long districtId, Pageable page);

    public List<PostalWard> findByDistrictId(Long districtId);
}
