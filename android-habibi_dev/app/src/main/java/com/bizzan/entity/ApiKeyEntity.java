package com.bizzan.entity;

import java.io.Serializable;

public class ApiKeyEntity implements Serializable {

    private String apiKey;
    private String secretKey;
    private String[] permissions;
    private String[] bindIps;
    private String remark;

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public String getSecretKey() {
        return secretKey;
    }

    public void setSecretKey(String secretKey) {
        this.secretKey = secretKey;
    }

    public String[] getPermissions() {
        return permissions;
    }

    public void setPermissions(String[] permissions) {
        this.permissions = permissions;
    }

    public String[] getBindIps() {
        return bindIps;
    }

    public void setBindIps(String[] bindIps) {
        this.bindIps = bindIps;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
