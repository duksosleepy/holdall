import PostalAddress from 'Frontend/generated/com/xor/holdall/data/model/postal/PostalAddress';
import SalesOrderBackorderStatus
    from 'Frontend/generated/com/xor/holdall/data/model/salesorder/SalesOrderBackorderStatus';
import SalesOrderRefundStatus from 'Frontend/generated/com/xor/holdall/data/model/salesorder/SalesOrderRefundStatus';
import SalesOrderStatus from 'Frontend/generated/com/xor/holdall/data/model/salesorder/SalesOrderStatus';
import CLETransactionType from 'Frontend/generated/com/xor/holdall/data/model/user/customer/ledger/CLETransactionType';
import ApprovalStatus from 'Frontend/generated/com/xor/groundwork/domain/model/entities/ApprovalStatus';
import AppUser from 'Frontend/generated/com/xor/groundwork/domain/model/user/AppUser';
import {html, HTMLTemplateResult, render} from 'lit';
import PostalCountry from "Frontend/generated/com/xor/holdall/data/model/postal/PostalCountry";
import SalesOrderPaymentStatus
    from "Frontend/generated/com/xor/holdall/data/model/salesorder/minimaldata/SalesOrderPaymentStatus";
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
import {ComboBoxRenderer} from "@vaadin/combo-box";
import PostalWard from "Frontend/generated/com/xor/holdall/data/model/postal/PostalWard";
import {languageStore} from "Frontend/stores/language-store";
import Product from "Frontend/generated/com/xor/holdall/data/model/product/Product";
import {isLoggedIn} from "Frontend/login/auth";
import {translate} from "lit-translate";

export class CommonUIUtils {
    public static ON_CLOSE_EVENT = 'on-close';
    public static ON_SAVED_EVENT = 'on-saved';
    public static ON_DELETED_EVENT = 'on-deleted';
    public static ON_RELOADED_EVENT = 'on-reloaded';
    public static ON_CHANGED_EVENT = 'on-changed';

    public static APP_LOCALE = "vi-VN";
    public static APP_CURRENCY = "VND";

    public static WARD_RENDERER: ComboBoxRenderer<PostalWard> = (root, _, {item: ward}) => {
        render(html`
            <div style="display: flex;">
                ${(ward.wardName ? ward.wardName + " - " : '') + (ward.wardCode ? ward.wardCode : '')}
            </div>`, root);
    };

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

    public static formatToCurrencyStandard(value: number, currencyDisplay: 'narrowSymbol' | 'code' = "narrowSymbol"): string {
        return CommonUIUtils.formatToCurrency(value, 2, "standard", currencyDisplay);
    }

    public static formatToCurrency(value: number,
                                   fraction: number = 0,
                                   notation: "standard" | "scientific" | "engineering" | "compact" | undefined = "compact",
                                   currencyDisplay: 'narrowSymbol' | 'code' = "narrowSymbol"): string {
        if (isNaN(value)) {
            value = 0;
        }
        return value.toLocaleString(CommonUIUtils.APP_LOCALE, {
            maximumFractionDigits: fraction,
            style: 'currency',
            currency: CommonUIUtils.APP_CURRENCY,
            currencyDisplay: currencyDisplay,
            notation: notation,
        });
    }

    public static getCurrencySymbol() {
        return (0).toLocaleString(
            CommonUIUtils.APP_LOCALE,
            {
                style: 'currency',
                currency: CommonUIUtils.APP_CURRENCY,
                minimumFractionDigits: 0,
                maximumFractionDigits: 0
            }
        ).replace(/\d/g, '').trim()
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
            address.street;

        result +=
            ', ' +
            address.ward.wardName +
            ' ' +
            address.ward.wardCode +
            ', ' +
            address.ward.district?.name +
            ', ' +
            address.ward.district?.province?.name +
            ', ' +
            CommonUIUtils.upperCaseUnderscoreToHumanFriendly(address.ward.district?.province?.country!);

        return result;
    }

