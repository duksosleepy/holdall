package com.xor.holdall.data.repository.postal;

import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.postal.PostalProvince;

public interface PostalProvinceRepository extends GWPagingSortingAndSearchRepo<PostalProvince, Long> {

    public PostalProvince findByName(String name);

    public PostalProvince findByCode(String code);

}
