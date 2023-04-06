import PostalAddress from 'Frontend/generated/com/xor/holdall/data/model/postal/PostalAddress';
import PostalState from 'Frontend/generated/com/xor/holdall/data/model/postal/PostalState';
import SalesOrderBackorderStatus from 'Frontend/generated/com/xor/holdall/data/model/salesorder/SalesOrderBackorderStatus';
import SalesOrderRefundStatus from 'Frontend/generated/com/xor/holdall/data/model/salesorder/SalesOrderRefundStatus';
import SalesOrderStatus from 'Frontend/generated/com/xor/holdall/data/model/salesorder/SalesOrderStatus';
import Customer from 'Frontend/generated/com/xor/holdall/data/model/user/customer/Customer';
import CustomerShippingAddress from 'Frontend/generated/com/xor/holdall/data/model/user/customer/CustomerShippingAddress';
import CLETransactionType from 'Frontend/generated/com/xor/holdall/data/model/user/customer/ledger/CLETransactionType';
import ApprovalStatus from 'Frontend/generated/com/xor/groundwork/domain/model/entities/ApprovalStatus';
import AppUser from 'Frontend/generated/com/xor/groundwork/domain/model/user/AppUser';
import {html, HTMLTemplateResult} from 'lit';

export class CommonUIUtils {
  public static PAYMENT_METHOD_INSTAMOJO = 'instamojo';

  public static parseRole(customer: Customer): string {
    var roles: string = '';
    if (customer.role != null && customer.role.length) {
      customer.role.map((role, index) => {
        roles += CommonUIUtils.convertUserRoleToHumanFriendly(role?.role!);

        if (index + 1 < customer.role.length) {
          roles += ', ';
        }
      });
    }
    return roles.length <= 0 ? 'NA' : roles;
  }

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

