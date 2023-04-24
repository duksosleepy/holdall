package com.xor.holdall.data.repository.postal;

import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.postal.PostalWard;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface PostalWardRepository extends GWPagingSortingAndSearchRepo<PostalWard, Long> {
    public PostalWard findByWardCodeAndLevelId(String code, long levelId);

    public PostalWard findByWardNameAndLevelId(String name, long levelId);

    public Page<PostalWard> findByLevelId(Long postalLevelId, Pageable page);

    public List<PostalWard> findByLevelId(Long postalLevelId);
}
