import PostalAddress from 'Frontend/generated/com/xor/holdall/data/model/postal/PostalAddress';
import SalesOrderBackorderStatus
    from 'Frontend/generated/com/xor/holdall/data/model/salesorder/SalesOrderBackorderStatus';
import SalesOrderRefundStatus from 'Frontend/generated/com/xor/holdall/data/model/salesorder/SalesOrderRefundStatus';
import SalesOrderStatus from 'Frontend/generated/com/xor/holdall/data/model/salesorder/SalesOrderStatus';
import CLETransactionType from 'Frontend/generated/com/xor/holdall/data/model/user/customer/ledger/CLETransactionType';
import ApprovalStatus from 'Frontend/generated/com/xor/groundwork/domain/model/entities/ApprovalStatus';
import AppUser from 'Frontend/generated/com/xor/groundwork/domain/model/user/AppUser';
import {html, HTMLTemplateResult} from 'lit';
import PostalCountry from "Frontend/generated/com/xor/holdall/data/model/postal/PostalCountry";
import SalesOrderPaymentStatus
    from "Frontend/generated/com/xor/holdall/data/model/salesorder/minimaldata/SalesOrderPaymentStatus";
import SalesOrder from "Frontend/generated/com/xor/holdall/data/model/salesorder/SalesOrder";
import SalesInvoice from "Frontend/generated/com/xor/holdall/data/model/salesinvoice/SalesInvoice";
import SalesOrderPackagingStatus
    from "Frontend/generated/com/xor/holdall/data/model/salesorder/minimaldata/SalesOrderPackagingStatus";
import SalesOrderShippingStatus
    from "Frontend/generated/com/xor/holdall/data/model/salesorder/minimaldata/SalesOrderShippingStatus";
import SalesOrderPackageStatus
    from "Frontend/generated/com/xor/holdall/data/model/salespackage/SalesOrderPackageStatus";
import InventoryRequestFulfillmentStatus
    from "Frontend/generated/com/xor/holdall/data/model/inventory/inventoryrequest/InventoryRequestFulfillmentStatus";
import {appStore} from "Frontend/stores/app-store";
import InventoryRequestShipment
    from "Frontend/generated/com/xor/holdall/data/model/inventory/inventoryrequestshipment/InventoryRequestShipment";
import AuditableEntity from "Frontend/generated/com/xor/groundwork/domain/model/entities/AuditableEntity";
import InventoryRequest
    from "Frontend/generated/com/xor/holdall/data/model/inventory/inventoryrequest/InventoryRequest";

export class CommonUIUtils {
    public static ON_CLOSE_EVENT = 'on-close';
    public static ON_SAVED_EVENT = 'on-saved';
    public static ON_DELETED_EVENT = 'on-deleted';
    public static ON_RELOADED_EVENT = 'on-reloaded';

    public static PAYMENT_METHOD_INSTAMOJO = 'instamojo';

    public static parseUserRoles(user: AppUser): string {
        var roles: string = '';
        if (user.role != null && user.role.length) {
            user.role.map((role, index) => {
                roles += CommonUIUtils.convertUserRoleToHumanFriendly(role?.role!);

                if (index + 1 < user.role.length) {
                    roles += ', ';
                }
            });
        }
        return roles.length <= 0 ? 'NA' : roles;
    }

    public static convertUserRoleToHumanFriendly(role: string): string {
        switch (role) {
            case 'ROLE_OTHER':
                return 'Other';
            case 'ROLE_ADMIN':
                return 'Admin';
            case 'ROLE_THIRD_PARTY_COMPANY_ADMIN':
                return 'Company Admin';
            case 'ROLE_CONTRIBUTOR':
                return 'Contributor';
            case 'ROLE_VIEWER':
                return 'Viewer';
            case 'ROLE_RM':
                return 'Company User';
            case 'ROLE_DEALER':
                return 'Dealer';
            case 'ROLE_RETAILER':
                return 'Retailer';
            case 'ROLE_EMPLOYEE':
                return 'Employee';
        }

        return 'NA';
    }

    public static roundUpTwoDecimals(value: number): number {
        return Math.round((value + Number.EPSILON) * 100) / 100;
    }

    public static formatToCurrencyStandard(value: number): string {
        return CommonUIUtils.formatToCurrency(value, 2, "standard");
    }

