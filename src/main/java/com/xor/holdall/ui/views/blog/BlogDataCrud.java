package com.xor.holdall.ui.views.blog;

import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.SpringComponent;
import com.xor.groundwork.commons.utils.CalendarConverter;
import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.springboot.data.service.FilterableCrudService;
import com.xor.holdall.data.model.blog.BlogData;
import com.xor.holdall.data.model.blog.BlogDataStatus;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.repository.blog.BlogDataRepository;
import com.xor.holdall.data.service.media.AppMediaService;
import com.xor.holdall.ui.views.media.AppMediaSingleSelectorField;
import com.xor.holdall.utils.AppConstants;
import com.xor.vaadinstarter.MainLayout;
import com.xor.vaadinstarter.binder.VSStringToStringListConvertor;
import com.xor.vaadinstarter.ui.crud.view.AbstractEntityCrud;
import com.xor.vaadinstarter.ui.crud.view.editor.BinderCrudEntityEditor;
import com.xor.vaadinstarter.ui.crud.view.editor.CrudEntityEditor;
import com.xor.vaadinstarter.ui.utils.UIUtils;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.vaadin.tinymce.TinyMce;

import javax.annotation.Nonnull;
import javax.annotation.security.RolesAllowed;
import java.util.Objects;

@Tag("blog-data-view")
@SpringComponent
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
@Route(value = AppConstants.PAGE_BLOG_DATA_MASTERS, layout = MainLayout.class)
@PageTitle(AppConstants.TITLE_BLOG_DATA_MASTERS)
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR,
        SystemUserDefaultRoles.STR_ROLE_EDITOR})
public class BlogDataCrud extends AbstractEntityCrud<BlogData> {

    public BlogDataCrud(BlogDataRepository blogDataRepository, AppMediaService appMediaService) {
        super(BlogData.class, new Grid<>(), buildCrudEditor(appMediaService), FilterableCrudService.createService(blogDataRepository));
    }

    public static CrudEntityEditor<BlogData> buildCrudEditor(AppMediaService mediaService) {
        TextField title = new TextField("Title");
        title.setPlaceholder("Enter title");
        title.getElement().setAttribute(AppConstants.COL_SPAN, "2");

        TextField titleVn = new TextField("Title Vn");
        titleVn.setPlaceholder("Enter title in VN");
        titleVn.getElement().setAttribute(AppConstants.COL_SPAN, "2");

        TextField authorName = new TextField("Author name");
        authorName.setPlaceholder("Enter author name");
        authorName.getElement().setAttribute(AppConstants.COL_SPAN, "2");

        TinyMce content = getTinyMce();
        var contentLabel = UIUtils.createH3Label("Content in English");
        contentLabel.addClassNames("mt-m", "mb-m");

        var contentWrapper = new Div(contentLabel, content);
        contentWrapper.getElement().setAttribute(AppConstants.COL_SPAN, "2");

        TinyMce contentVn = getTinyMce();
        var contentVnLabel = UIUtils.createH3Label("Content in VN");
        contentVnLabel.addClassNames("mt-m", "mb-m");

        var contentVnWrapper = new Div(contentVnLabel, contentVn);
        contentVnWrapper.getElement().setAttribute(AppConstants.COL_SPAN, "2");

        TextField videoLink = new TextField("Video Link");
        videoLink.setPlaceholder("Enter video link");
        videoLink.setAllowedCharPattern("https?:\\/\\/(www\\.)?[-a-zA-Z0-9@:%._\\+~#=]{1,256}\\.[a-zA-Z0-9()]{1,6}\\b([-a-zA-Z0-9()@:%_\\+.~#?&//=]*)\n");
        videoLink.getElement().setAttribute(AppConstants.COL_SPAN, "2");

        AppMediaSingleSelectorField featuredImage = new AppMediaSingleSelectorField(mediaService);
        featuredImage.getElement().setAttribute(AppConstants.COL_SPAN, "2");

        ComboBox<BlogDataStatus> status = new ComboBox<>("Status");
        status.setItems(BlogDataStatus.values());
        status.setPlaceholder("Please select status");
        status.getElement().setAttribute(AppConstants.COL_SPAN, "2");

        var categoryImageLabel = UIUtils.createH3Label("Featured Image");
        categoryImageLabel.addClassNames("mt-m", "mb-m");
        categoryImageLabel.getElement().setAttribute(AppConstants.COL_SPAN, "2");

        TextField metaKeywords = new TextField("Meta Keywords");
        metaKeywords.setPlaceholder("e.g. keyword1; keyword2 - Semicolon seperated values");

        TextArea metaDescription = new TextArea("Meta Description");

        FormLayout form = new FormLayout(title, titleVn, authorName, contentWrapper, contentVnWrapper, videoLink,
                new Div(categoryImageLabel, featuredImage), status, metaKeywords, metaDescription);

        BeanValidationBinder<BlogData> binder = new BeanValidationBinder<>(BlogData.class);

        binder.bind(title, "title");
        binder.bind(titleVn, "titleVn");
        binder.bind(authorName, "authorName");
        binder.bind(content, "content");
        binder.bind(contentVn, "contentVn");
        binder.bind(videoLink, "videoLink");
        binder.bind(featuredImage, "featuredImage");
        binder.bind(status, "status");
        binder.forField(metaKeywords).withConverter(new VSStringToStringListConvertor(";")).bind("seoDetails.metaKeywords");
        binder.bind(metaDescription, "seoDetails.metaDescription");

        form.getElement().getStyle().set("padding", "20px");

        return new BinderCrudEntityEditor<BlogData>(binder, form) {
            @Override
            public boolean isValid() {
                return binder.validate().isOk();
            }
        };
    }

