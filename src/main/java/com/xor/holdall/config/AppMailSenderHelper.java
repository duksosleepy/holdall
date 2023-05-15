package com.xor.holdall.config;

import com.vaadin.flow.spring.annotation.SpringComponent;
import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.commons.utils.HasLogger;
import com.xor.groundwork.utils.GWConstants;
import com.xor.holdall.data.model.salesorder.SalesOrder;
import com.xor.holdall.data.model.salespackage.SalesOrderPackage;
import com.xor.holdall.data.model.user.customer.Customer;
import com.xor.holdall.data.repository.salesorder.SalesOrderRepository;
import com.xor.holdall.data.service.product.ProductGroupService;
import com.xor.holdall.restdataoperations.mjml.MjmlOperations;
import com.xor.holdall.restdataoperations.mjml.model.MJMLResponse;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;
import java.io.File;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

@SpringComponent
public class AppMailSenderHelper implements HasLogger {
    private static final long serialVersionUID = 5724024583254608909L;
    private final String mailTemplatesPath = "/email_templates/";
    @Autowired
    SalesOrderRepository soRepo;
    @Autowired
    private transient JavaMailSender mailSender;
    @Autowired
    private ProductGroupService productService;
    @Autowired
    private MjmlOperations mjmlOperations;

    public void sendWelcomEmail(Customer customer) {
        String mjmlContent = "";
        try {
            mjmlContent = IOUtils.toString(getClass().getResourceAsStream(mailTemplatesPath + "welcome.mjml"),
                    StandardCharsets.UTF_8);
            mjmlContent = mjmlContent.replace("{cutomer_name}", customer.getName());
            MJMLResponse response = mjmlOperations.convertToHtml(mjmlContent);
            sendMail("PICT Store | Welcome Mail", response.getHTML(),
                    true,
                    customer.getEmail());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void sendOTPMail(String name, String emailId, String otp) {
        String mjmlContent = "";
        try {
            mjmlContent = IOUtils.toString(getClass().getResourceAsStream(mailTemplatesPath + "OTP.mjml"),
                    StandardCharsets.UTF_8);
            mjmlContent = mjmlContent.replace("{cutomer_name}", name);
            mjmlContent = mjmlContent.replace("{OTP}", otp);

            MJMLResponse response = mjmlOperations.convertToHtml(mjmlContent);
            sendMail("Your OTP for email verification at PICT Store ",
                    response.getHTML(), true,
                    emailId);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void sendPasswordRecoveryMail(String name, String url, String emailId) {
        String mjmlContent = "";
        try {
            mjmlContent = IOUtils.toString(getClass().getResourceAsStream(mailTemplatesPath + "password_recovery.mjml"),
                    StandardCharsets.UTF_8);
            mjmlContent = mjmlContent.replace("{cutomer_name}", name);
            mjmlContent = mjmlContent.replace("{recovery_link}", url);

            MJMLResponse response = mjmlOperations.convertToHtml(mjmlContent);
            sendMail("PICT Store | Password Recovery", response.getHTML(),
                    true,
                    emailId);
        } catch (IOException e) {
            e.printStackTrace();
        }

    }

    public void sendOrderConfirmationEmail(SalesOrder order) {
        Customer customer = order.getCustomer();
        String mjmlContent = "";
        try {
            mjmlContent = IOUtils.toString(
                    getClass().getResourceAsStream(mailTemplatesPath + "order_confirmation.mjml"),
                    StandardCharsets.UTF_8);
            mjmlContent = mjmlContent.replace("{cutomer_name}", customer.getName());
            mjmlContent = mjmlContent.replace("{order_no}", order.getOrderNo());
            mjmlContent = mjmlContent.replace("{subtotal}",
                    CommonUtils.formatToINRCurreny(order.getOrderSubTotal(), true));
            mjmlContent = mjmlContent.replace("{order_total}",
                    CommonUtils.formatToINRCurreny(order.getTotalAmount(), true));

            mjmlContent = mjmlContent.replace("{gst}", CommonUtils.formatToINRCurreny(order.getTotalTax(), true));

            MJMLResponse response = mjmlOperations.convertToHtml(mjmlContent);
            sendMail("PICT Store | Order Confirmation",
                    response.getHTML(),
                    true,
                    customer.getEmail());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void sendShipmentConfirmationEmail(SalesOrderPackage orderPackage) {
        var order = orderPackage.getForOrder();
        Customer customer = order.getCustomer();
        String mjmlContent = "";
        try {
            mjmlContent = IOUtils.toString(
                    getClass().getResourceAsStream(mailTemplatesPath + "shipment_confirmation.mjml"),
                    StandardCharsets.UTF_8);
            mjmlContent = mjmlContent.replace("{cutomer_name}", customer.getName());
            mjmlContent = mjmlContent.replace("{order_no}", order.getOrderNo());
            mjmlContent = mjmlContent.replace("{shipment_carrier}", orderPackage.getShippingDetails().getCarrier().getName());
            mjmlContent = mjmlContent.replace("{tracking_no}", orderPackage.getShippingDetails().getTrackingNo());
            mjmlContent = mjmlContent.replace("{subtotal}",
                    CommonUtils.formatToINRCurreny(order.getOrderSubTotal(), true));
            mjmlContent = mjmlContent.replace("{order_total}",
                    CommonUtils.formatToINRCurreny(order.getTotalAmount(), true));

            mjmlContent = mjmlContent.replace("{gst}", CommonUtils.formatToINRCurreny(order.getTotalTax(), true));

            MJMLResponse response = mjmlOperations.convertToHtml(mjmlContent);
            sendMailWithAttachment("PICT Store | Shipment Confirmation", response.getHTML(), true,
                    order.getInvoicePath(), order.getCustomer().getEmail());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void sendInvoiceEmail(SalesOrder order) {
        Customer customer = order.getCustomer();
        String mjmlContent = "";
        try {
            mjmlContent = IOUtils.toString(
                    getClass().getResourceAsStream(mailTemplatesPath + "invoice_template.mjml"),
                    StandardCharsets.UTF_8);
            mjmlContent = mjmlContent.replace("{cutomer_name}", customer.getName());
            mjmlContent = mjmlContent.replace("{order_no}", order.getOrderNo());
            mjmlContent = mjmlContent.replace("{subtotal}",
                    CommonUtils.formatToINRCurreny(order.getOrderSubTotal(), true));
            mjmlContent = mjmlContent.replace("{order_total}",
                    CommonUtils.formatToINRCurreny(order.getTotalAmount(), true));

            mjmlContent = mjmlContent.replace("{gst}", CommonUtils.formatToINRCurreny(order.getTotalTax(), true));

            MJMLResponse response = mjmlOperations.convertToHtml(mjmlContent);
            sendMailWithAttachment("PICT Store | Invoice",
                    response.getHTML(), true,
                    order.getInvoicePath(), customer.getEmail());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void sendMail(String subject, String content, boolean contentAsHtml,
                         String... emailIds) {

        if (GWConstants.DEV_MODE_ENABLED) {
            return;
        }

        if (Objects.isNull(emailIds) || emailIds.length <= 0) {
            return;
        }

        for (String emailId : emailIds) {
            if (StringUtils.contains(emailId, "@example.com")) {
                getLogger().error("Rejecting mail Ids  " + String.join(",", emailIds));
                getLogger().error("One of the IDs contain invalid domain  " + String.join(",", emailIds));
                return;
            }
        }

        final String fromEmail = "donotreply@holdall.com";
        MimeMessage mimeMessage = mailSender.createMimeMessage();
        try {
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true);
            helper.setFrom(fromEmail, "Holdall");
            helper.setBcc("holdall@gmail.com");
            helper.setTo(emailIds);
            helper.setSubject(subject);
            helper.setText(content, contentAsHtml);
            getLogger().info("Sending Mail to " + String.join(",", emailIds));
            mailSender.send(mimeMessage);
            getLogger().info("Done Sending Mail");
        } catch (MessagingException mse) {
            mse.printStackTrace();
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
    }

    public void sendMailWithAttachment(String subject, String content, boolean contentAsHtml,
                                       String fileToAttach,
                                       String... emailIds) {

        if (GWConstants.DEV_MODE_ENABLED) {
            return;
        }

        if (Objects.isNull(emailIds) || emailIds.length <= 0) {
            return;
        }

        for (String emailId : emailIds) {
            if (StringUtils.contains(emailId, "@example.com")) {
                getLogger().error("Rejecting mail Ids  " + String.join(",", emailIds));
                getLogger().error("One of the IDs contain invalid domain  " + String.join(",", emailIds));
                return;
            }
        }

        final String fromEmail = "donotreply@holdall.com";

        MimeMessage mimeMessage = mailSender.createMimeMessage();
        try {
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true);
            helper.setFrom(fromEmail, "Holdall");
            helper.setTo(emailIds);
            helper.setBcc("holdall@gmail.com");
            helper.setSubject(subject);
            helper.setText(content, contentAsHtml);

            FileSystemResource file = new FileSystemResource(new File(fileToAttach));
            helper.addAttachment("invoice.pdf", file);

            getLogger().info("Sending Mail " + String.join(",", emailIds));
            mailSender.send(mimeMessage);
            getLogger().info("Done Sending Mail");
        } catch (MessagingException ex) {
            logError(ex.getMessage());
            System.err.println(ex.getMessage());
        } catch (UnsupportedEncodingException e) {
            logError(e.getMessage());
        }
    }
}