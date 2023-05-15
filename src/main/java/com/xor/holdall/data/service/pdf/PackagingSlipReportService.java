package com.xor.holdall.data.service.pdf;

import com.xor.groundwork.commons.utils.HasLogger;
import com.xor.holdall.data.model.salespackage.SalesOrderPackage;
import com.xor.holdall.data.model.salespackage.SalesOrderPackageItem;
import com.xor.vaadinstarter.utils.StarterConstants;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.design.JasperDesign;
import net.sf.jasperreports.engine.xml.JRXmlLoader;
import org.springframework.stereotype.Service;

import java.io.*;
import java.util.*;

@Service
public class PackagingSlipReportService implements HasLogger {
    private final String packagingslip = "/jasper/p_slip.jrxml";

    public String generatePackagingSlipFor(SalesOrderPackage orderPackage) throws IOException {
        String path = StarterConstants.UPLOAD_FILES_DIRECTORY + "packaging_slips/packaging_slip_"
                + Calendar.getInstance().getTimeInMillis() + ".pdf";

        File pdfFile = new File(path);
        pdfFile.createNewFile();

        try (FileOutputStream pos = new FileOutputStream(pdfFile)) {
            final JasperReport report = loadTemplate();
            final Map<String, Object> parameters = parameters(orderPackage);

            JasperPrint jasperPrint = JasperFillManager.fillReport(report, parameters, new JREmptyDataSource());
            JasperExportManager.exportReportToPdfFile(jasperPrint, path);

            return path;
        } catch (final Exception e) {
            e.printStackTrace();
            logError(String.format("An error occured during PDF creation: %s", e));
        }

        return "";
    }

    private JasperReport loadTemplate() throws JRException, FileNotFoundException {
        logInfo(String.format("Packaging slip template path : %s", packagingslip));
        final InputStream reportInputStream = getClass().getResourceAsStream(packagingslip);
        final JasperDesign jasperDesign = JRXmlLoader.load(reportInputStream);
        return JasperCompileManager.compileReport(jasperDesign);
    }

    private Map<String, Object> parameters(SalesOrderPackage order) throws FileNotFoundException {
        final Map<String, Object> parameters = new HashMap<>();
        String logoPath = StarterConstants.RESOURCES_DIRECTORY + "icons/logo.png";

        parameters.put("logo",
                new FileInputStream(logoPath));

        Set<SalesOrderPackageItem> items = order.getItems();
        Set<SalesOrderPackageItem> finalItems = new HashSet<>();

        for (SalesOrderPackageItem salesOrderItem : items) {
            Double finalQuantity = salesOrderItem.getQuantity();
            if (finalQuantity > 0) {
                salesOrderItem.setQuantity(finalQuantity);
                finalItems.add(salesOrderItem);
            }
        }

        order.setItems(finalItems);
        parameters.put("order", order);

        return parameters;
    }
}