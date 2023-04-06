package com.xor.holdall.data.model.salesorder;

import com.xor.groundwork.commons.utils.CommonUtils;

public enum SalesOrderRefundStatus {
    NO_REFUND, PARTIAL_REFUND, COMPLETE_REFUND;

    public String getDisplayName() {
        return CommonUtils.upperCaseUnderscoreToHumanFriendly(name());
    }

}
