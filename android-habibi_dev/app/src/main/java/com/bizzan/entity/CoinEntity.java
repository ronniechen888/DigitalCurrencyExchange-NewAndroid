package com.bizzan.entity;

import java.io.Serializable;

public class CoinEntity implements Serializable {
    /**
     * {
     * "coinname" : "USDT",
     * "protocol" : 1,
     * "protocolname" : "Ethereum",
     * "decimals" : 6,
     * "withdrawfee" : 0.0,
     * "minwithdrawfee" : 24.0,
     * "iswithdraw" : 1,
     * "isrecharge" : 0,
     * "isautowithdraw" : 0,
     * "minwithdraw" : 50.0,
     * "maxwithdraw" : 100000.0,
     * "minrecharge" : 0.001,
     * "confirms" : 20,
     * "memoaddress" : ""
     * }
     */

    private String coinName;
    private int protocol;
    private String protocolName;
    private int decimals;
    private double withdrawFee;
    private double minWithdrawFee;
    //之前是0 1 0-否 1-是 现在是 IS_TRUE IS_FALSE
    //0 对应的是 IS_FALSE  1对应的是 IS_TRUE
    private String isWithdraw;
    private String isRecharge;
    private String isAutoWithdraw;
    private double minWithdraw;
    private double maxWithdraw;
    private double minRecharge;
    private int confirms;
    private String memoAddress;



    public int getProtocol() {
        return protocol;
    }

    public void setProtocol(int protocol) {
        this.protocol = protocol;
    }



    public int getDecimals() {
        return decimals;
    }

    public void setDecimals(int decimals) {
        this.decimals = decimals;
    }

    public double getWithdrawFee() {
        return withdrawFee;
    }

    public void setWithdrawFee(double withdrawFee) {
        this.withdrawFee = withdrawFee;
    }



    public int getConfirms() {
        return confirms;
    }

    public void setConfirms(int confirms) {
        this.confirms = confirms;
    }

    public String getCoinName() {
        return coinName;
    }

    public void setCoinName(String coinName) {
        this.coinName = coinName;
    }

    public String getProtocolName() {
        return protocolName;
    }

    public void setProtocolName(String protocolName) {
        this.protocolName = protocolName;
    }

    public double getMinWithdrawFee() {
        return minWithdrawFee;
    }

    public void setMinWithdrawFee(double minWithdrawFee) {
        this.minWithdrawFee = minWithdrawFee;
    }

    public String getIsWithdraw() {
        return isWithdraw;
    }

    public void setIsWithdraw(String isWithdraw) {
        this.isWithdraw = isWithdraw;
    }

    public String getIsRecharge() {
        return isRecharge;
    }

    public void setIsRecharge(String isRecharge) {
        this.isRecharge = isRecharge;
    }

    public String getIsAutoWithdraw() {
        return isAutoWithdraw;
    }

    public void setIsAutoWithdraw(String isAutoWithdraw) {
        this.isAutoWithdraw = isAutoWithdraw;
    }

    public double getMinWithdraw() {
        return minWithdraw;
    }

    public void setMinWithdraw(double minWithdraw) {
        this.minWithdraw = minWithdraw;
    }

    public double getMaxWithdraw() {
        return maxWithdraw;
    }

    public void setMaxWithdraw(double maxWithdraw) {
        this.maxWithdraw = maxWithdraw;
    }

    public double getMinRecharge() {
        return minRecharge;
    }

    public void setMinRecharge(double minRecharge) {
        this.minRecharge = minRecharge;
    }

    public String getMemoAddress() {
        return memoAddress;
    }

    public void setMemoAddress(String memoAddress) {
        this.memoAddress = memoAddress;
    }

    @Override
    public String toString() {
        return "CoinEntity{" +
                "coinName='" + coinName + '\'' +
                ", protocol=" + protocol +
                ", protocolName='" + protocolName + '\'' +
                ", decimals=" + decimals +
                ", withdrawFee=" + withdrawFee +
                ", minWithdrawFee=" + minWithdrawFee +
                ", isWithdraw='" + isWithdraw + '\'' +
                ", isRecharge='" + isRecharge + '\'' +
                ", isAutoWithdraw='" + isAutoWithdraw + '\'' +
                ", minWithdraw=" + minWithdraw +
                ", maxWithdraw=" + maxWithdraw +
                ", minRecharge=" + minRecharge +
                ", confirms=" + confirms +
                ", memoAddress='" + memoAddress + '\'' +
                '}';
    }
}
