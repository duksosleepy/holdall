import VNPayPaymentDetails from "Frontend/generated/com/xor/holdall/endpoint/salesorder/VNPayPaymentDetails";

export class VnPayUtils {

    public static parseUrlParameters(parameterString: string): VNPayPaymentDetails {
        const params = parameterString.replace('?', '').split('&');
        const paramMap: VNPayPaymentDetails = {}; // Create an empty object

        params.forEach(param => {
            const [key, value] = param.split('=');
            if (key === 'vnp_Amount') {
                paramMap.vnpAmount = decodeURIComponent(value);
            } else if (key === 'vnp_BankCode') {
                paramMap.vnpBankCode = decodeURIComponent(value);
            } else if (key === 'vnp_BankTranNo') {
                paramMap.vnpBankTranNo = decodeURIComponent(value);
            } else if (key === 'vnp_CardType') {
                paramMap.vnpCardType = decodeURIComponent(value);
            } else if (key === 'vnp_OrderInfo') {
                paramMap.vnpOrderInfo = decodeURIComponent(value);
            } else if (key === 'vnp_PayDate') {
                paramMap.vnpPayDate = decodeURIComponent(value);
            } else if (key === 'vnp_ResponseCode') {
                paramMap.vnpResponseCode = decodeURIComponent(value);
            } else if (key === 'vnp_TmnCode') {
                paramMap.vnpTmnCode = decodeURIComponent(value);
            } else if (key === 'vnp_TransactionNo') {
                paramMap.vnpTransactionNo = decodeURIComponent(value);
            } else if (key === 'vnp_TransactionStatus') {
                paramMap.vnpTransactionStatus = decodeURIComponent(value);
            } else if (key === 'vnp_TxnRef') {
                paramMap.vnpTxnRef = decodeURIComponent(value);
            } else if (key === 'vnp_SecureHash') {
                paramMap.vnpSecureHash = decodeURIComponent(value);
            }
        });

        return paramMap;
    }


}