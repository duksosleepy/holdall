package com.xor.holdall.utils;

import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.utils.GWConstants;
import com.xor.holdall.data.model.salesorder.SalesOrder;
import com.xor.holdall.data.model.salesorder.SalesOrderItem;
import com.xor.holdall.restdataoperations.fundiin.model.FundiinAmount;
import com.xor.holdall.restdataoperations.fundiin.model.FundiinCustomer;
import com.xor.holdall.restdataoperations.fundiin.model.FundiinPaymentRequest;
import com.xor.holdall.restdataoperations.fundiin.model.FundiinPaymentRequestItem;
import com.xor.vaadinstarter.utils.StarterConstants;
import org.apache.commons.lang3.StringUtils;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;
import java.util.*;

public class PaymentGatewayUtils {

    public static String createURLForOrder(SalesOrder order, Double amount, String baseURL,
                                           String tmnCode, String hashSecret, String locale, String ipAddress) throws UnsupportedEncodingException {

        String vnp_Version = "2.1.0";
        String vnp_Command = "pay";
        String vnp_OrderInfo = "Payment against order no " + order.getOrderNo();
        String orderType = "110004";
        String vnp_TxnRef = order.getOrderNo();

        int finalAmount = (int) (CommonUtils.mathRound(amount) * 100);
        Map<String, String> vnp_Params = new HashMap<>();
        vnp_Params.put("vnp_Version", vnp_Version);
        vnp_Params.put("vnp_Command", vnp_Command);
        vnp_Params.put("vnp_TmnCode", tmnCode);
        vnp_Params.put("vnp_Amount", String.valueOf(finalAmount));
        vnp_Params.put("vnp_CurrCode", "VND");
        vnp_Params.put("vnp_TxnRef", vnp_TxnRef);
        vnp_Params.put("vnp_OrderInfo", vnp_OrderInfo);
        vnp_Params.put("vnp_OrderType", orderType);

        if (StringUtils.isNotBlank(locale)) {
            vnp_Params.put("vnp_Locale", locale);
        } else {
            vnp_Params.put("vnp_Locale", "vn");
        }

        String responseUrl = StarterConstants.APP_URL + "vnpay/vnpay_return";
        vnp_Params.put("vnp_ReturnUrl", responseUrl);
        vnp_Params.put("vnp_IpAddr", ipAddress);
        Calendar cld = Calendar.getInstance(TimeZone.getTimeZone("Etc/GMT+7"));
//        Calendar cld = Calendar.getInstance();
        SimpleDateFormat formatter = new SimpleDateFormat("yyyyMMddHHmmss");
        String vnp_CreateDate = formatter.format(cld.getTime());

        vnp_Params.put("vnp_CreateDate", vnp_CreateDate);
        cld.add(Calendar.MINUTE, 140);
        String vnp_ExpireDate = formatter.format(cld.getTime());
        //Add Params of 2.1.0 Version
        vnp_Params.put("vnp_ExpireDate", vnp_ExpireDate);
        //Billing
        vnp_Params.put("vnp_Bill_Mobile", order.getCustomer().getMobileNo());
        vnp_Params.put("vnp_Bill_Email", order.getCustomer().getEmail());
        vnp_Params.put("vnp_Bill_FirstName", order.getCustomer().getFirstName());
        vnp_Params.put("vnp_Bill_LastName", order.getCustomer().getLastName());

        vnp_Params.put("vnp_Bill_Address", order.getCustomer().getBillingAddress().getAddressLinesSafe());
        vnp_Params.put("vnp_Bill_City", order.getCustomer().getBillingAddress().getWard().getDistrict().getProvince().getName());
        vnp_Params.put("vnp_Bill_Country", "VN");
        vnp_Params.put("vnp_Bill_State", order.getCustomer().getBillingAddress().getWard().getDistrict().getName());
        // Invoice
        vnp_Params.put("vnp_Inv_Phone", order.getCustomer().getMobileNo());
        vnp_Params.put("vnp_Inv_Email", order.getCustomer().getEmail());
        vnp_Params.put("vnp_Inv_Customer", order.getCustomer().getName());
        vnp_Params.put("vnp_Inv_Address", order.getCustomer().getBillingAddress().getAddressLinesSafe());
        vnp_Params.put("vnp_Inv_Company", "");
        vnp_Params.put("vnp_Inv_Taxcode", "");
        vnp_Params.put("vnp_Inv_Type", "");
        //Build data to hash and querystring
        List<String> fieldNames = new ArrayList<>(vnp_Params.keySet());
        Collections.sort(fieldNames);
        StringBuilder hashData = new StringBuilder();
        StringBuilder query = new StringBuilder();
        Iterator<String> itr = fieldNames.iterator();
        while (itr.hasNext()) {
            String fieldName = (String) itr.next();
            String fieldValue = (String) vnp_Params.get(fieldName);
            if ((fieldValue != null) && (fieldValue.length() > 0)) {
                //Build hash data
                hashData.append(fieldName);
                hashData.append('=');
                hashData.append(URLEncoder.encode(fieldValue, StandardCharsets.US_ASCII.toString()));
                //Build query
                query.append(URLEncoder.encode(fieldName, StandardCharsets.US_ASCII.toString()));
                query.append('=');
                query.append(URLEncoder.encode(fieldValue, StandardCharsets.US_ASCII.toString()));
                if (itr.hasNext()) {
                    query.append('&');
                    hashData.append('&');
                }
            }
        }
        String queryUrl = query.toString();


        byte[] hmacSha512Bytes = new byte[0];
        try {
            hmacSha512Bytes = generateHmacSha512(hashSecret, hashData.toString());
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new RuntimeException(e);
        }

        String vnp_SecureHash = bytesToHex(hmacSha512Bytes);
        queryUrl += "&vnp_SecureHash=" + vnp_SecureHash;
        String paymentUrl = baseURL + "?" + queryUrl;
        return paymentUrl;
    }

