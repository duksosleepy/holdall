package com.xor.holdall.endpoint.recaptcha;

import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.xor.groundwork.result.OperationResult;
import com.xor.holdall.restdataoperations.recaptcha.RecaptchaRestDataOperations;
import dev.hilla.Endpoint;
import dev.hilla.Nonnull;
import org.springframework.beans.factory.annotation.Autowired;

@Endpoint
@AnonymousAllowed
public class RecaptchaEndpoint {

    @Autowired
    private RecaptchaRestDataOperations recaptchaOperations;

    @Nonnull
    public OperationResult<Boolean> validateToken(@Nonnull String token) {
        var result = recaptchaOperations.verifyToken(token);
        if (result.getSuccess()) {
            return OperationResult.ok(result.getSuccess());
        }

        return OperationResult.error("Invalid captcha");
    }

    @Nonnull
    public String getCaptchaSiteKey() {
        return recaptchaOperations.getCaptchaSiteKey();
    }
}