    public static parsePostalAddressInStringHTML(address: PostalAddress): HTMLTemplateResult {
        return html`
            <div class="flex flex-col">
                <span class="text-l"><strong>${address.customerName}</strong></span>
                <span>${address.addressPhoneNo && address.addressPhoneNo.length > 0 ? address.addressPhoneNo : ''}</span>
                <span>${address.street}</span>
                ${address.ward.wardName + '-' + address.ward.wardCode + ', '}</span>
                <span>${address.ward.district?.name + ', ' + address.ward.district?.province?.name}</span>
                <span>${CommonUIUtils.upperCaseUnderscoreToHumanFriendly(address.ward.district?.province?.country!)}</span>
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

    static calculateSalesInvoicePaymentTotalRefundedAmount(salesInvoice: SalesInvoice) {
        let totalRefundAmount = 0;
        salesInvoice.orderPaymentRefunds?.map(refund => {
            totalRefundAmount += refund?.refundAmount ? refund?.refundAmount : 0;
        });

        return totalRefundAmount;
    }

    static calculateSalesInvoiceCreditTotalRefundedAmount(salesInvoice: SalesInvoice) {
        let totalRefundAmount = 0;
        salesInvoice.orderCreditNotesRefunds?.map(refund => {
            totalRefundAmount += refund?.refundAmount ? refund?.refundAmount : 0;
        });

        return totalRefundAmount;
    }

    static calculateSalesInvoiceTotalRefundAmount(order: SalesInvoice) {
        return CommonUIUtils.calculateSalesInvoicePaymentTotalRefundedAmount(order) + CommonUIUtils.calculateSalesInvoiceCreditTotalRefundedAmount(order);
    }

    static calculateSalesInvoicePaymentTotalPaidInCredits(invoice: SalesInvoice) {
        let totalPaidAmountInCredits = 0;
        invoice.items?.forEach(invoiceItem => {
            if (!invoiceItem) {
                return;
            }

            let exchangeDiscount = (invoiceItem.price! * (invoiceItem.discount! / 100)) *
                (invoiceItem.exchangedQuantity);

            let credits = (invoiceItem.price! * invoiceItem.exchangedQuantity) - exchangeDiscount;
            totalPaidAmountInCredits += credits;
        });

        return totalPaidAmountInCredits;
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

    public static getStringSafeNA(original: string | undefined): string {
        return CommonUIUtils.getStringSafe(original, "NA");
    }

    public static getStringSafe(original: string | undefined, alternate: string): string {
        return CommonUIUtils.isBlank(original) ? alternate : original!;
    }

    public static isBlank(original: string | undefined): boolean {
        return original && original != 'null' ? original.length <= 0 : true;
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

    public static addKeywordsToMeta(keyWords: string[]) {
        if (!keyWords || keyWords.length <= 0) {
            return;
        }

        const existingHead = document.querySelector('head');
        if (existingHead) {
            const keywordsTagInfo = {
                tagName: 'meta',
                attributes: {
                    name: 'keywords',
                    content: keyWords.join(",")
                }
            };

            const {tagName, attributes} = keywordsTagInfo;
            const newTag = document.createElement(tagName);

            // Set the attributes for the new tag
            for (const [key, value] of Object.entries(attributes)) {
                newTag.setAttribute(key, value);
            }

            existingHead.appendChild(newTag);
        }
    }

    public static addDescriptionToMeta(description: string) {
        if (!description || description.length <= 0) {
            return;
        }

        const existingHead = document.querySelector('head');
        if (existingHead) {
            const descriptionTagInfo = {
                tagName: 'meta',
                attributes: {
                    name: 'description',
                    content: description
                }
            };

            const {tagName, attributes} = descriptionTagInfo;
            const newTag = document.createElement(tagName);

            // Set the attributes for the new tag
            for (const [key, value] of Object.entries(attributes)) {
                newTag.setAttribute(key, value);
            }

            existingHead.appendChild(newTag);
        }
    }

    public static getTodayInStr() {
        return this.getDateInStr(new Date());
    }

    public static getYesterdayInStr() {
        const today = new Date();
        const yesterday = new Date(today.setDate(today.getDate() - 1));
        return this.getDateInStr(yesterday);
    }

    public static getDateInStr(date: Date) {
        const year = date.getFullYear();
        const month = (date.getMonth() + 1).toString().padStart(2, '0');
        const day = date.getDate().toString().padStart(2, '0');

        return `${year}-${month}-${day}`;
    }

    public static formatNumberToK(number: number): string {
        const numberString = number.toString();

        if (number >= 1000) {
            const firstDigit = numberString.charAt(0);
            const remainingDigits = numberString.slice(1);
            if (/^0*$/.test(remainingDigits)) {
                return firstDigit + 'k';
            } else {
                return firstDigit + '.' + remainingDigits.charAt(0) + 'k';
            }
        } else {
            return numberString;
        }
    }

    public static getStringSafeCurrentLang(engContent: string, vnContent: string | undefined): string {
        if (languageStore.selectedLanguage == "vn") {
            return !CommonUIUtils.isBlank(vnContent) ? vnContent! : engContent;
        }
        return engContent;
    }
}