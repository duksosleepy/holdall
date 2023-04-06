package com.xor.holdall.restdataoperations.recaptcha;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RecaptchaResponse {
    private boolean success;
    private String challengeTs;
    private String apkPackageName;
    private String[] errorCodes;

    @JsonProperty("success")
    public boolean getSuccess() {
        return success;
    }

    @JsonProperty("success")
    public void setSuccess(boolean value) {
        this.success = value;
    }

    @JsonProperty("challenge_ts")
    public String getChallengeTs() {
        return challengeTs;
    }

    @JsonProperty("challenge_ts")
    public void setChallengeTs(String value) {
        this.challengeTs = value;
    }

    @JsonProperty("apk_package_name")
    public String getApkPackageName() {
        return apkPackageName;
    }

    @JsonProperty("apk_package_name")
    public void setApkPackageName(String value) {
        this.apkPackageName = value;
    }

    @JsonProperty("error-codes")
    public String[] getErrorCodes() {
        return errorCodes;
    }

    @JsonProperty("error-codes")
    public void setErrorCodes(String[] value) {
        this.errorCodes = value;
    }
}
