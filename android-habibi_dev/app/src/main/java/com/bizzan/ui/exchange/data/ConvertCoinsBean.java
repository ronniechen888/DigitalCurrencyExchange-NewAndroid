package com.bizzan.ui.exchange.data;

import java.io.Serializable;
import java.util.List;

public class ConvertCoinsBean implements Serializable {

    /**
     * data : [{"id":1,"sort":2,"status":1,"maxAmount":50000,"minAmount":50,"fee":0.1,"coinUnit":"USDT","createTime":"2022-05-24 11:14:03","updateTime":"2022-05-26 23:16:19"},{"id":2,"sort":1,"status":1,"maxAmount":10,"minAmount":0.01,"fee":0.1,"coinUnit":"BTC","createTime":"2022-05-25 09:36:08","updateTime":"2022-05-26 23:16:13"}]
     * code : 0
     * message : SUCCESS
     * totalPage : null
     * totalElement : null
     */

    private int code;
    private String message;
    private Object totalPage;
    private Object totalElement;
    private List<DataBean> data;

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

    public Object getTotalPage() {
        return totalPage;
    }

    public void setTotalPage(Object totalPage) {
        this.totalPage = totalPage;
    }

    public Object getTotalElement() {
        return totalElement;
    }

    public void setTotalElement(Object totalElement) {
        this.totalElement = totalElement;
    }

    public List<DataBean> getData() {
        return data;
    }

    public void setData(List<DataBean> data) {
        this.data = data;
    }

    public static class DataBean implements Serializable{
        /**
         * id : 1
         * sort : 2
         * status : 1
         * maxAmount : 50000.0
         * minAmount : 50.0
         * fee : 0.1
         * coinUnit : USDT
         * createTime : 2022-05-24 11:14:03
         * updateTime : 2022-05-26 23:16:19
         */

        private int id;
        private int sort;
        private int status;
        private double maxAmount;
        private double minAmount;
        private double fee;
        private String coinUnit;
        private String createTime;
        private String updateTime;

        public int getId() {
            return id;
        }

        public void setId(int id) {
            this.id = id;
        }

        public int getSort() {
            return sort;
        }

        public void setSort(int sort) {
            this.sort = sort;
        }

        public int getStatus() {
            return status;
        }

        public void setStatus(int status) {
            this.status = status;
        }

        public double getMaxAmount() {
            return maxAmount;
        }

        public void setMaxAmount(double maxAmount) {
            this.maxAmount = maxAmount;
        }

        public double getMinAmount() {
            return minAmount;
        }

        public void setMinAmount(double minAmount) {
            this.minAmount = minAmount;
        }

        public double getFee() {
            return fee;
        }

        public void setFee(double fee) {
            this.fee = fee;
        }

        public String getCoinUnit() {
            return coinUnit;
        }

        public void setCoinUnit(String coinUnit) {
            this.coinUnit = coinUnit;
        }

        public String getCreateTime() {
            return createTime;
        }

        public void setCreateTime(String createTime) {
            this.createTime = createTime;
        }

        public String getUpdateTime() {
            return updateTime;
        }

        public void setUpdateTime(String updateTime) {
            this.updateTime = updateTime;
        }
    }
}
