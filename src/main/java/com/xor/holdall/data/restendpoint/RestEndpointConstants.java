package com.xor.holdall.data.restendpoint;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.xor.holdall.data.model.restapiconnection.APITokenResponse;
import com.xor.holdall.data.model.restapiconnection.RestConnection;
import com.xor.holdall.data.model.restapiconnection.TempRestConnectionDetails;
import com.xor.holdall.data.repository.restapiconnection.RestConnectionRepository;
import com.xor.vaadinstarter.utils.StarterConstants;
import org.apache.http.HttpStatus;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.time.LocalDateTime;

public enum RestEndpointConstants {

    ZOHO("ZOHO", "ZohoBooks.fullaccess.all,ZohoInventory.FullAccess.all", "https://accounts.zoho.in/oauth/v2/auth",
            "https://accounts.zoho.in/oauth/v2/token",
            "https://accounts.zoho.in/oauth/v2/token",
            "https://inventory.zoho.in/api/v1/", "https://books.zoho.in/api/v3/",
            "settings/", "items", "taxes",
            "item_id", "tax_id",
            "contacts", "contact_id",
            "contact_person_id", "contacts/",
            "address_id", "salesorders", "salesorder_id",
            "salesorder_number",
            "line_item_id",
            "invoices",
            "invoice_id",
            "invoice_line_item_id",
            "warehouses",
            "warehouse_id",
            "customerpayments",
            "payment_id",
            "payment_refund_id",
            "packages",
            "package_id",
            "shipmentorders",
            "shipment_id",
            "salesreturns", "salesreturn_id", "line_item_id",
            "salesreturnreceives", "receive_id", "receive_line_item_id",
            "creditnotes", "creditnote_id", "creditnote_number", "creditnote_line_item_id");

    public static final String redirectURI = StarterConstants.APP_URL + "secured/new-rest-connection";
    public static final String RAZOR_PAY_CLEARING_ACCOUNT_ID = "748798000004773018";
    public static final String INSTAMOJO_CLEARING_ACCOUNT_ID = "748798000004773018";
    public static final String PAYMENT_DESCRIPTION = "Payment for PICT portal order";
    public static final String PAYMENT_MODE_RZR_PAY = "Razorpay";
    public static final String PAYMENT_MODE_INSTAMOJO = "Instamojo";

    private String clientName;
    private String scope;
    private String authenticationEndpoint;
    private String tokenEndpoint;
    private String refreshTokenEndpoint;
    private String baseUrl;
    private String booksBaseUrl;
    private String settingsBaseUrl;

    private String productsEndpoint;
    private String productIdColumnName;

    private String taxClassEndpoint;
    private String taxIdColName;

    private String customerEndpoint;
    private String customerIdColName;
    private String customerContactIdColName;

    private String addressEndpoint;
    private String addressIdColName;

    private String salesOrderEndpoint;
    private String salesOrderIdColName;
    private String salesOrderNumberColName;
    private String salesOrderItemIdColName;

    private String invoiceEndpoint;
    private String invoiceIdColName;
    private String invoiceLineItemIdColName;

    private String warehouseEndpoint;
    private String warehouseColumnId;

    private String customerPaymentEndpoint;
    private String customerPaymentIdColName;
    private String customerPaymentRefundIdColName;

    private String packageEndpoint;
    private String packageIdColName;

    private String shipmentEndpoint;
    private String shipmentIdColName;

    private String salesReturnEndpoint;
    private String salesReturnIdColName;
    private String salesReturnItemLineItemIdColName;

    private String salesReceiveEndpoint;
    private String salesReceiveIdColName;
    private String salesReceiveItemLineItemIdColName;

    private String creditNoteEndpoint;
    private String creditNoteIdColName;
    private String creditNoteNoColName;
    private String creditNoteItemLineItemIdColName;

