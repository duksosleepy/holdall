package com.xor.holdall.ui.media;

import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.dependency.JsModule;
import com.vaadin.flow.component.littemplate.LitTemplate;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.utils.AppConstants;
import com.xor.vaadinstarter.MainLayout;

import javax.annotation.security.RolesAllowed;

@Tag("gallery-view")
@Route(value = AppConstants.PAGE_MEDIA_GALLERY, layout = MainLayout.class)
@PageTitle(AppConstants.TITLE_MEDIA_GALLERY)
@RolesAllowed({ SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR })
@JsModule("./views/admin/mediagallery/media-gallery-view.ts")
public class MediaGalleryView extends LitTemplate {

}
