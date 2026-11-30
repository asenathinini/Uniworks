package za.ac.cput.uniworksbackend.payfast;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * PayFast settings. The defaults are PayFast's public sandbox test merchant, so the app works
 * in sandbox without any setup. For your own sandbox/live account set the PAYFAST_* variables.
 */
@Component
public class PayFastProperties {

    private final boolean sandbox;
    private final String merchantId;
    private final String merchantKey;
    private final String passphrase;
    private final String returnUrl;
    private final String cancelUrl;
    private final String notifyUrl;
    private final boolean checkSourceIp;

    public PayFastProperties(
            @Value("${uniworks.payfast.sandbox:true}") boolean sandbox,
            @Value("${uniworks.payfast.merchant-id:10000100}") String merchantId,
            @Value("${uniworks.payfast.merchant-key:46f0cd694581a}") String merchantKey,
            @Value("${uniworks.payfast.passphrase:}") String passphrase,
            @Value("${uniworks.payfast.return-url:http://localhost:5173/payment/return}") String returnUrl,
            @Value("${uniworks.payfast.cancel-url:http://localhost:5173/payment/cancelled}") String cancelUrl,
            @Value("${uniworks.payfast.notify-url:}") String notifyUrl,
            @Value("${uniworks.payfast.check-source-ip:true}") boolean checkSourceIp) {
        this.sandbox = sandbox;
        this.merchantId = merchantId;
        this.merchantKey = merchantKey;
        this.passphrase = passphrase;
        this.returnUrl = returnUrl;
        this.cancelUrl = cancelUrl;
        this.notifyUrl = notifyUrl;
        this.checkSourceIp = checkSourceIp;
    }

    public boolean isSandbox() {
        return sandbox;
    }

    public String getMerchantId() {
        return merchantId;
    }

    public String getMerchantKey() {
        return merchantKey;
    }

    public String getPassphrase() {
        return passphrase;
    }

    public String getReturnUrl() {
        return returnUrl;
    }

    public String getCancelUrl() {
        return cancelUrl;
    }

    public String getNotifyUrl() {
        return notifyUrl;
    }

    public boolean isCheckSourceIp() {
        return checkSourceIp;
    }

    /** Where the browser posts the checkout form. */
    public String processUrl() {
        return (sandbox ? "https://sandbox.payfast.co.za" : "https://www.payfast.co.za") + "/eng/process";
    }

    /** Where we post an ITN back to confirm PayFast really sent it. */
    public String validateUrl() {
        return (sandbox ? "https://sandbox.payfast.co.za" : "https://www.payfast.co.za") + "/eng/query/validate";
    }
}