    public static formatToCurrency(value: number, fraction: number = 0, notation: "standard" | "scientific" | "engineering" | "compact" | undefined = "compact"): string {
        if (isNaN(value)) {
            value = 0;
        }
        return value.toLocaleString('vi-VN', {
            maximumFractionDigits: fraction,
            style: 'currency',
            currency: 'VND',
            notation: notation,
        });
    }

    public static getThemeByBackorderStatus(prependTheme: string, status: SalesOrderBackorderStatus): string {
        var result = prependTheme + ' ';
        switch (status) {
            case SalesOrderBackorderStatus.BACK_ORDER:
                result += 'contrast';
                break;
            case SalesOrderBackorderStatus.IN_STOCK_ORDER:
            default:
                break;
        }

        return result;
    }

    public static getThemeByRefundStatus(prependTheme: string, status: SalesOrderRefundStatus): string {
        var result = prependTheme + ' ';
        switch (status) {
            case SalesOrderRefundStatus.COMPLETE_REFUND:
                result += 'error';
                break;
            case SalesOrderRefundStatus.PARTIAL_REFUND:
                result += 'error';
                break;
            case SalesOrderRefundStatus.NO_REFUND:
            default:
                break;
        }

        return result;
    }

    public static getThemeByStatus(prependTheme: string, status: SalesOrderStatus): string {
        var result = prependTheme + ' ';

        switch (status) {
            case SalesOrderStatus.CANCELLED:
            case SalesOrderStatus.DELETED:
            case SalesOrderStatus.PAYMENT_FAILED:
            case SalesOrderStatus.PAYMENT_CANCELLED:
            case SalesOrderStatus.REJECTED:
                result += 'primary error';
                break;
            case SalesOrderStatus.SHIPPED:
                result += 'success';
                break;
            case SalesOrderStatus.DELIVERED:
            case SalesOrderStatus.PAYMENT_SUCCESS:
                result += 'primary success';
                break;

            case SalesOrderStatus.APPROVED:
            case SalesOrderStatus.PROCESSING:
            case SalesOrderStatus.REQUEST_FOR_AMENDMENT:
            case SalesOrderStatus.DRAFT:
                result += '';
                break;
            case SalesOrderStatus.READY_FOR_DISPATCH:
                result += 'primary';
                break;
            case SalesOrderStatus.ON_HOLD:
                result += 'contrast';
                break;
            case SalesOrderStatus.PENDING_PAYMENT:
                result += 'contrast';
                break;
            case SalesOrderStatus.PENDING_FOR_APPROVAL:
                result += 'error';
                break;
            default:
                break;
        }

        return result;
    }

    public static getThemeByPaymentStatus(prependTheme: string, status: SalesOrderPaymentStatus): string {
        let result = prependTheme + ' ';

        switch (status) {
            case SalesOrderPaymentStatus.UNPAID:
                result += 'primary error';
                break;
            case SalesOrderPaymentStatus.PAID:
                result += 'success';
                break;
            case SalesOrderPaymentStatus.PARTIALLY_PAID:
                result += 'contrast';
                break;
            default:
                break;
        }

        return result;
    }

    public static getThemeBySalesOrderPackagingStatus(prependTheme: string, status: SalesOrderPackageStatus): string {
        let result = prependTheme + ' ';

        switch (status) {
            case SalesOrderPackageStatus.PACKAGED:
                result += '';
                break;
            case SalesOrderPackageStatus.SHIPPED:
                result += 'success';
                break;
            case SalesOrderPackageStatus.DELIVERED:
                result += 'primary success';
                break;
            default:
                break;
        }

        return result;
    }

    public static getThemeByPackagingStatus(prependTheme: string, status: SalesOrderPackagingStatus): string {
        let result = prependTheme + ' ';

        switch (status) {
            case SalesOrderPackagingStatus.NOT_PACKAGED:
                result += 'error';
                break;
            case SalesOrderPackagingStatus.PACKAGED:
                result += 'success';
                break;
            case SalesOrderPackagingStatus.PARTIALLY_PACKAGED:
                result += 'contrast';
                break;
            default:
                break;
        }

        return result;
    }

