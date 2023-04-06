package com.xor.holdall.data.service.pdf;

import com.xor.groundwork.commons.utils.HasLogger;
import com.xor.holdall.data.model.salesorder.SalesOrder;
import com.xor.holdall.data.model.salesorder.SalesOrderItem;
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

    public String generatePackagingSlipFor(SalesOrder order) throws IOException {
        String path = StarterConstants.UPLOAD_FILES_DIRECTORY + "packaging_slips/packaging_slip_"
                + Calendar.getInstance().getTimeInMillis() + ".pdf";

        File pdfFile = new File(path);
        pdfFile.createNewFile();

        try (FileOutputStream pos = new FileOutputStream(pdfFile)) {
            final JasperReport report = loadTemplate();
            final Map<String, Object> parameters = parameters(order);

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

    private Map<String, Object> parameters(SalesOrder order) throws FileNotFoundException {
        final Map<String, Object> parameters = new HashMap<>();
        String logoPath = StarterConstants.RESOURCES_DIRECTORY + "images/VMLogo_old.png";

        parameters.put("logo",
                new FileInputStream(logoPath));

        Set<SalesOrderItem> items = order.getItems();
        Set<SalesOrderItem> finalItems = new HashSet<>();

        for (SalesOrderItem salesOrderItem : items) {
            Double finalQuantity = salesOrderItem.getQuantity() - salesOrderItem.getRefundedQuantity();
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
