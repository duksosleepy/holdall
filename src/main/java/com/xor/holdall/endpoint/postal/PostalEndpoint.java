package com.xor.holdall.endpoint.postal;

import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.springboot.data.repository.UnsupportedFilterTypeException;
import com.xor.holdall.data.model.postal.PostalDistrict;
import com.xor.holdall.data.model.postal.PostalLevel;
import com.xor.holdall.data.model.postal.PostalProvince;
import com.xor.holdall.data.model.postal.PostalWard;
import com.xor.holdall.data.repository.postal.PostalDistrictRepository;
import com.xor.holdall.data.repository.postal.PostalLevelRepository;
import com.xor.holdall.data.repository.postal.PostalProvinceRepository;
import com.xor.holdall.data.repository.postal.PostalWardRepository;
import dev.hilla.Endpoint;
import dev.hilla.Nonnull;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

@Endpoint
public class PostalEndpoint {

    private final PostalWardRepository postalWardRepository;

    private final PostalLevelRepository postalLevelRepository;

    private final PostalDistrictRepository postalDistrictRepository;

    private final PostalProvinceRepository postalProvinceRepository;

    public PostalEndpoint(PostalWardRepository postalWardRepository,
                          PostalLevelRepository postalLevelRepository,
                          PostalDistrictRepository postalDistrictRepository,
                          PostalProvinceRepository postalProvinceRepository) {
        this.postalWardRepository = postalWardRepository;
        this.postalLevelRepository = postalLevelRepository;
        this.postalDistrictRepository = postalDistrictRepository;
        this.postalProvinceRepository = postalProvinceRepository;
    }

    @Nonnull
    @AnonymousAllowed
    public Page<@Nonnull PostalWard> getPostalWards(Pageable page) {
        return postalWardRepository.findAll(page);
    }

    @Nonnull
    @AnonymousAllowed
    public Page<@Nonnull PostalWard> getPostalWardsPaged(@Nonnull String filter, Pageable page) {
        if (StringUtils.isBlank(filter)) {
            return postalWardRepository.findAll(page);
        }

        try {
            return postalWardRepository.gwFindByFilter(Optional.of(filter), page, "wardName", "wardCode");
        } catch (UnsupportedFilterTypeException e) {
            return Page.empty();
        }
    }

    @Nonnull
    @AnonymousAllowed
    public long countPostalWards(@Nonnull String filter) {
        if (StringUtils.isBlank(filter)) {
            return postalWardRepository.count();
        }

        try {
            return postalWardRepository.gwCountByFilter(Optional.of(filter), "wardName", "wardCode");
        } catch (UnsupportedFilterTypeException e) {
            return 0;
        }
    }

    @Nonnull
    @AnonymousAllowed
    public List<@Nonnull PostalProvince> getProvinces() {
        return CommonUtils.iterableToList(postalProvinceRepository.findAll());

    }

    @Nonnull
    @AnonymousAllowed
    public List<@Nonnull PostalDistrict> getDistricts(long provinceId) {
        return postalDistrictRepository.findAllByProvinceId(provinceId);

    }

    @Nonnull
    @AnonymousAllowed
    public List<@Nonnull PostalLevel> getLevels(long districtId) {
        return postalLevelRepository.findAllByDistrictId(districtId);

    }

    @Nonnull
    @AnonymousAllowed
    public List<@Nonnull PostalWard> getWards(long levelId) {
        return postalWardRepository.findByLevelId(levelId);
    }
}