    public static getThemeByShippingStatus(prependTheme: string, status: SalesOrderShippingStatus): string {
        let result = prependTheme + ' ';

        switch (status) {
            case SalesOrderShippingStatus.NOT_SHIPPED:
                result += 'error';
                break;
            case SalesOrderShippingStatus.SHIPPED:
                result += 'success';
                break;
            case SalesOrderShippingStatus.PARTIALLY_SHIPPED:
                result += 'contrast';
                break;
            default:
                break;
        }

        return result;
    }

    public static getThemeByTransactionType(prependTheme: string, transactionType: CLETransactionType): string {
        let result = prependTheme + ' ';

        switch (transactionType) {
            case CLETransactionType.PAYMENT_RECEIVED:
            case CLETransactionType.CREDIT_NOTE:
                result += '';
                break;
            case CLETransactionType.INVOICE:
                result += 'success';
                break;
            case CLETransactionType.CREDIT_NOTE_REFUND:
            case CLETransactionType.PAYMENT_REFUND:
                result += 'error';
                break;
            default:
                break;
        }

        return result;
    }

    public static getTransactionTypeStr(transactionType: CLETransactionType): string {
        let result = '-';

        switch (transactionType) {
            case CLETransactionType.PAYMENT_RECEIVED:
                result = 'Payment Received';
                break;
            case CLETransactionType.CREDIT_NOTE:
                result = 'Credit Note';
                break;
            case CLETransactionType.INVOICE:
                result = 'Invoice';
                break;
            case CLETransactionType.CREDIT_NOTE_REFUND:
                result = 'Credit Note Refund';
                break;
            case CLETransactionType.PAYMENT_REFUND:
                result = 'Refund';
                break;
            default:
                break;
        }

        return result;
    }

    public static getThemeByApprovalStatus(prependTheme: string, status: ApprovalStatus): string {
        let result = prependTheme + ' ';

        switch (status) {
            case ApprovalStatus.REJECTED:
                result += 'primary error';
                break;
            case ApprovalStatus.APPROVED:
            case ApprovalStatus.ACTIVE:
                result += 'success';
                break;
            case ApprovalStatus.PENDING_FOR_APPROVAL:
                result += '';
                break;
            default:
                break;
        }

        return result;
    }

    public static getThemeByInventoryRequestFulfillmentStatus(prependTheme: string, status: InventoryRequestFulfillmentStatus): string {
        let result = prependTheme + ' ';

        switch (status) {
            case InventoryRequestFulfillmentStatus.NOT_BE_FULFILLED:
                result += 'primary error';
                break;
            case InventoryRequestFulfillmentStatus.BE_FULFILLED:
                result += 'success';
                break;
            case InventoryRequestFulfillmentStatus.BE_PARTIALLY_FULFILLED:
                result += '';
                break;
            default:
                break;
        }

        return result;
    }

    public static parsePostalAddressInString(address: PostalAddress) {
        if (!address) {
            return '';
        }

        var result =
            (address.customerName && address.customerName?.length > 0 ? (address.customerName + ' - ') : '') +
            (address.addressPhoneNo && address.addressPhoneNo.length > 0 ? address.addressPhoneNo : '') +
            ', ' +
            address.addressLine1;
        if (address.addressLine2 && address.addressLine2.length > 0) {
            result += ', ' + address.addressLine2;
        }

        if (address.landmark && address.landmark.length > 0) {
            result += ', ' + address.landmark;
        }

        result +=
            ', ' +
            address.ward.wardName +
            ' ' +
            address.ward.wardCode +
            ', ' +
            address.ward.level?.level +
            ', ' +
            address.ward.level?.district?.name +
            ', ' +
            address.ward.level?.district?.province?.name +
            ', ' +
            CommonUIUtils.upperCaseUnderscoreToHumanFriendly(address.ward.level?.district?.province?.country!);

        return result;
    }

    public static parsePostalAddressInStringHTML(address: PostalAddress): HTMLTemplateResult {
        return html`
            <div class="flex flex-col">
                <span><strong>${address.customerName}</strong></span>
                <span>${address.addressPhoneNo && address.addressPhoneNo.length > 0 ? address.addressPhoneNo : ''}</span>
                <span>${address.addressLine1}</span>${address.addressLine2 && address.addressLine2.length > 0
                    ? html`<span>${address.addressLine2}</span>`
                    : html``}
                ${address.landmark && address.landmark.length > 0 ? html`
                    <span>${address.landmark}</span>` : html``}<span
            >${address.ward.wardName + '-' + address.ward.wardCode + ', '}</span
            >
                <span>${address.ward.level?.level + ', ' + address.ward.level?.district?.name + ', ' + address.ward.level?.district?.province?.name}</span>
                <span>${CommonUIUtils.upperCaseUnderscoreToHumanFriendly(address.ward.level?.district?.province?.country!)}</span>
            </div>`;
    }