    public static byte[] generateHmacSha512(String key, String data) throws NoSuchAlgorithmException, InvalidKeyException {
        SecretKeySpec secretKeySpec = new SecretKeySpec(key.getBytes(), "HmacSHA512");
        Mac mac = Mac.getInstance("HmacSHA512");
        mac.init(secretKeySpec);
        return mac.doFinal(data.getBytes());
    }

    public static String bytesToHex(byte[] bytes) {
        StringBuilder result = new StringBuilder();
        for (byte b : bytes) {
            result.append(String.format("%02x", b));
        }
        return result.toString();
    }

    public static String generateHmacSHA256Signature(String secretKey, String data) {
        try {
            Mac hmacSHA256 = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKeySpec = new SecretKeySpec(secretKey.getBytes(), "HmacSHA256");
            hmacSHA256.init(secretKeySpec);
            byte[] hash = hmacSHA256.doFinal(data.getBytes());

            StringBuilder result = new StringBuilder();
            for (byte b : hash) {
                result.append(String.format("%02x", b));
            }
            return result.toString();
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static FundiinPaymentRequest createRequestForOrder(SalesOrder order, Double amount, String merchantId) {
        FundiinPaymentRequest paymentRequest = new FundiinPaymentRequest();
        paymentRequest.setMerchantID(merchantId);
        paymentRequest.setRequestType("installment");
        paymentRequest.setTerminalType("DESKTOP_BROWSER");

        String successUrl = StarterConstants.APP_URL + "fundiin/paymentsuccess";
        String failedUrl = StarterConstants.APP_URL + "fundiin/paymentfailed";
        String responseUrl = StarterConstants.APP_URL + "fundiin/webhook";

        paymentRequest.setSuccessRedirectURL(successUrl);
        paymentRequest.setUnSuccessRedirectURL(failedUrl);
        paymentRequest.setIpnURL(responseUrl);
        paymentRequest.setDescription("Payment for order no " + order.getOrderNo());
        paymentRequest.setReferenceID(order.getOrderNo());
        paymentRequest.setExtraData("");

        FundiinAmount fundiinAmount = new FundiinAmount();

        long roundedValue = Math.round(amount);
        fundiinAmount.setValue(roundedValue);
        fundiinAmount.setCurrency("VND");

        paymentRequest.setAmount(fundiinAmount);

        List<FundiinPaymentRequestItem> paymentRequestItems = new ArrayList<>();
        for (SalesOrderItem item : order.getItems()) {
            FundiinPaymentRequestItem paymentRequestItem = new FundiinPaymentRequestItem();
            paymentRequestItem.setID(item.getId().toString());
            paymentRequestItem.setProductID(item.getPurchasedProduct().getId().toString());
            paymentRequestItem.setProductName(item.getPurchasedProduct().getName());
            paymentRequestItem.setQuantity(item.getQuantity().longValue());
            paymentRequestItem.setPrice(item.getPrice().longValue());
            paymentRequestItem.setTotalAmount(item.calculateNetTotal().longValue());
            paymentRequestItem.setPurchaseAmount(item.calculateNetTotal().longValue());
            paymentRequestItem.setCurrency("VND");

            paymentRequestItems.add(paymentRequestItem);
        }

        paymentRequest.setItems(paymentRequestItems);

        FundiinCustomer fundiinCustomer = new FundiinCustomer();
        if (GWConstants.DEV_MODE_ENABLED) {
            fundiinCustomer.setPhoneNumber("0815743401");
        }

        fundiinCustomer.setEmail(order.getCustomer().getEmail());
        fundiinCustomer.setFirstName(order.getCustomer().getFirstName());
        fundiinCustomer.setLastName(order.getCustomer().getLastName());
        paymentRequest.setCustomer(fundiinCustomer);

        return paymentRequest;
    }
}
