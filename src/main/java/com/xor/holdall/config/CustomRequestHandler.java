package com.xor.holdall.config;

import com.ibm.icu.util.Calendar;
import com.vaadin.flow.server.*;
import com.vaadin.flow.spring.annotation.SpringComponent;
import com.xor.groundwork.commons.utils.FileUtils;
import com.xor.groundwork.commons.utils.HasLogger;
import com.xor.holdall.data.model.media.AppMedia;
import com.xor.holdall.data.model.salesorder.SalesOrder;
import com.xor.holdall.data.model.salesorder.SalesOrderStatus;
import com.xor.holdall.data.repository.media.AppMediaRepository;
import com.xor.holdall.data.service.salesorder.SalesOrderOperations;
import com.xor.holdall.data.service.salesorder.SalesOrderService;
import com.xor.vaadinstarter.utils.StarterConstants;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;

import javax.servlet.ServletException;
import javax.servlet.http.Part;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Collection;
import java.util.Map;
import java.util.Objects;

@SpringComponent
public class CustomRequestHandler implements RequestHandler, HasLogger {

    private static long maxFileSizeInBytes = 2 * 1024 * 1024;

    @Autowired
    private SalesOrderService soService;

    @Autowired
    private SalesOrderOperations soOperations;

    @Autowired
    private AppMediaRepository mediaRepo;

    @Override
    public boolean handleRequest(VaadinSession session, VaadinRequest request, VaadinResponse response)
            throws IOException {

        Map<String, String[]> params = request.getParameterMap();
        if ("/media/product-request".equals(request.getPathInfo())
                && request.getMethod().equals(HttpMethod.POST.name())) {
            try {
                Collection<Part> parts = ((VaadinServletRequest) request).getHttpServletRequest().getParts();
                for (Part part : parts) {
                    long size = part.getSize();
                    if (CustomRequestHandler.maxFileSizeInBytes < size) {
                        return false;
                    }
                    String fileName = part.getSubmittedFileName();
                    File newFile = new File(StarterConstants.RESOURCES_DIRECTORY + "app_uploads/product-request/"
                            + Calendar.getInstance().getTimeInMillis() + "." + FileUtils.getFileExtension(fileName));
                    newFile.createNewFile();
                    long bytesWritten = Files.copy(part.getInputStream(), newFile.toPath(),
                            StandardCopyOption.REPLACE_EXISTING);

                    response.setStatus(HttpStatus.OK.value());
                    JSONObject resJson = new JSONObject();
                    resJson.put("newFileName", newFile.getName());
                    response.getWriter().write(resJson.toString());

                    return bytesWritten > 0;
                }
            } catch (ServletException | JSONException e) {
                e.printStackTrace();
            }

            return false;
        }
        if ("/media/upload".equals(request.getPathInfo()) && request.getMethod().equals(HttpMethod.POST.name())) {
            try {
                Collection<Part> parts = ((VaadinServletRequest) request).getHttpServletRequest().getParts();
                for (Part part : parts) {
                    long size = part.getSize();
                    if (CustomRequestHandler.maxFileSizeInBytes < size) {
                        return false;
                    }
                    String fileName = part.getSubmittedFileName();
                    File newFile = new File(StarterConstants.RESOURCES_DIRECTORY + "app_uploads/media/"
                            + Calendar.getInstance().getTimeInMillis() + "." + FileUtils.getFileExtension(fileName));
                    newFile.createNewFile();
                    long bytesWritten = Files.copy(part.getInputStream(), newFile.toPath(),
                            StandardCopyOption.REPLACE_EXISTING);
                    if (bytesWritten > 0) {
                        AppMedia media = new AppMedia();
                        media.setAlternateText(fileName);
                        media.setName(fileName);
                        media.setMediaPath(newFile.getAbsolutePath());
                        AppMedia saved = mediaRepo.save(media);
                        return saved != null;
                    }

                }
            } catch (ServletException e) {
                e.printStackTrace();
            }

            return false;
        }

        if ("/instamojo/webhook".equals(request.getPathInfo())
                && request.getMethod().equals(HttpMethod.POST.name())) {

            params.entrySet().forEach(entry -> {
                System.out.println(entry.getKey() + ": " + entry.getValue()[0]);
            });

            response.setStatus(HttpStatus.OK.value());

            String paymentRequestId = params.get("payment_request_id")[0];
            String status = params.get("status")[0];
            // String amount = params.get("amount")[0];
            String paymentId = params.get("payment_id")[0];

            logInfo("Received Payment >> " + status);
            SalesOrder order = soService.findByPaymentOrderId(paymentRequestId);
            if (order == null) {
                return true;
            }

            soOperations.processPayment(order, paymentId, false);
            return true;
        }

        if ("/fundiin/webhook".equals(request.getPathInfo())
                && request.getMethod().equals(HttpMethod.POST.name())) {

            params.entrySet().forEach(entry -> {
                System.out.println(entry.getKey() + ": " + entry.getValue()[0]);
            });

            response.setStatus(HttpStatus.OK.value());

            String paymentRequestId = params.get("payment_request_id")[0];
            String status = params.get("status")[0];
            // String amount = params.get("amount")[0];
            String paymentId = params.get("payment_id")[0];

            logInfo("Received Payment >> " + status);
            SalesOrder order = soService.findByPaymentOrderId(paymentRequestId);
            if (order == null) {
                return true;
            }

            soOperations.processPayment(order, paymentId, false);
            return true;
        }

        if ("/canceled-payment".equals(request.getPathInfo())) {
            try {
                SalesOrder foundOrder = soService.findById(Long.parseLong(params.get("order_id")[0])).orElse(null);
                if (Objects.nonNull(foundOrder)) {
                    soService.performHardDelete(foundOrder);
                }

                session.access(() -> {
                    response.setStatus(HttpStatus.PERMANENT_REDIRECT.value());
                    response.setHeader("Location", "/checkout/canceled");
                });
            } catch (NumberFormatException ex) {
            }
        }
        return false;
    }
}
