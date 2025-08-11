package com.jojo.boot.graalvmwebtest.dto;

import com.jojo.boot.graalvmwebtest.enums.MfaType;

import java.io.Serializable;

public class SendTotpDto implements Serializable {

    private MfaType mfaType = MfaType.SMS;

    private String mfaId;

    public MfaType getMfaType() {
        return mfaType;
    }

    public void setMfaType(MfaType mfaType) {
        this.mfaType = mfaType;
    }

    public String getMfaId() {
        return mfaId;
    }

    public void setMfaId(String mfaId) {
        this.mfaId = mfaId;
    }
}
