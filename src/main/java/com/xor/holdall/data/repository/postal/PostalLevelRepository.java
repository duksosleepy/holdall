package com.xor.holdall.data.repository.postal;

import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.postal.PostalLevel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface PostalLevelRepository extends GWPagingSortingAndSearchRepo<PostalLevel, Long> {
    public PostalLevel findByLevelAndDistrictId(String level, long districtId);

    public Page<PostalLevel> findByDistrictId(Long id, Pageable page);

    public List<PostalLevel> findAllByDistrictId(Long id);
}