    @Nonnull
    private static TinyMce getTinyMce() {
        TinyMce content = new TinyMce();
        content.configure("menubar", "view format");
        content.configure("plugins", "print preview importcss searchreplace autolink autosave save directionality visualblocks visualchars fullscreen image link media template codesample table charmap hr pagebreak nonbreaking anchor insertdatetime advlist lists wordcount textpattern noneditable help charmap quickbars emoticons");
        content.configure("toolbar", "undo redo | bold italic underline strikethrough | fontfamily fontsize blocks | alignleft aligncenter alignright alignjustify | outdent indent |  numlist bullist | forecolor backcolor removeformat | pagebreak | charmap emoticons | fullscreen  preview | quickimage media link table");
        content.setMaxHeight("250px");
        return content;
    }


    @Override
    protected void setupGrid(Grid<BlogData> grid) {
        grid.addColumn(BlogData::getTitle).setHeader("Title").setAutoWidth(true);
        grid.addColumn(BlogData::getAuthorName).setHeader("Author").setAutoWidth(true);
        grid.addColumn(createStatusColumnRenderer()).setHeader("Status");
        grid.addColumn(blogData -> CalendarConverter.localDateInString(blogData.getCreationDate())).setHeader("Creation Date");
    }

    private ComponentRenderer<Span, BlogData> createStatusColumnRenderer() {
        return new ComponentRenderer<>(Span::new, (statusSpan,
                                                   blogData) -> {

            if (Objects.equals(blogData.getStatus(), BlogDataStatus.PUBLISHED)) {
                statusSpan.getElement().getThemeList().add("badge success");
            } else {
                statusSpan.getElement().getThemeList().add("badge error");
            }

            statusSpan.setText(CommonUtils.upperCaseUnderscoreToHumanFriendly(blogData.getStatus().name()));
        });
    }

    @Override
    public boolean haveEditAccess() {
        return true;
    }

    @Override
    public boolean haveDeleteAccess() {
        return true;
    }

    @Override
    public boolean showEditorInDialog() {
        return false;
    }
}
