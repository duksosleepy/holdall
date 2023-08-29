package com.xor.holdall.data.repository.postal;

import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.postal.PostalDistrict;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface PostalDistrictRepository extends GWPagingSortingAndSearchRepo<PostalDistrict, Long> {
    public PostalDistrict findByName(String name);

    public PostalDistrict findByNameAndProvinceId(String name, long provinceId);

    public PostalDistrict findByCode(String code);

    public Page<PostalDistrict> findAllByProvinceId(Long id, Pageable pageable);

    public List<PostalDistrict> findAllByProvinceId(Long id);

}
