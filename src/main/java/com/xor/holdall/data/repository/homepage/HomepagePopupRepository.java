package com.xor.holdall.data.repository.homepage;

import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.homepage.HomepagePopup;
import org.springframework.stereotype.Repository;

@Repository
public interface HomepagePopupRepository extends GWPagingSortingAndSearchRepo<HomepagePopup, Long> {
    public HomepagePopup findByActive(boolean active);
}