    RestEndpointConstants(String name, String scope,
            String authenticationEndpoint,
            String tokenEndpoint,
            String refreshTokenEndpoint,
            String baseUrl, String booksBaseUrl, String settingsBaseUrl, String productsEndpoint,
            String taxClassEndpoint,
            String productIdColumnName,
            String taxIdColName, String customerEndpoint, String customerIdColName, String customerContactIdColName,
            String addressEndpoint,
            String addressIdColName, String salesOrderEndpoint, String salesOrderIdColName,
            String salesOrderNumberColName,
            String salesOrderItemIdColName, String invoiceEndpoint, String invoiceIdColName,
            String invoiceLineItemIdColName, String warehouseEndpoint,
            String warehouseColumnId, String csutomerPaymentEndpoint, String csutomerPaymentIdColName,
            String csutomerPaymentRefundIdColName, String packageEndpont, String packageIdColName,
            String shipmentEndpont, String shipmentIdColName, String salesReturnEndpoint, String salesReturnIdColName,
            String salesReturnItemLineItemIdColName, String salesReceiveEndpoint, String salesReceiveIdColName,
            String salesReceiveItemLineItemIdColName, String creditNoteEndpoint, String creditNoteIdColName,
            String creditNoteNoColName,
            String creditNoteItemLineItemIdColName) {
        this.clientName = name;
        this.scope = scope;
        this.authenticationEndpoint = authenticationEndpoint;
        this.tokenEndpoint = tokenEndpoint;
        this.refreshTokenEndpoint = refreshTokenEndpoint;
        this.baseUrl = baseUrl;
        this.booksBaseUrl = booksBaseUrl;
        this.settingsBaseUrl = baseUrl + settingsBaseUrl;
        this.productsEndpoint = baseUrl + productsEndpoint;
        this.taxClassEndpoint = settingsBaseUrl + taxClassEndpoint;
        this.productIdColumnName = productIdColumnName;
        this.taxIdColName = taxIdColName;
        this.customerEndpoint = booksBaseUrl + customerEndpoint;
        this.customerIdColName = customerIdColName;
        this.customerContactIdColName = customerContactIdColName;
        this.addressEndpoint = booksBaseUrl + addressEndpoint;
        this.addressIdColName = addressIdColName;

        this.salesOrderEndpoint = baseUrl + salesOrderEndpoint;
        this.salesOrderIdColName = salesOrderIdColName;
        this.salesOrderNumberColName = salesOrderNumberColName;
        this.salesOrderItemIdColName = salesOrderItemIdColName;

        this.invoiceEndpoint = booksBaseUrl + invoiceEndpoint;
        this.invoiceIdColName = invoiceIdColName;
        this.invoiceLineItemIdColName = invoiceLineItemIdColName;

        this.warehouseEndpoint = settingsBaseUrl + warehouseEndpoint;
        this.warehouseColumnId = warehouseColumnId;

        this.customerPaymentEndpoint = booksBaseUrl + csutomerPaymentEndpoint;
        this.customerPaymentIdColName = csutomerPaymentIdColName;
        this.customerPaymentRefundIdColName = csutomerPaymentRefundIdColName;

        this.packageEndpoint = baseUrl + packageEndpont;
        this.packageIdColName = packageIdColName;

        this.shipmentEndpoint = baseUrl + shipmentEndpont;
        this.shipmentIdColName = shipmentIdColName;

        this.salesReturnEndpoint = baseUrl + salesReturnEndpoint;
        this.salesReturnIdColName = salesReturnIdColName;
        this.salesReturnItemLineItemIdColName = salesReturnItemLineItemIdColName;

        this.salesReceiveEndpoint = baseUrl + salesReceiveEndpoint;
        this.salesReceiveIdColName = salesReceiveIdColName;
        this.salesReceiveItemLineItemIdColName = salesReceiveItemLineItemIdColName;

        this.creditNoteEndpoint = booksBaseUrl + creditNoteEndpoint;
        this.creditNoteIdColName = creditNoteIdColName;
        this.creditNoteNoColName = creditNoteNoColName;
        this.creditNoteItemLineItemIdColName = creditNoteItemLineItemIdColName;
    }

    public String getClientName() {
        return clientName;
    }

    public String getScope() {
        return this.scope;
    }

    public String getAuthenticationEndpoint() {
        return this.authenticationEndpoint;
    }

