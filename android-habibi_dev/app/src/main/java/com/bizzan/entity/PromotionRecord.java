package com.bizzan.entity;

/**
 * Created by Administrator on 2018/5/8 0008.
 */

public class PromotionRecord {

    /**
     * createTime : 2018-03-27 19:36:45
     * username : charlzon
     * level : 0
     */

    private String createTime;
    private String username;
    private String level;

    private String realNameStatus;

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public String getRealNameStatus() {
        return realNameStatus;
    }

    public void setRealNameStatus(String realNameStatus) {
        this.realNameStatus = realNameStatus;
    }
}
