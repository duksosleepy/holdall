package com.xor.holdall.ui.views.homepage;

import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.data.renderer.LitRenderer;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.xor.groundwork.springboot.data.service.FilterableCrudService;
import com.xor.holdall.data.model.homepage.HomepageBannerMedia;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.repository.homepage.HomepageBannerMediaRepository;
import com.xor.holdall.data.service.media.AppMediaService;
import com.xor.holdall.ui.crud.CrudFormBuilder;
import com.xor.holdall.utils.AppConstants;
import com.xor.vaadinstarter.MainLayout;
import com.xor.vaadinstarter.ui.crud.view.AbstractEntityCrud;
import com.xor.vaadinstarter.utils.SecurityUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.security.RolesAllowed;
import java.io.File;
import java.util.Objects;

@Tag("homepage-banner-crud-view")
@Route(value = AppConstants.PAGE_HOME_PAGE_BANNER, layout = MainLayout.class)
@PageTitle(AppConstants.TITLE_HOME_PAGE_BANNER)
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR})
public class HomepageBannerCrud extends AbstractEntityCrud<HomepageBannerMedia> {

    @Autowired
    public HomepageBannerCrud(HomepageBannerMediaRepository repo, AppMediaService mediaService) {
        super(HomepageBannerMedia.class, new Grid<>(),
                CrudFormBuilder.buildHomepageBannerCrudEditor(mediaService),
                FilterableCrudService.createService(repo));
    }

    @Override
    protected String getBasePage() {
        return AppConstants.PAGE_HOME_PAGE_BANNER;
    }

    @Override
    protected void setupGrid(Grid<HomepageBannerMedia> grid) {
        grid.addColumn(
                        LitRenderer.<HomepageBannerMedia>of(
                                        "<vaadin-avatar img='${item.image}' name='${item.itemName}' alt='${item.altText}'></vaadin-avatar>")
                                .withProperty("image", (banner) -> {

                                    var featuredImage = "/images/no-image.png";
                                    if (Objects.nonNull(banner.getBannerImage())
                                            && StringUtils.isNotBlank(banner.getBannerImage().getMediaPath())) {
                                        var file = new File(banner.getBannerImage().getMediaPath());
                                        featuredImage = "app_uploads/media/" + file.getName();
                                    }
                                    return featuredImage;
                                }).withProperty("itemName", banner -> {
                                    return banner.getBannerImage().getName();
                                }).withProperty("altText", banner -> banner.getAlternateText()))
                .setAutoWidth(true).setFlexGrow(0);

        grid.addColumn(HomepageBannerMedia::getAlternateText).setHeader("Alternate Text").setFlexGrow(1)
                .setAutoWidth(true);
    }

    @Override
    public boolean haveEditAccess() {
        return SecurityUtils.isCurrentUserHasAnyRole(SystemUserDefaultRoles.STR_ROLE_ADMIN,
                SystemUserDefaultRoles.STR_ROLE_EDITOR);
    }

    @Override
    public boolean haveDeleteAccess() {
        return SecurityUtils.isCurrentUserHasAnyRole(SystemUserDefaultRoles.STR_ROLE_ADMIN,
                SystemUserDefaultRoles.STR_ROLE_EDITOR);
    }

}
