package com.xor.holdall.ui.views.reports;

import ar.com.fdvs.dj.domain.AutoText;
import ar.com.fdvs.dj.domain.builders.ColumnBuilder;
import com.vaadin.componentfactory.pdfviewer.PdfViewer;
import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.orderedlayout.FlexLayout.FlexDirection;
import com.vaadin.flow.function.SerializableSupplier;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.StreamResource;
import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.commons.utils.FormattingUtils;
import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.groundwork.domain.model.user.AppUser;
import com.xor.holdall.data.model.user.UserLoginLogoutLogData;
import com.xor.holdall.data.model.user.customer.Customer;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.model.user.warehouse.WarehouseUser;
import com.xor.holdall.data.model.warehouse.Warehouse;
import com.xor.holdall.data.repository.user.UserLoginLogoutLogDataRepository;
import com.xor.holdall.data.repository.warehouse.WarehouseRepository;
import com.xor.holdall.data.repository.warehouse.WarehouseUserRepository;
import com.xor.holdall.data.service.user.customer.CustomerFilters;
import com.xor.holdall.utils.DynamicJasperUtils;
import com.xor.holdall.utils.EComAppUtils;
import com.xor.vaadinstarter.MainLayout;
import com.xor.vaadinstarter.ui.components.FlexBoxLayout;
import com.xor.vaadinstarter.ui.utils.css.layout.size.Bottom;
import com.xor.vaadinstarter.ui.utils.css.layout.size.Left;
import com.xor.vaadinstarter.ui.utils.css.layout.size.Right;
import com.xor.vaadinstarter.ui.utils.css.layout.size.Top;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.vaadin.reports.PrintPreviewReport;

import javax.annotation.security.RolesAllowed;
import java.time.LocalDateTime;
import java.util.*;

@Tag("customer-report-view")
@Route(value = "user-login-logout-report", layout = MainLayout.class)
@PageTitle("User In/Out Report")
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN,
        SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR, SystemUserDefaultRoles.STR_ROLE_EDITOR,
        SystemUserDefaultRoles.STR_ROLE_VIEWER, SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER})
public class UserLoginLogoutReportView extends Div {

    private final UserLoginLogoutLogDataRepository repository;
    private final WarehouseUserRepository warehouseUserRepository;
    private final WarehouseRepository warehouseRepository;

    private final MultiSelectComboBox<AppUser> userFilter = new MultiSelectComboBox<>();
    private final DatePicker startDateField = new DatePicker();
    private final DatePicker endDateField = new DatePicker();

    private Div anchors;
    private PrintPreviewReport<UserLoginLogoutLogData> report;
    private PdfViewer reportPdfViewer;
    private SerializableSupplier<List<? extends UserLoginLogoutLogData>> itemsSupplier;

    @Autowired
    public UserLoginLogoutReportView(UserLoginLogoutLogDataRepository repository,
                                     WarehouseUserRepository warehouseUserRepository,
                                     WarehouseRepository warehouseRepository) {
        this.repository = repository;
        this.warehouseUserRepository = warehouseUserRepository;
        this.warehouseRepository = warehouseRepository;
        setupLayout();
    }

    private void setupLayout() {
        addClassNames("flex", "flex-col", "w-full", "h-full", "p-l", "box-border");

        FlexBoxLayout content = new FlexBoxLayout();
        content.setFlexDirection(FlexDirection.COLUMN);
        content.setHeight("100%");

        FlexBoxLayout topBar = new FlexBoxLayout();
        topBar.setFlexDirection(FlexDirection.ROW);

        userFilter.setItemLabelGenerator(user -> user.getName() + " (" + user.getMobileNo() + ")");
        userFilter.setItems(getCurrentUserUsers());
        userFilter.setClearButtonVisible(true);
        userFilter.addValueChangeListener(event -> search());

        startDateField.addValueChangeListener(event -> search());
        startDateField.setPlaceholder("Start Date");
        startDateField.setClearButtonVisible(true);

        endDateField.addValueChangeListener(event -> search());
        endDateField.setPlaceholder("End Date");
        endDateField.setClearButtonVisible(true);

        anchors = new Div();
        anchors.addClassNames("flex", "gap-m", "pl-m", "pr-m");
        topBar.setSpacing(Right.M);
        topBar.setPadding(Top.M, Left.M, Right.M, Bottom.M);
        topBar.add(userFilter, startDateField, endDateField, anchors);
        topBar.setFlexGrow(1, userFilter, startDateField, endDateField);

        content.add(topBar);

        reportPdfViewer = new PdfViewer();
//        reportPdfViewer.openThumbnailsView();
        content.add(reportPdfViewer);
        add(content);

        rebuildReport();

        EComAppUtils.initJasperExportButtons(anchors, true,
                report, itemsSupplier, "customer-report");
        StreamResource resource = report.getStreamResource("customer-report." +
                PrintPreviewReport.Format.PDF.name().toLowerCase(), itemsSupplier, PrintPreviewReport.Format.PDF);
        reportPdfViewer.setSrc(resource);
        reportPdfViewer.getStyle().set("height", "calc(100vh - calc(var(--app-bar-height) + 110px))");
    }

