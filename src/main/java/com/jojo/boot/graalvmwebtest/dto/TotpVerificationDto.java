package com.jojo.boot.graalvmwebtest.dto;

public class TotpVerificationDto {

    private String mfaId;

    private String code;

    public String getMfaId() {
        return mfaId;
    }

    public void setMfaId(String mfaId) {
        this.mfaId = mfaId;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }
}
