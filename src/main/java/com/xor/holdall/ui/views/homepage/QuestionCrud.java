package com.xor.holdall.ui.views.homepage;

import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.groundwork.springboot.data.service.FilterableCrudService;
import com.xor.holdall.data.model.faq.Question;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.repository.faq.QuestionRepository;
import com.xor.holdall.ui.crud.CrudFormBuilder;
import com.xor.holdall.utils.AppConstants;
import com.xor.vaadinstarter.MainLayout;
import com.xor.vaadinstarter.ui.crud.view.AbstractEntityCrud;
import com.xor.vaadinstarter.utils.SecurityUtils;

import javax.annotation.security.RolesAllowed;

@Tag("question-crud-view")
@Route(value = AppConstants.PAGE_FAQ_CRUD, layout = MainLayout.class)
@PageTitle(AppConstants.TITLE_FAQ_CRUD)
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR})
public class QuestionCrud extends AbstractEntityCrud<Question> {

    public QuestionCrud(QuestionRepository repo) {
        super(Question.class, new Grid<>(), CrudFormBuilder.buildQuestionCrudEditor(),
                FilterableCrudService.createService(repo));
    }

    @Override
    protected String getBasePage() {
        return AppConstants.PAGE_FAQ_CRUD;
    }

    @Override
    protected void setupGrid(Grid<Question> grid) {
        grid.addColumn(Question::getQuestion).setHeader("Question").setFlexGrow(1).setAutoWidth(true);
        grid.addColumn(question -> {
            return (ApprovalStatus.getActiveCompatibleStatus().contains(question.getApprovalStatus())) ? "Active"
                    : "Inactive";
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

    // @Override
    // protected boolean enableDragAndDrop() {
    // return true;
    // }
}
