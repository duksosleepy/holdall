package com.xor.holdall.data.repository.homepage;

import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.homepage.HomepageProductsSlider;
import org.springframework.stereotype.Repository;

@Repository
public interface HomepageProductsSliderRepository extends GWPagingSortingAndSearchRepo<HomepageProductsSlider, Long> {

}
