package com.xor.holdall.data.service.vendor;

import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.springboot.data.service.AbstractEntityFilterableCrudService;
import com.xor.holdall.data.model.purchase.Vendor;
import com.xor.holdall.data.repository.purchase.VendorRepository;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class VendorService extends AbstractEntityFilterableCrudService<Vendor, VendorFilters> {

    private final VendorRepository _repo;

    protected VendorService(VendorRepository repo) {
        super(repo);
        this._repo = repo;
    }

    @Override
    public List<Vendor> findAnyMatchingByFilter(Optional<VendorFilters> filter) {
        if (filter == null || !filter.isPresent()) {
            return CommonUtils.iterableToList(getRepository().findAll());
        }

        VendorFilters vendorFilters = filter.get();
        if (StringUtils.isBlank(vendorFilters.getFilter()) && Objects.isNull(vendorFilters.getProduct())) {
            return CommonUtils.iterableToList(getRepository().findAll());
        } else if (StringUtils.isNotBlank(vendorFilters.getFilter()) && Objects.isNull(vendorFilters.getProduct())) {
            return _repo.findAllByFilter(vendorFilters.getFilter());
        } else if (StringUtils.isBlank(vendorFilters.getFilter()) && Objects.nonNull(vendorFilters.getProduct())) {
            return _repo.findAllByProduct(vendorFilters.getProduct());
        } else {
            return _repo.findAllByFilterAndProduct(vendorFilters.getFilter(), vendorFilters.getProduct());
        }
    }

    @Override
    public long countAnyMatchingByFilter(Optional<VendorFilters> filter) {
        if (filter == null || !filter.isPresent()) {
            return getRepository().count();
        }

        VendorFilters vendorFilters = filter.get();
        if (StringUtils.isBlank(vendorFilters.getFilter()) && Objects.isNull(vendorFilters.getProduct())) {
            return getRepository().count();
        } else if (StringUtils.isNotBlank(vendorFilters.getFilter()) && Objects.isNull(vendorFilters.getProduct())) {
            return _repo.countAllByFilter(vendorFilters.getFilter());
        } else if (StringUtils.isBlank(vendorFilters.getFilter()) && Objects.nonNull(vendorFilters.getProduct())) {
            return _repo.countAllByProduct(vendorFilters.getProduct());
        } else {
            return _repo.countAllByFilterAndProduct(vendorFilters.getFilter(), vendorFilters.getProduct());
        }
    }
}
