package com.xor.holdall.data.repository.blog;

import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.blog.BlogData;
import com.xor.holdall.data.model.blog.BlogDataStatus;

import java.util.List;

public interface BlogDataRepository extends GWPagingSortingAndSearchRepo<BlogData, Long> {
    public List<BlogData> findAllByStatusOrderByCreationDateDesc(BlogDataStatus status);

    public List<BlogData> findAllByIdNotInOrderByCreationDateDesc(List<Long> ids);
}
