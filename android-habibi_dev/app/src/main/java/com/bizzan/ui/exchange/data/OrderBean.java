package com.bizzan.ui.exchange.data;

import java.io.Serializable;
import java.util.List;

public class OrderBean implements Serializable {


    private List<ContentBean> content;

    public List<ContentBean> getContent() {
        return content;
    }

    public void setContent(List<ContentBean> content) {
        this.content = content;
    }

    public static class ContentBean implements Serializable{
        /**
         * id : 36
         * memberId : 600200
         * fromUnit : USDT
         * toUnit : ETH
         * price : 5.5923E-4
         * fromAmount : 14.0
         * fee : 1.1744E-4
         * toAmount : 0.00771178
         * status : 1
         * createTime : 2022-06-03 18:17:58
         */

        private int id;
        private int memberId;
        private String fromUnit;
        private String toUnit;
        private String price;
        private String fromAmount;
        private String fee;
        private String toAmount;
        private int status;
        private String createTime;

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

        public String getFromUnit() {
            return fromUnit;
        }

        public void setFromUnit(String fromUnit) {
            this.fromUnit = fromUnit;
        }

        public String getToUnit() {
            return toUnit;
        }

        public void setToUnit(String toUnit) {
            this.toUnit = toUnit;
        }

        public String getPrice() {
            return price;
        }

        public void setPrice(String price) {
            this.price = price;
        }

        public String getFromAmount() {
            return fromAmount;
        }

        public void setFromAmount(String fromAmount) {
            this.fromAmount = fromAmount;
        }

        public String getFee() {
            return fee;
        }

        public void setFee(String fee) {
            this.fee = fee;
        }

        public String getToAmount() {
            return toAmount;
        }

        public void setToAmount(String toAmount) {
            this.toAmount = toAmount;
        }

        public int getStatus() {
            return status;
        }

        public void setStatus(int status) {
            this.status = status;
        }

        public String getCreateTime() {
            return createTime;
        }

        public void setCreateTime(String createTime) {
            this.createTime = createTime;
        }
    }
}
