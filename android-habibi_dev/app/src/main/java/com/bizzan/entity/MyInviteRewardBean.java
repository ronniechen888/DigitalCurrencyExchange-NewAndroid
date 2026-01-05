package com.bizzan.entity;

import java.io.Serializable;

public class MyInviteRewardBean implements Serializable {

    /**
     * id : 10
     * memberId : 600800
     * fromMemberId : 600813
     * tradeId : 1641
     * level : 1
     * type : 2
     * amount : 0.5
     * rate : 5.0E-4
     * tradeAmount : 1000
     * createTime : 1638535616957
     * fromUser : zp7****.com
     */

    private int id;
    private int memberId;
    private int fromMemberId;
    private String tradeId;
    private int level;
    private int type;
    private double amount;
    private double rate;
    private int tradeAmount;
    private long createTime;
    private String fromUser;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getMemberId() {
        return memberId;
    }

    public void setMemberId(int memberId) {
        this.memberId = memberId;
    }

    public int getFromMemberId() {
        return fromMemberId;
    }

    public void setFromMemberId(int fromMemberId) {
        this.fromMemberId = fromMemberId;
    }

    public String getTradeId() {
        return tradeId;
    }

    public void setTradeId(String tradeId) {
        this.tradeId = tradeId;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public double getRate() {
        return rate;
    }

    public void setRate(double rate) {
        this.rate = rate;
    }

    public int getTradeAmount() {
        return tradeAmount;
    }

    public void setTradeAmount(int tradeAmount) {
        this.tradeAmount = tradeAmount;
    }

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

    public String getFromUser() {
        return fromUser;
    }

    public void setFromUser(String fromUser) {
        this.fromUser = fromUser;
    }
}