    private List<AppUser> getCurrentUserUsers() {
        List<Warehouse> currentUserWarehouses = EComAppUtils.getCurrentUserWarehouses(warehouseRepository);
        List<WarehouseUser> allByWarehouseIn = warehouseUserRepository.findAllByWarehouseIn(currentUserWarehouses, ApprovalStatus.getActiveCompatibleStatus());
        return new ArrayList<>(allByWarehouseIn);
    }

    private void rebuildReport() {
        report = new PrintPreviewReport<>();
        var reportBuilder = report.getReportBuilder();
        reportBuilder
                .setMargins(20, 20, 40, 40)
                .setTitle(EComAppUtils.getTranslatedText("loginLogoutReport.title"))
                .addAutoText(FormattingUtils.getFullDate(LocalDateTime.now()), AutoText.POSITION_HEADER, AutoText.ALIGNMENT_RIGHT, 200, DynamicJasperUtils.GLOBAL_HEADER_STYLE_PT_5_PB_10)
                .addAutoText(AutoText.AUTOTEXT_PAGE_X_OF_Y, AutoText.POSITION_HEADER, AutoText.ALIGNMENT_RIGHT, 200, 10, DynamicJasperUtils.GLOBAL_HEADER_STYLE_PT_5_PB_10)
                .setPrintBackgroundOnOddRows(false)
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("user.fullName", String.class)
                        .setStyle(DynamicJasperUtils.COLUMN_STYLE_CENTER_ALIGNED.build())
                        .setHeaderStyle(DynamicJasperUtils.COLUMN_HEADER_STYLE_CENTER_ALIGNED.build())
                        .setTitle(EComAppUtils.getTranslatedText("loginLogoutReport.name"))
                        .build())
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("user.mobileNo", String.class)
                        .setStyle(DynamicJasperUtils.COLUMN_STYLE_CENTER_ALIGNED.build())
                        .setHeaderStyle(DynamicJasperUtils.COLUMN_HEADER_STYLE_CENTER_ALIGNED.build())
                        .setTitle(EComAppUtils.getTranslatedText("loginLogoutReport.mobile"))
                        .setWidth(30)
                        .build())
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("logDate", LocalDateTime.class)
                        .setTextFormatter(FormattingUtils.FULL_DATE_TIME_FORMATTER.toFormat())
                        .setWidth(80)
                        .setTitle(EComAppUtils.getTranslatedText("loginLogoutReport.date"))
                        .setStyle(DynamicJasperUtils.COLUMN_STYLE_LEFT_ALIGNED.build())
                        .setHeaderStyle(DynamicJasperUtils.COLUMN_HEADER_STYLE_LEFT_ALIGNED.build())
                        .build())
                .addColumn(ColumnBuilder.getNew()
                        .setColumnProperty("actionStr", String.class)
                        .setTitle(EComAppUtils.getTranslatedText("loginLogoutReport.action"))
                        .setStyle(DynamicJasperUtils.COLUMN_STYLE_RIGHT_ALIGNED.build())
                        .setHeaderStyle(DynamicJasperUtils.COLUMN_HEADER_STYLE_RIGHT_ALIGNED.build())
                        .build());


        itemsSupplier = () -> {
            LocalDateTime startDate = Objects.isNull(startDateField.getValue()) ? null : startDateField.getValue().atStartOfDay();
            LocalDateTime endDate = Objects.isNull(endDateField.getValue()) ? null : endDateField.getValue().atTime(23, 59, 59);

            if (Objects.isNull(startDate)) {
                startDate = CommonUtils.getStartOfTheDay();
            }
            if (Objects.isNull(endDate)) {
                endDate = CommonUtils.getEndOfTheDay();
            }

            Set<AppUser> selectedUsers = userFilter.getValue();
            if (CollectionUtils.isEmpty(selectedUsers)) {
                selectedUsers = new HashSet<>(getCurrentUserUsers());
            }

            List<UserLoginLogoutLogData> allByUserInAndLogDateBetween = repository.findAllByUserInAndLogDateBetween(selectedUsers, startDate, endDate);

            return allByUserInAndLogDateBetween;
        };

        report.setItems(itemsSupplier.get());
    }

    private void search() {
        rebuildReport();
        StreamResource resource = report.getStreamResource("login-logout-data-report." + PrintPreviewReport.Format.PDF.name().toLowerCase(), itemsSupplier, PrintPreviewReport.Format.PDF);
        reportPdfViewer.setSrc(resource);
        EComAppUtils.initJasperExportButtons(anchors, true, report, itemsSupplier, "customer-report");
    }
}
