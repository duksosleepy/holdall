package com.xor.holdall.ui.views.homepage;

import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.data.renderer.LitRenderer;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.xor.groundwork.springboot.data.service.FilterableCrudService;
import com.xor.holdall.data.model.homepage.HomepagePopup;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.repository.homepage.HomepagePopupRepository;
import com.xor.holdall.data.service.media.AppMediaService;
import com.xor.holdall.ui.crud.CrudFormBuilder;
import com.xor.holdall.utils.AppConstants;
import com.xor.vaadinstarter.MainLayout;
import com.xor.vaadinstarter.ui.crud.view.AbstractEntityCrud;
import com.xor.vaadinstarter.utils.SecurityUtils;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.security.RolesAllowed;
import java.io.File;
import java.util.Objects;

@Tag("homepage-popup-crud-view")
@Route(value = AppConstants.PAGE_HOME_PAGE_POP_UP, layout = MainLayout.class)
@PageTitle(AppConstants.TITLE_HOME_PAGE_POP_UP)
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR})
public class HomepagePopupCrud extends AbstractEntityCrud<HomepagePopup> {

    public HomepagePopupCrud(HomepagePopupRepository repo, AppMediaService mediaService) {
        super(HomepagePopup.class, new Grid<>(),
                CrudFormBuilder.buildHomepagePopupCrudEditor(mediaService),
                FilterableCrudService.createService(repo));
    }

    @Override
    protected String getBasePage() {
        return AppConstants.PAGE_HOME_PAGE_POP_UP;
    }

    @Override
    protected void setupGrid(Grid<HomepagePopup> grid) {
        grid.addColumn(
                        LitRenderer.<HomepagePopup>of(
                                        "<vaadin-avatar img='${item.image}' name='${item.itemName}' alt='${item.altText}'></vaadin-avatar>")
                                .withProperty("image", (popUp) -> {

                                    var featuredImage = "/images/no-image.png";
                                    if (Objects.nonNull(popUp.getPopUMedia())
                                            && StringUtils.isNotBlank(popUp.getPopUMedia().getMediaPath())) {
                                        var file = new File(popUp.getPopUMedia().getMediaPath());
                                        featuredImage = "app_uploads/media/" + file.getName();
                                    }
                                    return featuredImage;
                                }).withProperty("itemName", banner -> {
                                    return banner.getPopUMedia().getName();
                                }).withProperty("altText", banner -> banner.getPopUMedia().getAlternateText()))
                .setAutoWidth(true).setHeader("Media").setFlexGrow(0);
        grid.addColumn(HomepagePopup::getPopupName).setHeader("Name").setFlexGrow(1).setAutoWidth(true);
        grid.addColumn(popUp -> {
            return popUp.isActive() ? "Active" : "Inactive";
        }).setHeader("Status").setFlexGrow(1).setAutoWidth(true);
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
