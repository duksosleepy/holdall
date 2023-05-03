package com.xor.holdall.ui.views.contact;


import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.xor.groundwork.springboot.data.service.FilterableCrudService;
import com.xor.holdall.data.model.contact.NewsletterSubscriber;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.repository.contact.NewsletterSubscriberRepository;
import com.xor.holdall.utils.AppConstants;
import com.xor.vaadinstarter.MainLayout;
import com.xor.vaadinstarter.ui.crud.view.AbstractEntityCrud;
import com.xor.vaadinstarter.ui.crud.view.editor.BinderCrudEntityEditor;
import com.xor.vaadinstarter.ui.crud.view.editor.CrudEntityEditor;

import javax.annotation.security.RolesAllowed;

@Tag("newsletter-subscriber-view")
@Route(value = AppConstants.PAGE_NEWSLETTER_SUBSCRIBER, layout = MainLayout.class)
@PageTitle(AppConstants.TITLE_NEWSLETTER_SUBSCRIBER)
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
        SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR, SystemUserDefaultRoles.STR_ROLE_VIEWER})
public class NewsletterSubscriberCrud extends AbstractEntityCrud<NewsletterSubscriber> {
    public NewsletterSubscriberCrud(NewsletterSubscriberRepository repository) {
        super(NewsletterSubscriber.class, new Grid<>(), buildCrudEditor(), FilterableCrudService.createService(repository));
    }

    public static CrudEntityEditor<NewsletterSubscriber> buildCrudEditor() {
        FormLayout form = new FormLayout();
        BeanValidationBinder<NewsletterSubscriber> binder = new BeanValidationBinder<>(NewsletterSubscriber.class);
        return new BinderCrudEntityEditor<NewsletterSubscriber>(binder, form) {
            @Override
            public boolean isValid() {
                return binder.validate().isOk();
            }
        };
    }

    @Override
    protected void setupGrid(Grid<NewsletterSubscriber> grid) {
        grid.addColumn(NewsletterSubscriber::getMailId).setHeader("Email Id");
//        grid.addColumn(NewsletterSubscriber::isUnSubscribed).setHeader("Unsubscribed");
    }

    @Override
    public boolean createEditColumn() {
        return false;
    }

    @Override
    public boolean haveEditAccess() {
        return false;
    }

    @Override
    public boolean haveDeleteAccess() {
        return false;
    }
}
