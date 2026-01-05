package com.bizzan.entity;

import java.io.Serializable;
import java.util.List;

public class ParticipatedBean implements Serializable {

    /**
     * content : [{"id":8,"activityId":1,"activityName":"BIZZAN合伙人云矿机(4A）1","memberId":600834,"state":2,"type":5,"freezeAmount":0,"amount":2,"price":1,"turnover":2,"coinSymbol":"台","baseSymbol":"USDT","createTime":"2021-11-25 16:44:27"},{"id":7,"activityId":3,"activityName":"USDT锁仓挖矿活动","memberId":600834,"state":2,"type":6,"freezeAmount":5,"amount":5,"price":0.058,"turnover":5,"coinSymbol":"usdt","baseSymbol":"usdt","createTime":"2021-11-25 16:35:47"},{"id":6,"activityId":3,"activityName":"USDT锁仓挖矿活动","memberId":600834,"state":2,"type":6,"freezeAmount":100,"amount":100,"price":0.058,"turnover":100,"coinSymbol":"usdt","baseSymbol":"usdt","createTime":"2021-11-25 16:04:57"}]
     * last : true
     * totalPages : 1
     * totalElements : 3
     * sort : [{"direction":"DESC","property":"createTime","ignoreCase":false,"nullHandling":"NATIVE","ascending":false,"descending":true}]
     * first : true
     * numberOfElements : 3
     * size : 20
     * number : 0
     */

    private boolean last;
    private int totalPages;
    private int totalElements;
    private boolean first;
    private int numberOfElements;
    private int size;
    private int number;
    private List<ContentBean> content;

    public boolean isLast() {
        return last;
    }

    public void setLast(boolean last) {
        this.last = last;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public void setTotalPages(int totalPages) {
        this.totalPages = totalPages;
    }

    public int getTotalElements() {
        return totalElements;
    }

    public void setTotalElements(int totalElements) {
        this.totalElements = totalElements;
    }

    public boolean isFirst() {
        return first;
    }

    public void setFirst(boolean first) {
        this.first = first;
    }

    public int getNumberOfElements() {
        return numberOfElements;
    }

    public void setNumberOfElements(int numberOfElements) {
        this.numberOfElements = numberOfElements;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }

    public int getNumber() {
        return number;
    }

    public void setNumber(int number) {
        this.number = number;
    }

    public List<ContentBean> getContent() {
        return content;
    }

    public void setContent(List<ContentBean> content) {
        this.content = content;
    }


    public static class ContentBean implements Serializable{
        /**
         * id : 8
         * activityId : 1
         * activityName : BIZZAN合伙人云矿机(4A）1
         * memberId : 600834
         * state : 2
         * type : 5
         * freezeAmount : 0.0
         * amount : 2.0
         * price : 1.0
         * turnover : 2.0
         * coinSymbol : 台
         * baseSymbol : USDT
         * createTime : 2021-11-25 16:44:27
         */

//        {
//            "id": 3,
//                "activityId": 1,
//                "amount": 11,
//                "baseSymbol": "USDT",
//                "coinSymbol": "台",
//                "createTime": "2024-11-10 15:12:25",
//                "freezeAmount": 0,
//                "memberId": 600800,
//                "price": 1,
//                "state": 2,
//                "turnover": 11,
//                "type": 5,
//                "activityName": "币严合伙人云矿机(4A）"
//        }

        private int id;
        private int activityId;
        private String activityName;
        private String memberId;
        private int state;
        private int type;
        private String freezeAmount;
        private String amount;
        private String price;
        private String turnover;
        private String coinSymbol;
        private String baseSymbol;
        private String createTime;

        public int getId() {
            return id;
        }

        public void setId(int id) {
            this.id = id;
        }

        public int getActivityId() {
            return activityId;
        }

        public void setActivityId(int activityId) {
            this.activityId = activityId;
        }

        public String getActivityName() {
            return activityName;
        }

        public void setActivityName(String activityName) {
            this.activityName = activityName;
        }

        public String getMemberId() {
            return memberId;
        }

        public void setMemberId(String memberId) {
            this.memberId = memberId;
        }

        public int getState() {
            return state;
        }

        public void setState(int state) {
            this.state = state;
        }

        public int getType() {
            return type;
        }

        public void setType(int type) {
            this.type = type;
        }

        public String getFreezeAmount() {
            return freezeAmount;
        }

        public void setFreezeAmount(String freezeAmount) {
            this.freezeAmount = freezeAmount;
        }

        public String getAmount() {
            return amount;
        }

        public void setAmount(String amount) {
            this.amount = amount;
        }

        public String getPrice() {
            return price;
        }

        public void setPrice(String price) {
            this.price = price;
        }

        public String getTurnover() {
            return turnover;
        }

        public void setTurnover(String turnover) {
            this.turnover = turnover;
        }

        public String getCoinSymbol() {
            return coinSymbol;
        }

        public void setCoinSymbol(String coinSymbol) {
            this.coinSymbol = coinSymbol;
        }

        public String getBaseSymbol() {
            return baseSymbol;
        }

        public void setBaseSymbol(String baseSymbol) {
            this.baseSymbol = baseSymbol;
        }

        public String getCreateTime() {
            return createTime;
        }

        public void setCreateTime(String createTime) {
            this.createTime = createTime;
        }
    }
}