    public static checkGSTIN(gstNo: string) {
        return /\d{2}[A-Z]{5}\d{4}[A-Z]{1}[A-Z\d]{1}[Z]{1}[A-Z\d]{1}/.test(gstNo);
    }

    public static createTrimmedDisplayAmount(amount: number): string {
        if (amount.toString().indexOf('.') > 0) {
            var endIndex = amount.toString().indexOf('.') + 3;

            return amount.toString().substring(0, amount.toString().length >= endIndex ? endIndex : amount.toString().length);
        }

        return amount.toString();
    }

    public static upperCaseUnderscoreToHumanFriendly(upperCaseUnderscoreString: string): string {
        var parts: string[] = upperCaseUnderscoreString.replace('^_*', '').split('_');
        for (var i: number = 0; i < parts.length; i++) {
            parts[i] = CommonUIUtils.capitalize(parts[i].toLowerCase());
        }
        return parts.join(' ');
    }

    public static countryToShortCode(country: PostalCountry): string {
        var result: string = '';
        switch (country) {
            case PostalCountry.INDIA:
                result = 'IN';
                break;
            case PostalCountry.VIETNAM:
                result = 'VN';
                break;
        }

        return result;
    }

    public static shortCodeToFullCountry(state: string): string {
        var result: string = '';
        switch (state) {
            case 'IN':
                result = CommonUIUtils.upperCaseUnderscoreToHumanFriendly(PostalCountry.INDIA);
                break;
            case 'VN':
                result = CommonUIUtils.upperCaseUnderscoreToHumanFriendly(PostalCountry.VIETNAM);
                break;
        }

        return result;
    }

    public static capitalize(data: string): string {
        if (data == null) {
            return '';
        }

        if (data.length <= 1) {
            return data.toUpperCase();
        }

        return data.substring(0, 1).toUpperCase() + data.substring(1);
    }

    public static validateEmail(mail: string) {
        return /^\w+([\.-]?\w+)*@\w+([\.-]?\w+)*(\.\w{2,3})+$/.test(mail);
    }

    public static generateUniqueID(): string {
        return Date.now().toString(36) + Math.random().toString(36).substring(2);
    }

    static calculateSalesOrderTotalPaidAmount(order: SalesOrder) {
        let totalRefundAmount = 0;
        order.orderPayments?.map(payment => {
            totalRefundAmount += payment?.amountApplied ? payment?.amountApplied : 0;
        });

        return totalRefundAmount;
    }

    static calculateSalesOrderPaymentTotalRefundedAmount(order: SalesOrder) {
        let totalRefundAmount = 0;
        console.warn(order.orderPaymentRefunds);
        order.orderPaymentRefunds?.map(refund => {
            totalRefundAmount += refund?.refundAmount ? refund?.refundAmount : 0;
        });

        return totalRefundAmount;
    }

    static calculateSalesOrderCreditTotalRefundedAmount(order: SalesOrder) {
        let totalRefundAmount = 0;
        order.orderCreditNotesRefunds?.map(refund => {
            totalRefundAmount += refund?.refundAmount ? refund?.refundAmount : 0;
        });

        return totalRefundAmount;
    }

    static calculateTotalRefundAmount(order: SalesOrder) {
        return CommonUIUtils.calculateSalesOrderPaymentTotalRefundedAmount(order) + CommonUIUtils.calculateSalesOrderCreditTotalRefundedAmount(order);
    }

    static calculateSalesInvoicePaymentTotalRefundedAmount(order: SalesInvoice) {
        let totalRefundAmount = 0;
        order.orderPaymentRefunds?.map(refund => {
            totalRefundAmount += refund?.refundAmount ? refund?.refundAmount : 0;
        });

        return totalRefundAmount;
    }

    static calculateSalesInvoiceCreditTotalRefundedAmount(order: SalesInvoice) {
        let totalRefundAmount = 0;
        order.orderCreditNotesRefunds?.map(refund => {
            totalRefundAmount += refund?.refundAmount ? refund?.refundAmount : 0;
        });

        return totalRefundAmount;
    }