    public String getTokenEndpoint() {
        return this.tokenEndpoint;
    }

    public String getRefreshTokenEndpoint() {
        return this.refreshTokenEndpoint;
    }

    public String getBaseUrl() {
        return this.baseUrl;
    }

    public String getBooksBaseUrl() {
        return booksBaseUrl;
    }

    public String getSettingsBaseUrl() {
        return settingsBaseUrl;
    }

    public String getProductsEndpoint() {
        return this.productsEndpoint;
    }

    public String getTaxClassEndpoint() {
        return taxClassEndpoint;
    }

    public String getProductIdColumnName() {
        return productIdColumnName;
    }

    public String getTaxIdColName() {
        return taxIdColName;
    }

    public String getCustomerEndpoint() {
        return customerEndpoint;
    }

    public String getCustomerIdColName() {
        return customerIdColName;
    }

    public String getCustomerContactIdColName() {
        return customerContactIdColName;
    }

    public String getAddressEndpoint() {
        return addressEndpoint;
    }

    public String getAddressIdColName() {
        return addressIdColName;
    }

    public String getSalesOrderEndpoint() {
        return salesOrderEndpoint;
    }

    public String getSalesOrderIdColName() {
        return salesOrderIdColName;
    }

    public String getSalesOrderNumberColName() {
        return salesOrderNumberColName;
    }

    public String getSalesOrderItemIdColName() {
        return salesOrderItemIdColName;
    }

    public String getInvoiceEndpoint() {
        return invoiceEndpoint;
    }

    public String getInvoiceIdColName() {
        return invoiceIdColName;
    }

    public String getInvoiceLineItemIdColName() {
        return invoiceLineItemIdColName;
    }

    public String getWarehouseEndpoint() {
        return warehouseEndpoint;
    }

    public String getWarehouseColumnId() {
        return warehouseColumnId;
    }

    public String getCustomerPaymentEndpoint() {
        return customerPaymentEndpoint;
    }

    public String getCustomerPaymentIdColName() {
        return customerPaymentIdColName;
    }

    public String getCustomerPaymentRefundIdColName() {
        return customerPaymentRefundIdColName;
    }

    public String getPackageEndpoint() {
        return packageEndpoint;
    }

    public String getPackageIdColName() {
        return packageIdColName;
    }

    public String getShipmentEndpoint() {
        return shipmentEndpoint;
    }

    public String getShipmentIdColName() {
        return shipmentIdColName;
    }

    public String getSalesReturnEndpoint() {
        return salesReturnEndpoint;
    }

    public String getSalesReturnIdColName() {
        return salesReturnIdColName;
    }

    public String getSalesReturnItemLineItemIdColName() {
        return salesReturnItemLineItemIdColName;
    }

    public String getSalesReceiveEndpoint() {
        return salesReceiveEndpoint;
    }

    public String getSalesReceiveIdColName() {
        return salesReceiveIdColName;
    }

    public String getSalesReceiveItemLineItemIdColName() {
        return salesReceiveItemLineItemIdColName;
    }

    public String getCreditNoteEndpoint() {
        return creditNoteEndpoint;
    }

    public String getCreditNoteIdColName() {
        return creditNoteIdColName;
    }

    public String getCreditNoteNoColName() {
        return creditNoteNoColName;
    }

    public String getCreditNoteItemLineItemIdColName() {
        return creditNoteItemLineItemIdColName;
    }

    public String buildTokenURL(TempRestConnectionDetails connectionDetails, String code) {
        switch (this) {
            case ZOHO:
                return buildZohoTokenURL(connectionDetails, code);
            default:
                break;
        }

        return "";
    }

    private String buildZohoTokenURL(TempRestConnectionDetails connectionDetails, String code) {
        StringBuilder authenticationURL = new StringBuilder();
        authenticationURL.append(getTokenEndpoint() + "?");
        authenticationURL.append("code=" + code + "&");
        authenticationURL.append("client_id=" + connectionDetails.getClientId() + "&");
        authenticationURL.append("client_secret=" + connectionDetails.getClientSecret() + "&");
        authenticationURL.append("redirect_uri=" + RestEndpointConstants.redirectURI + "&");
        authenticationURL.append("grant_type=authorization_code&");
        authenticationURL.append("scope=" + getScope());

        return authenticationURL.toString();
    }

