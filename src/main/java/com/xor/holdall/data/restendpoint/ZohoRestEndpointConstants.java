package com.xor.holdall.data.restendpoint;

public abstract class ZohoRestEndpointConstants {
    public static final String RAZOR_PAY_CLEARING_ACCOUNT_ID = "748798000004773018";
    public static final String INSTAMOJO_CLEARING_ACCOUNT_ID = "748798000004773018";
    public static final String PAYMENT_DESCRIPTION = "Payment for PICT portal order";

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

    private String warehouseEndpoint;
    private String warehouseColumnId;

    private String csutomerPaymentEndpoint;
    private String customerPaymentIdColName;
    private String csutomerPaymentRefundIdColName;

    private String packageEndpont;
    private String packageIdColName;

    private String shipmentEndpont;
    private String shipmentIdColName;
    

}