    static calculateSalesInvoiceTotalRefundAmount(order: SalesInvoice) {
        return CommonUIUtils.calculateSalesInvoicePaymentTotalRefundedAmount(order) + CommonUIUtils.calculateSalesInvoiceCreditTotalRefundedAmount(order);
    }

    static calculateSalesInvoicePaymentTotalPaidAmount(invoice: SalesInvoice) {
        let totalPaidAmount = 0;
        invoice.orderPayments?.map(refund => {
            totalPaidAmount += refund?.amountApplied ? refund?.amountApplied : 0;
        });

        return totalPaidAmount;
    }

    static isPaidOrPartiallyPaid(invoice: SalesInvoice) {
        return CommonUIUtils.calculateSalesInvoicePaymentTotalPaidAmount(invoice) > 0;
    }

    public static getPackagingStatusFromOrder(order: SalesOrder): SalesOrderPackagingStatus {
        let allItemsPackaged = true;

        if (!order.packages || order.packages.length <= 0 || !order.items) {
            return SalesOrderPackagingStatus.NOT_PACKAGED;
        }

        for (let salesOrderItem of order.items) {
            if (!salesOrderItem) {
                continue;
            }

            let quantityPackaged = 0;
            for (let salesOrderPackage of order.packages) {
                if (!salesOrderPackage) {
                    continue;
                }
                for (let salesOrderPackageItem of salesOrderPackage.items!) {
                    if (!salesOrderPackageItem) {
                        continue;
                    }
                    if (salesOrderPackageItem.soItem.id === salesOrderItem.id) {
                        quantityPackaged += salesOrderPackageItem.quantity;
                    }
                }
            }

            if (quantityPackaged < salesOrderItem.quantity) {
                allItemsPackaged = false;
                break;
            }
        }


        return allItemsPackaged ? SalesOrderPackagingStatus.PACKAGED : SalesOrderPackagingStatus.PARTIALLY_PACKAGED;
    }

    public static getShippingStatusFromOrder(order: SalesOrder): SalesOrderShippingStatus {
        let allPackagesShipped = true;
        let partiallyShipped = false;

        if (!order.packages || order.packages.length <= 0 || !order.items) {
            return SalesOrderShippingStatus.NOT_SHIPPED;
        }

        for (let salesOrderPackage of order.packages) {
            if (!salesOrderPackage) {
                continue;
            }

            if (salesOrderPackage.status === SalesOrderPackageStatus.PACKAGED) {
                allPackagesShipped = false;
            } else {
                partiallyShipped = true;
            }
        }

        return allPackagesShipped ? SalesOrderShippingStatus.SHIPPED : partiallyShipped ? SalesOrderShippingStatus.PARTIALLY_SHIPPED : SalesOrderShippingStatus.NOT_SHIPPED;
    }

    public static getStringSafeNA(original: string | undefined): string {
        return CommonUIUtils.getStringSafe(original, "NA");
    }

    public static getStringSafe(original: string | undefined, alternate: string): string {
        return CommonUIUtils.isBlank(original) ? alternate : original!;
    }

    public static isBlank(original: string | undefined): boolean {
        return original ? original.length <= 0 : true;
    }

    public static isCurrentUserApproves(request: AuditableEntity): boolean {
        if (!request.approvals || request.approvals.length <= 0) {
            return false;
        }

        for (let approval of request.approvals) {
            if (approval) {
                if (approval.approverUserId == appStore.currentUser.id) {
                    return true;
                }
            }
        }

        return false;
    }

    public static isCurrentUserCreator(request: AuditableEntity): boolean {
        if (!request.createdBy || !appStore.currentUser) {
            return false;
        }

        return request.createdBy.id == appStore.currentUser.id;
    }


    public static isRequestFulfilled(request: InventoryRequest): boolean {
        if (!request) {
            return false;
        }

        let allShipped = true;
        for (let requestItem of request.inventoryRequestItems!) {
            if (!requestItem) {
                continue;
            }

            if ((requestItem.quantity - requestItem.quantityShipped) > 0) {
                allShipped = false;
            }
        }


        return allShipped;
    }


    public static isCurrentUserShipmentReceiver(request: InventoryRequestShipment): boolean {
        if (!request.receiver || !appStore.currentUser) {
            return false;
        }

        return request.receiver.id == appStore.currentUser.id;
    }

}