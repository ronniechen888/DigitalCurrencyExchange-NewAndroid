package com.bizzan.entity;

/**
 * author: wuzongjie
 * time  : 2018/4/27 0027 09:43
 * desc  :
 */

public class Money {

    /**
     * data : {"id":260,"memberId":51,"coin":{"name":"USDT","nameCn":"泰达币T","unit":"USDT","status":0,"minTxFee":2.0E-4,"cnyRate":0,"maxTxFee":2.0E-4,"usdRate":0,"enableRpc":1,"sort":1,"canWithdraw":1,"canRecharge":1,"canTransfer":1,"canAutoWithdraw":1,"withdrawThreshold":0.1,"minWithdrawAmount":0.001,"maxWithdrawAmount":5,"isPlatformCoin":0,"hasLegal":false,"allBalance":null,"coldWalletAddress":null,"hotAllBalance":null,"minerFee":0,"withdrawScale":4},"balance":715999.18984241,"frozenBalance":53609.984005,"address":"1Gmmq5yf57DAEzm2tybggApF8rbXVs8h4M","isLock":0}
     * code : 0
     * message : success
     */

    private DataBean data;
    private int code;
    private String message;

    public DataBean getData() {
        return data;
    }

    public void setData(DataBean data) {
        this.data = data;
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public static class DataBean {
        /**
         * id : 260
         * memberId : 51
         * coin : {"name":"USDT","nameCn":"泰达币T","unit":"USDT","status":0,"minTxFee":2.0E-4,"cnyRate":0,"maxTxFee":2.0E-4,"usdRate":0,"enableRpc":1,"sort":1,"canWithdraw":1,"canRecharge":1,"canTransfer":1,"canAutoWithdraw":1,"withdrawThreshold":0.1,"minWithdrawAmount":0.001,"maxWithdrawAmount":5,"isPlatformCoin":0,"hasLegal":false,"allBalance":null,"coldWalletAddress":null,"hotAllBalance":null,"minerFee":0,"withdrawScale":4}
         * balance : 715999.18984241
         * frozenBalance : 53609.984005
         * address : 1Gmmq5yf57DAEzm2tybggApF8rbXVs8h4M
         * isLock : 0
         */

        private int id;
        private int memberId;
        private double balance;
        private String frozenBalance;
        private String isLock;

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

        public double getBalance() {
            return balance;
        }

        public void setBalance(double balance) {
            this.balance = balance;
        }

        public String getFrozenBalance() {
            return frozenBalance;
        }

        public void setFrozenBalance(String frozenBalance) {
            this.frozenBalance = frozenBalance;
        }


        public String getIsLock() {
            return isLock;
        }

        public void setIsLock(String isLock) {
            this.isLock = isLock;
        }

    }
}