  public static formatToCurrency(value: number, fraction: number = 0): string {
    if (isNaN(value)) {
      value = 0;
    }
    return value.toLocaleString('en-IN', {
      maximumFractionDigits: fraction,
      style: 'currency',
      currency: 'INR',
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
      case SalesOrderStatus.PAYMNET_CANCELLED:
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
      case SalesOrderStatus.PENDING_PAYMNET:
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

  public static getThemeByTransactionType(prependTheme: string, transactionType: CLETransactionType): string {
    var result = prependTheme + ' ';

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
    var result = '-';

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
    var result = prependTheme + ' ';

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

  public static parsePostalAddressInString(address: PostalAddress) {
    if (!address) {
      return '';
    }

    var result =
      address.addressAttention +
      (address.addressPhoneNo && address.addressPhoneNo.length > 0 ? '-' + address.addressPhoneNo : '') +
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
      address.city +
      ' ' +
      address.pin +
      ', ' +
      CommonUIUtils.upperCaseUnderscoreToHumanFriendly(address.state) +
      ', India';

    return result;
  }

  public static parseAddressInString(postalAddress: CustomerShippingAddress) {
    var address = postalAddress.address;
    return CommonUIUtils.parsePostalAddressInString(address);
  }

  public static parsePostalAddressInStringHTML(address: PostalAddress): HTMLTemplateResult {
    return html`<div class="flex flex-col">
      <span><strong>${address.addressAttention}</strong></span>
      <span>${address.addressPhoneNo && address.addressPhoneNo.length > 0 ? address.addressPhoneNo : ''}</span>
      <span>${address.addressLine1}</span>${address.addressLine2 && address.addressLine2.length > 0
        ? html`<span>${address.addressLine2}</span>`
        : html``}
      ${address.landmark && address.landmark.length > 0 ? html`<span>${address.landmark}</span>` : html``}<span
        >${address.city + '-' + address.pin + ', '}</span
      >
      <span>${CommonUIUtils.upperCaseUnderscoreToHumanFriendly(address.state)}</span>
      <span>India</span>
    </div>`;
  }

  public static parsePostalAddressWithGSTInStringHTML(address: PostalAddress, gst: string): HTMLTemplateResult {
    return html`<div class="flex flex-col">
      <span><strong>${address.addressAttention}</strong></span>
      <span><strong>${gst}</strong></span>
      <span>${address.addressPhoneNo && address.addressPhoneNo.length > 0 ? address.addressPhoneNo : ''}</span>
      <span>${address.addressLine1}</span>${address.addressLine2 && address.addressLine2.length > 0
        ? html`<span>${address.addressLine2}</span>`
        : html``}
      ${address.landmark && address.landmark.length > 0 ? html`<span>${address.landmark}</span>` : html``}<span
        >${address.city + '-' + address.pin + ', '}</span
      >
      <span>${CommonUIUtils.upperCaseUnderscoreToHumanFriendly(address.state)}</span>
      <span>India</span>
    </div>`;
  }

  public static parseAddressInStringHTML(postalAddress: CustomerShippingAddress): HTMLTemplateResult {
    var address = postalAddress.address;
    return CommonUIUtils.parsePostalAddressInStringHTML(address);
  }

  public static checkGSTIN(gstNo: string) {
    return /\d{2}[A-Z]{5}\d{4}[A-Z]{1}[A-Z\d]{1}[Z]{1}[A-Z\d]{1}/.test(gstNo);
  }

  public static createTrimedDisplayAmount(amount: number): string {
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

  public static stateToShortCode(state: PostalState): string {
    var result: string = '';
    switch (state) {
      case PostalState.JAMMU_AND_KASHMIR:
        result = 'JK';
        break;
      case PostalState.HIMACHAL_PRADESH:
        result = 'HP';
        break;
      case PostalState.PUNJAB:
        result = 'PB';
        break;
      case PostalState.CHANDIGARH:
        result = 'CH';
        break;
      case PostalState.UTTARAKHAND:
        result = 'UK';
        break;
      case PostalState.HARYANA:
        result = 'HR';
        break;
      case PostalState.DELHI:
        result = 'DL';
        break;
      case PostalState.RAJASTHAN:
        result = 'RJ';
        break;
      case PostalState.UTTAR_PRADESH:
        result = 'UP';
        break;
      case PostalState.BIHAR:
        result = 'BR';
        break;
      case PostalState.SIKKIM:
        result = 'SK';
        break;
      case PostalState.ARUNACHAL_PRADESH:
        result = 'AR';
        break;
      case PostalState.NAGALAND:
        result = 'NL';
        break;
      case PostalState.MANIPUR:
        result = 'MN';
        break;
      case PostalState.MIZORAM:
        result = 'MZ';
        break;
      case PostalState.TRIPURA:
        result = 'TR';
        break;
      case PostalState.MEGHALAYA:
        result = 'ML';
        break;
      case PostalState.ASSAM:
        result = 'AS';
        break;
      case PostalState.WEST_BENGAL:
        result = 'WB';
        break;
      case PostalState.JHARKHAND:
        result = 'JH';
        break;
      case PostalState.ODISHA:
        result = 'OD';
        break;
      case PostalState.CHATTISGARH:
      case PostalState.CHHATTISGARH:
        result = 'CG';
        break;
      case PostalState.MADHYA_PRADESH:
        result = 'MP';
        break;
      case PostalState.GUJARAT:
        result = 'GJ';
        break;
      case PostalState.DAMAN_AND_DIU:
      case PostalState.DADRA_AND_NAGAR_HAVELI:
        result = 'DNHDD';
        break;
      case PostalState.MAHARASHTRA:
        result = 'MH';
        break;
      case PostalState.ANDHRA_PRADESH:
        result = 'AD';
        break;
      case PostalState.KARNATAKA:
        result = 'KA';
        break;
      case PostalState.GOA:
        result = 'GA';
        break;
      case PostalState.LAKSHWADEEP:
        result = 'LD';
        break;
      case PostalState.KERALA:
        result = 'KL';
        break;
      case PostalState.TAMIL_NADU:
        result = 'TN';
        break;
      case PostalState.PUDUCHERRY:
      case PostalState.PONDICHERRY:
        result = 'PY';
        break;
      case PostalState.ANDAMAN_AND_NICOBAR_ISLANDS:
        result = 'AN';
        break;
      case PostalState.TELANGANA:
        result = 'TS';
        break;
      case PostalState.LADAKH:
        result = 'LA';
        break;
    }

    return result;
  }

  public static shortCodeToFullState(state: string): string {
    var result: string = '';
    switch (state) {
      case 'JK':
        result = CommonUIUtils.upperCaseUnderscoreToHumanFriendly(PostalState.JAMMU_AND_KASHMIR);
        break;
      case 'HP':
        result = CommonUIUtils.upperCaseUnderscoreToHumanFriendly(PostalState.HIMACHAL_PRADESH);
        break;
      case 'PB':
        result = CommonUIUtils.upperCaseUnderscoreToHumanFriendly(PostalState.PUNJAB);
        break;
      case 'CH':
        result = CommonUIUtils.upperCaseUnderscoreToHumanFriendly(PostalState.CHANDIGARH);
        break;
      case 'UK':
        result = CommonUIUtils.upperCaseUnderscoreToHumanFriendly(PostalState.UTTARAKHAND);
        break;
      case 'HR':
        result = CommonUIUtils.upperCaseUnderscoreToHumanFriendly(PostalState.HARYANA);
        break;
      case 'DL':
        result = CommonUIUtils.upperCaseUnderscoreToHumanFriendly(PostalState.DELHI);
        break;
      case 'RJ':
        result = CommonUIUtils.upperCaseUnderscoreToHumanFriendly(PostalState.RAJASTHAN);
        break;
      case 'UP':
        result = CommonUIUtils.upperCaseUnderscoreToHumanFriendly(PostalState.UTTAR_PRADESH);
        break;
      case 'BR':
        result = CommonUIUtils.upperCaseUnderscoreToHumanFriendly(PostalState.BIHAR);
        break;
      case 'SK':
        result = CommonUIUtils.upperCaseUnderscoreToHumanFriendly(PostalState.SIKKIM);
        break;
      case 'AR':
        result = CommonUIUtils.upperCaseUnderscoreToHumanFriendly(PostalState.ARUNACHAL_PRADESH);
        break;
      case 'NL':
        result = CommonUIUtils.upperCaseUnderscoreToHumanFriendly(PostalState.NAGALAND);
        break;
      case 'MN':
        result = CommonUIUtils.upperCaseUnderscoreToHumanFriendly(PostalState.MANIPUR);
        break;
      case 'MZ':
        result = CommonUIUtils.upperCaseUnderscoreToHumanFriendly(PostalState.MIZORAM);
        break;
      case 'TR':
        result = CommonUIUtils.upperCaseUnderscoreToHumanFriendly(PostalState.TRIPURA);
        break;
      case 'ML':
        result = CommonUIUtils.upperCaseUnderscoreToHumanFriendly(PostalState.MEGHALAYA);
        break;
      case 'AS':
        result = CommonUIUtils.upperCaseUnderscoreToHumanFriendly(PostalState.ASSAM);
        break;
      case 'WB':
        result = CommonUIUtils.upperCaseUnderscoreToHumanFriendly(PostalState.WEST_BENGAL);
        break;
      case 'JH':
        result = CommonUIUtils.upperCaseUnderscoreToHumanFriendly(PostalState.JHARKHAND);
        break;
      case 'OD':
        result = CommonUIUtils.upperCaseUnderscoreToHumanFriendly(PostalState.ODISHA);
        break;
      case 'CG':
        result = CommonUIUtils.upperCaseUnderscoreToHumanFriendly(PostalState.CHATTISGARH);
        break;
      case 'MP':
        result = CommonUIUtils.upperCaseUnderscoreToHumanFriendly(PostalState.MADHYA_PRADESH);
        break;
      case 'GJ':
        result = CommonUIUtils.upperCaseUnderscoreToHumanFriendly(PostalState.GUJARAT);
        break;
      case 'DNHDD':
        result = CommonUIUtils.upperCaseUnderscoreToHumanFriendly(PostalState.DAMAN_AND_DIU);
        break;
      case 'MH':
        result = CommonUIUtils.upperCaseUnderscoreToHumanFriendly(PostalState.MAHARASHTRA);
        break;
      case 'AD':
        result = CommonUIUtils.upperCaseUnderscoreToHumanFriendly(PostalState.ANDHRA_PRADESH);
        break;
      case 'KA':
        result = CommonUIUtils.upperCaseUnderscoreToHumanFriendly(PostalState.KARNATAKA);
        break;
      case 'GA':
        result = CommonUIUtils.upperCaseUnderscoreToHumanFriendly(PostalState.GOA);
        break;
      case 'LD':
        result = CommonUIUtils.upperCaseUnderscoreToHumanFriendly(PostalState.LAKSHWADEEP);
        break;
      case 'KL':
        result = CommonUIUtils.upperCaseUnderscoreToHumanFriendly(PostalState.KERALA);
        break;
      case 'TN':
        result = CommonUIUtils.upperCaseUnderscoreToHumanFriendly(PostalState.TAMIL_NADU);
        break;
      case 'PY':
        result = CommonUIUtils.upperCaseUnderscoreToHumanFriendly(PostalState.PUDUCHERRY);
        break;
      case 'AN':
        result = CommonUIUtils.upperCaseUnderscoreToHumanFriendly(PostalState.ANDAMAN_AND_NICOBAR_ISLANDS);
        break;
      case 'TS':
        result = CommonUIUtils.upperCaseUnderscoreToHumanFriendly(PostalState.TELANGANA);
        break;
      case 'LA':
        result = CommonUIUtils.upperCaseUnderscoreToHumanFriendly(PostalState.LADAKH);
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
}
