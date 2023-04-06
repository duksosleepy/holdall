package com.xor.holdall.utils;

import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.holdall.data.model.product.ProductGroup;
import com.xor.holdall.data.model.product.ProductVariation;
import com.xor.holdall.data.model.product.minimaldata.ProductGroupMinimalData;
import com.xor.holdall.data.model.salesorder.SalesOrder;
import com.xor.holdall.data.model.salesorder.SalesOrderRefundStatus;
import com.xor.holdall.data.model.salesorder.SalesOrderStatus;
import com.xor.holdall.data.model.salesorder.minimaldata.SalesOrderMinimalData;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class FVAppUtils {
    public static String generateOTP(int len) {
        // Using numeric values
        String numbers = "0123456789";

        // Using random method
        Random rndm_method = new Random();

        char[] otp = new char[len];

        for (int i = 0; i < len; i++) {
            // Use of charAt() method : to get character value
            // Use of nextInt() as it is scanning the value as int
            otp[i] = numbers.charAt(rndm_method.nextInt(numbers.length()));
        }

        System.out.print("You OTP is : " + new String(otp));
        return new String(otp);
    }

    public static String getThemeByStatus(String prependTheme, SalesOrderRefundStatus status) {
        String result = prependTheme + " ";
        switch (status) {
            case COMPLETE_REFUND:
                result += "primary error";
                break;
            case PARTIAL_REFUND:
                result += "error";
                break;
            case NO_REFUND:
            default:
                break;
        }

        return result;
    }

    public static String getThemeByStatus(String prependTheme, SalesOrderStatus status) {
        String result = prependTheme + " ";
        switch (status) {
            case CANCELLED:
            case DELETED:
            case PAYMENT_FAILED:
            case PAYMNET_CANCELLED:
            case REJECTED:
                result += "primary error";
                break;
            case SHIPPED:
                result += "success";
                break;
            case DELIVERED:
            case PAYMENT_SUCCESS:
                result += "primary success";
                break;
            case APPROVED:
            case PROCESSING:
            case REQUEST_FOR_AMENDMENT:
            case DRAFT:
                result += "";
                break;
            case READY_FOR_DISPATCH:
                result += "primary";
                break;
            case ON_HOLD:
                result += "contrast";
                break;
            case PENDING_FOR_APPROVAL:
            case PENDING_PAYMNET:
                result += "contrast";
                break;
            default:
                break;

        }

        return result;
    }

    public static Double createTrimedDisplayAmount(Double amount) {
        if (amount.toString().indexOf('.') > 0) {
            var endIndex = amount.toString().indexOf('.') + 3;

            return Double.parseDouble(amount.toString().substring(0,
                    amount.toString().length() >= endIndex ? endIndex : amount.toString().length()));
        }

        return amount;
    }

    public static String convertUserRoleToHumanFriendly(String role) {
        switch (role) {
            case "ROLE_OTHER":
                return "Other";
            case "ROLE_ADMIN":
                return "Admin";
            case "ROLE_THIRD_PARTY_COMPANY_ADMIN":
                return "Company Admin";
            case "ROLE_CONTRIBUTOR":
                return "Contributor";
            case "ROLE_VIEWER":
                return "Viewer";
            case "ROLE_RM":
                return "Company User";
            case "ROLE_DEALER":
                return "Dealer";
            case "ROLE_RETAILER":
                return "Retailer";
            case "ROLE_EMPLOYEE":
                return "Employee";
        }

        return "NA";
    }

    public static String calculatePriceRange(ProductGroup product) {
        if (CollectionUtils.isEmpty(product.getVariations())) {
            return CommonUtils.formatToINRCurreny(product.getPrice().getPrice());
        }

        var minPrice = 0d;
        var maxPrice = 0d;

        Set<ProductVariation> variations = product.getVariations();
        for (ProductVariation productVariation : variations) {
            if (minPrice == 0 || minPrice > productVariation.getPrice().getPrice()) {
                minPrice = productVariation.getPrice().getPrice();
            }
        }

        for (ProductVariation productVariation : variations) {
            if (maxPrice == 0 || maxPrice < productVariation.getPrice().getPrice()) {
                maxPrice = productVariation.getPrice().getPrice();
            }
        }

        if (minPrice == maxPrice) {
            return CommonUtils.formatToINRCurreny(maxPrice);
        }

        return CommonUtils.formatToINRCurreny(minPrice) + " - " + CommonUtils.formatToINRCurreny(maxPrice);
    }

    public static String calculateSalePriceRange(ProductGroup product) {
        if (CollectionUtils.isEmpty(product.getVariations())) {
            return CommonUtils.formatToINRCurreny(product.getPrice().getSalePrice());
        }

        var minPrice = 0d;
        var maxPrice = 0d;

        Set<ProductVariation> variations = product.getVariations();
        for (ProductVariation productVariation : variations) {
            if (minPrice == 0 || minPrice > productVariation.getPrice().getSalePrice()) {
                minPrice = productVariation.getPrice().getSalePrice();
            }
        }

        for (ProductVariation productVariation : variations) {
            if (maxPrice == 0 || maxPrice < productVariation.getPrice().getSalePrice()) {
                maxPrice = productVariation.getPrice().getSalePrice();
            }
        }

        if (minPrice == maxPrice) {
            return CommonUtils.formatToINRCurreny(maxPrice);
        }

        return CommonUtils.formatToINRCurreny(minPrice) + " - " + CommonUtils.formatToINRCurreny(maxPrice);
    }

    public static LocalDateTime parseDTDCDatetoLocalDateTime(String date, String time) {
        if (StringUtils.isBlank(date)) {
            return null;
        }

        char[] dateArray = date.toCharArray();
        String day = "";
        String month = "";
        String year = "";

        for (int i = 0; i < dateArray.length; i++) {
            if (i < 2) {
                day += dateArray[i];
            } else if (i < 4) {
                month += dateArray[i];
            } else {
                year += dateArray[i];
            }
        }

        String finalDate = "";
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        if (time.contains(":")) {
            finalDate = year + "-" + month + "-" + day + " " + time;
        } else {
            char[] timeArray = time.toCharArray();

            String hh = "";
            String mm = "";

            for (int i = 0; i < timeArray.length; i++) {
                if (i < 2) {
                    hh += timeArray[i];
                } else {
                    mm += timeArray[i];
                }
            }

            finalDate = year + "-" + month + "-" + day + " " + hh + ":" + mm;
            formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        }

        return LocalDateTime.parse(finalDate, formatter);
    }

    public static LocalDate parseDTDCDatetoLocalDate(String date) {
        if (StringUtils.isBlank(date)) {
            return null;
        }

        char[] dateArray = date.toCharArray();
        String day = "";
        String month = "";
        String year = "";

        for (int i = 0; i < dateArray.length; i++) {
            if (i < 2) {
                day += dateArray[i];
            } else if (i < 4) {
                month += dateArray[i];
            } else {
                year += dateArray[i];
            }
        }

        String finalDate = year + "-" + month + "-" + day;
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        return LocalDate.parse(finalDate, formatter);
    }

    public static List<ProductGroupMinimalData> convertGroupToMinData(Collection<ProductGroup> toConvert) {
        List<ProductGroupMinimalData> result = new ArrayList<>();

        toConvert.forEach(pg -> {
            result.add(new ProductGroupMinimalData(pg));
        });

        return result;
    }

    public static List<SalesOrderMinimalData> convertSalesOrderToMinData(Collection<SalesOrder> toConvert) {
        List<SalesOrderMinimalData> result = new ArrayList<>();

        toConvert.forEach(so -> {
            result.add(new SalesOrderMinimalData(so));
        });

        return result;
    }

    public static SalesOrderMinimalData convertSalesOrderToMinData(SalesOrder toConvert) {
        return new SalesOrderMinimalData(toConvert);
    }
}
