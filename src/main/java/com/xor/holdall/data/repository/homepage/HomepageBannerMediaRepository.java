package com.xor.holdall.data.repository.homepage;

import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.homepage.HomepageBannerMedia;
import org.springframework.stereotype.Repository;

@Repository
public interface HomepageBannerMediaRepository extends GWPagingSortingAndSearchRepo<HomepageBannerMedia, Long> {
}