    public String buildRefreshTokenURL(RestConnection connectionDetails) {
        switch (this) {
            case ZOHO:
                return buildZohoRefreshTokenURL(connectionDetails);
            default:
                break;
        }

        return "";
    }

    private String buildZohoRefreshTokenURL(RestConnection connectionDetails) {
        StringBuilder authenticationURL = new StringBuilder();
        authenticationURL.append(getRefreshTokenEndpoint() + "?");
        authenticationURL.append("refresh_token=" + connectionDetails.getRefreshToken() + "&");
        authenticationURL.append("client_id=" + connectionDetails.getClientId() + "&");
        authenticationURL.append("client_secret=" + connectionDetails.getClientSecret() + "&");
        authenticationURL.append("redirect_uri=" + RestEndpointConstants.redirectURI + "&");
        authenticationURL.append("grant_type=refresh_token");

        return authenticationURL.toString();
    }

    public String buildAuthenticationURL(TempRestConnectionDetails connectionDetails) {
        switch (this) {
            case ZOHO:
                return buildZohoAuthenticationURL(connectionDetails);
            default:
                break;
        }

        return "";
    }

    private String buildZohoAuthenticationURL(TempRestConnectionDetails connectionDetails) {
        StringBuilder authenticationURL = new StringBuilder();
        authenticationURL.append(getAuthenticationEndpoint() + "?");
        authenticationURL.append("scope=" + getScope() + "&");
        authenticationURL.append("client_id=" + connectionDetails.getClientId() + "&");
        authenticationURL.append("state=" + connectionDetails.getId() + "&");
        authenticationURL.append("response_type=code&");
        authenticationURL.append("redirect_uri=" + RestEndpointConstants.redirectURI + "&");
        authenticationURL.append("access_type=offline");

        return authenticationURL.toString();
    }

    public APITokenResponse fetchToken(TempRestConnectionDetails connectionDetails, String code) {
        try {
            URL url = new URL(this.buildTokenURL(connectionDetails, code));
            HttpURLConnection con = (HttpURLConnection) url.openConnection();
            con.setRequestMethod("POST");

            if (con.getResponseCode() == HttpStatus.SC_OK) {
                StringBuilder response = new StringBuilder();
                try (BufferedReader br = new BufferedReader(
                        new InputStreamReader(con.getInputStream(), "utf-8"))) {
                    String responseLine = null;
                    while ((responseLine = br.readLine()) != null) {
                        response.append(responseLine.trim());
                    }
                }

                System.out.println(response);
                ObjectMapper mapper = new ObjectMapper();
                APITokenResponse tokenReponse = mapper.readValue(response.toString(), APITokenResponse.class);
                return tokenReponse;
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }

        return null;
    }

    public String fetchRefreshToken(RestConnection connection, RestConnectionRepository repo) {
        try {
            URL url = new URL(this.buildRefreshTokenURL(connection));
            HttpURLConnection con = (HttpURLConnection) url.openConnection();
            con.setRequestMethod("POST");

            if (con.getResponseCode() == HttpStatus.SC_OK) {
                StringBuilder response = new StringBuilder();
                try (BufferedReader br = new BufferedReader(
                        new InputStreamReader(con.getInputStream(), "utf-8"))) {
                    String responseLine = null;
                    while ((responseLine = br.readLine()) != null) {
                        response.append(responseLine.trim());
                    }
                }

                System.out.println(response);
                ObjectMapper mapper = new ObjectMapper();
                APITokenResponse tokenReponse = mapper.readValue(response.toString(), APITokenResponse.class);

                connection.setAccessToken(tokenReponse.getAccess_token());
                connection.setLastModifiedDate(LocalDateTime.now());
                connection.setTokenUpdateDate(LocalDateTime.now());
                repo.save(connection);
                return tokenReponse.getAccess_token();
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        return null;
    }
}
