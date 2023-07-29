package com.xor.holdall.endpoint.homepage;

import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.holdall.data.model.homepage.CheckoutPageConditions;
import com.xor.holdall.data.model.homepage.HomepageBannerMedia;
import com.xor.holdall.data.model.homepage.HomepagePopup;
import com.xor.holdall.data.model.homepage.HomepageProductsSlider;
import com.xor.holdall.data.model.testimonial.ClientTestimonial;
import com.xor.holdall.data.repository.homepage.CheckoutPageConditionsRepository;
import com.xor.holdall.data.repository.homepage.HomepageBannerMediaRepository;
import com.xor.holdall.data.repository.homepage.HomepagePopupRepository;
import com.xor.holdall.data.repository.homepage.HomepageProductsSliderRepository;
import com.xor.holdall.data.repository.testimonial.ClientTestimonialRepository;
import dev.hilla.Endpoint;
import dev.hilla.Nonnull;

import java.util.List;

@Endpoint
@AnonymousAllowed
public class HomePageEndpoint {

    private final HomepagePopupRepository popupRepository;

    private final HomepageBannerMediaRepository bannerMediaRepository;

    private final HomepageProductsSliderRepository productsSliderRepository;

    private final CheckoutPageConditionsRepository checkoutPageConditionsRepository;
    private final ClientTestimonialRepository testimonialRepository;

    public HomePageEndpoint(HomepagePopupRepository popupRepository, HomepageBannerMediaRepository bannerMediaRepository,
                            HomepageProductsSliderRepository productsSliderRepository,
                            CheckoutPageConditionsRepository checkoutPageConditionsRepository,
                            ClientTestimonialRepository testimonialRepository) {
        this.popupRepository = popupRepository;
        this.bannerMediaRepository = bannerMediaRepository;
        this.productsSliderRepository = productsSliderRepository;
        this.checkoutPageConditionsRepository = checkoutPageConditionsRepository;
        this.testimonialRepository = testimonialRepository;
    }

    @Nonnull
    public List<@Nonnull HomepageBannerMedia> getHomepageBanners() {
        return CommonUtils.iterableToList(this.bannerMediaRepository.findAll());
    }

    @Nonnull
    public HomepagePopup getActiveHomepagePopup() {
        return popupRepository.findByActive(true);
    }

    @Nonnull
    public List<@Nonnull HomepageProductsSlider> getHomepageSliders() {
        return CommonUtils.iterableToList(this.productsSliderRepository.findAll());
    }

    @Nonnull
    public List<@Nonnull CheckoutPageConditions> getCheckoutPageConditions() {
        return CommonUtils.iterableToList(this.checkoutPageConditionsRepository.findAll());
    }

    @Nonnull
    public List<@Nonnull ClientTestimonial> getTestimonials() {
        return CommonUtils.iterableToList(this.testimonialRepository.findAll());
    }

}
