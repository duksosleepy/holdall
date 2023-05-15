package com.xor.holdall.data.model.salesorder;

import com.xor.groundwork.commons.utils.CommonUtils;

import java.util.Arrays;
import java.util.List;

public enum SalesOrderStatus {
    DRAFT,
    PENDING_PAYMENT,
    PAYMENT_FAILED,
    PAYMENT_SUCCESS,
    PAYMENT_CANCELLED,
    ON_HOLD,
    PROCESSING,
    READY_FOR_DISPATCH,
    PARTIALLY_PACKAGED,
    SHIPPED,
    PARTIALLY_SHIPPED,
    DELIVERED,
    CANCELLED,
    PENDING_FOR_APPROVAL,
    APPROVED,
    REJECTED,
    DELETED,
    REQUEST_FOR_AMENDMENT;

    /**
     * Gets a enum value for which {@link #getDisplayName()} returns the given
     * string. Match is case-insensitive.
     *
     * @return the enum value with a matching display name
     */
    public static SalesOrderStatus forDisplayName(String displayName) {
        for (SalesOrderStatus state : values()) {
            if (displayName.equalsIgnoreCase(state.getDisplayName())) {
                return state;
            }
        }
        return null;
    }

    public static List<SalesOrderStatus> getActiveCompatibleStatus() {
        return Arrays.asList(SalesOrderStatus.DELIVERED, SalesOrderStatus.SHIPPED, SalesOrderStatus.READY_FOR_DISPATCH,
                SalesOrderStatus.PROCESSING);
    }

    public static List<SalesOrderStatus> asList() {
        return Arrays.asList(values());
    }

    /**
     * Gets a version of the enum identifier in a human friendly format.
     *
     * @return a human friendly version of the identifier
     */
    public String getDisplayName() {
        return CommonUtils.upperCaseUnderscoreToHumanFriendly(name());
    }
}