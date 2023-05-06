package com.xor.holdall.endpoint;

import com.fasterxml.jackson.annotation.JsonView;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.xor.groundwork.domain.model.entities.AbstractEntity;
import com.xor.groundwork.result.OperationResult;
import com.xor.groundwork.springboot.data.service.FilterableCrudService;
import com.xor.groundwork.springboot.data.service.FilterableCrudServiceFilter;
import com.xor.groundwork.springboot.rest.JsonDataView;
import dev.hilla.EndpointExposed;
import dev.hilla.Nonnull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.vaadin.artur.helpers.GridSorter;
import org.vaadin.artur.helpers.PagingUtil;

import java.util.List;
import java.util.Optional;

@AnonymousAllowed
@EndpointExposed
public abstract class AbstractEntityFilterableCrudEndpoint<T extends AbstractEntity, FILTER> {

    protected abstract FilterableCrudService<T, FILTER> getService();

    @JsonView({JsonDataView.MinimalData.class})
    public @Nonnull List<@Nonnull T> listPageable(@Nonnull FILTER filter, Pageable pageable) {
        if (filter instanceof FilterableCrudServiceFilter) {
            return getService()
                    .findAnyMatching(((FilterableCrudServiceFilter) filter).getFilters(), pageable).getContent();
        }

        return getService().findAnyMatching(Optional.of(filter), pageable).getContent();
    }

    @JsonView({JsonDataView.MinimalData.class})
    public @Nonnull Page<@Nonnull T> getPage(@Nonnull FILTER filter, Pageable pageable) {
        if (filter instanceof FilterableCrudServiceFilter) {
            return getService()
                    .findAnyMatching(((FilterableCrudServiceFilter) filter).getFilters(), pageable);
        }

        return getService().findAnyMatching(Optional.of(filter), pageable);
    }

    public @Nonnull long count(@Nonnull FILTER filter) {
        if (filter instanceof FilterableCrudServiceFilter) {
            return getService()
                    .countAnyMatching(((FilterableCrudServiceFilter) filter).getFilters());
        }

        return getService().countAnyMatching(Optional.of(filter));
    }

    @JsonView({JsonDataView.MinimalData.class})
    public @Nonnull List<@Nonnull T> listPaged(@Nonnull FILTER filter, @Nonnull int offset, @Nonnull int limit,
                                               @Nonnull List<GridSorter> sortOrder) {
        if (filter instanceof FilterableCrudServiceFilter) {
            return getService()
                    .findAnyMatching(((FilterableCrudServiceFilter) filter).getFilters(),
                            PagingUtil.offsetLimitTypeScriptSortOrdersToPageable(offset, limit, sortOrder))
                    .getContent();
        }

        return getService().findAnyMatching(Optional.of(filter),
                PagingUtil.offsetLimitTypeScriptSortOrdersToPageable(offset, limit, sortOrder)).getContent();
    }

    @JsonView({JsonDataView.MinimalData.class})
    public @Nonnull List<@Nonnull T> list(FILTER filter) {
        if ((filter instanceof FilterableCrudServiceFilter)) {
            return getService().findAnyMatching(((FilterableCrudServiceFilter) filter).getFilters());
        }

        return getService().findAnyMatching(Optional.of(filter));
    }

    @JsonView({JsonDataView.CompleteData.class})
    public @Nonnull Optional<@Nonnull T> get(@Nonnull Long id) {
        return getService().findById(id);
    }

    @JsonView({JsonDataView.CompleteData.class})
    public @Nonnull OperationResult<@Nonnull T> update(@Nonnull T entity) {
        try {
            T saved = getService().save(entity);
            if (saved != null && saved.getId() > 0) {
                return OperationResult.ok(saved);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return OperationResult.exception(e, "Operation Failed");
        }

        return OperationResult.error("Operation Failed");
    }

    public void delete(@Nonnull Long id) {
        getService().delete(id);
    }

    public @Nonnull long count(@Nonnull Optional<@Nonnull FILTER> filter) {
        if (filter.isPresent()) {
            if (filter.get() instanceof FilterableCrudServiceFilter) {
                return getService().countAnyMatching(((FilterableCrudServiceFilter) filter.get()).getFilters());
            }
        }

        return getService().countAnyMatching(filter);
    }
}