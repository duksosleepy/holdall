package com.xor.holdall.data.repository.media;

import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.media.AppMedia;
import org.springframework.stereotype.Repository;

@Repository
public interface AppMediaRepository extends GWPagingSortingAndSearchRepo<AppMedia, Long> {
}
