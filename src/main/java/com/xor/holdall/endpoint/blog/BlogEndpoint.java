package com.xor.holdall.endpoint.blog;

import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.holdall.data.model.blog.BlogData;
import com.xor.holdall.data.model.blog.BlogDataStatus;
import com.xor.holdall.data.repository.blog.BlogDataRepository;
import dev.hilla.Endpoint;
import dev.hilla.Nonnull;

import java.util.List;

@Endpoint
@AnonymousAllowed
public class BlogEndpoint {

    private final BlogDataRepository blogDataRepository;

    public BlogEndpoint(BlogDataRepository blogDataRepository) {
        this.blogDataRepository = blogDataRepository;
    }

    @Nonnull
    public BlogData getById(Long id) {
        return blogDataRepository.findById(id).orElse(null);
    }

    @Nonnull
    public List<@Nonnull BlogData> getAllBlogData() {
        return blogDataRepository.findAllByStatusOrderByCreationDateDesc(BlogDataStatus.PUBLISHED);
    }

    @Nonnull
    public List<@Nonnull BlogData> getAllBlogDataBut(@Nonnull List<@Nonnull Long> ids) {
        return blogDataRepository.findAllByIdNotInOrderByCreationDateDesc(ids);
    }
}
