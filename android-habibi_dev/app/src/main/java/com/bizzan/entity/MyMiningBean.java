package com.bizzan.entity;

import java.io.Serializable;
import java.util.List;

public class MyMiningBean implements Serializable {

    /**
     * content : [{"id":44,"type":0,"image":"https://bizzanex.oss-cn-hangzhou.aliyuncs.com/2021/02/25/bc11e28f-a5f2-43cc-9b84-c788ac42a92b.png","title":"BIZZAN合伙人云矿机(4A）1","memberId":600834,"activityId":1,"period":0,"miningStatus":1,"miningDays":180,"miningedDays":1,"miningUnit":"BTC","miningDaysprofit":31,"currentDaysprofit":31,"totalProfit":31,"miningInvite":0,"miningInvitelimit":1,"endTime":"2022-05-24 16:46:56","createTime":"2021-11-25 16:46:57"},{"id":45,"type":0,"image":"https://bizzanex.oss-cn-hangzhou.aliyuncs.com/2021/02/25/bc11e28f-a5f2-43cc-9b84-c788ac42a92b.png","title":"BIZZAN合伙人云矿机(4A）1","memberId":600834,"activityId":1,"period":0,"miningStatus":1,"miningDays":180,"miningedDays":1,"miningUnit":"BTC","miningDaysprofit":31,"currentDaysprofit":31,"totalProfit":31,"miningInvite":0,"miningInvitelimit":1,"endTime":"2022-05-24 16:46:56","createTime":"2021-11-25 16:46:57"}]
     * last : true
     * totalPages : 1
     * totalElements : 2
     * sort : [{"direction":"DESC","property":"createTime","ignoreCase":false,"nullHandling":"NATIVE","ascending":false,"descending":true}]
     * first : true
     * numberOfElements : 2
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
         * id : 44
         * type : 0
         * image : https://bizzanex.oss-cn-hangzhou.aliyuncs.com/2021/02/25/bc11e28f-a5f2-43cc-9b84-c788ac42a92b.png
         * title : BIZZAN合伙人云矿机(4A）1
         * memberId : 600834
         * activityId : 1
         * period : 0
         * miningStatus : 1
         * miningDays : 180
         * miningedDays : 1
         * miningUnit : BTC
         * miningDaysprofit : 31.0
         * currentDaysprofit : 31.0
         * totalProfit : 31.0
         * miningInvite : 0.0
         * miningInvitelimit : 1.0
         * endTime : 2022-05-24 16:46:56
         * createTime : 2021-11-25 16:46:57
         */

        private int id;
        private int type;
        private String image;
        private String title;
        private int memberId;
        private int activityId;
        private int period;
        private int miningStatus;
        private int miningDays;
        private int miningedDays;
        private String miningUnit;
        private String miningDaysprofit;
        private String currentDaysprofit;
        private String totalProfit;
        private double miningInvite;
        private double miningInvitelimit;
        private String endTime;
        private String createTime;

        public int getId() {
            return id;
        }

        public void setId(int id) {
            this.id = id;
        }

        public int getType() {
            return type;
        }

        public void setType(int type) {
            this.type = type;
        }

        public String getImage() {
            return image;
        }

        public void setImage(String image) {
            this.image = image;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public int getMemberId() {
            return memberId;
        }

        public void setMemberId(int memberId) {
            this.memberId = memberId;
        }

        public int getActivityId() {
            return activityId;
        }

        public void setActivityId(int activityId) {
            this.activityId = activityId;
        }

        public int getPeriod() {
            return period;
        }

        public void setPeriod(int period) {
            this.period = period;
        }

        public int getMiningStatus() {
            return miningStatus;
        }

        public void setMiningStatus(int miningStatus) {
            this.miningStatus = miningStatus;
        }

        public int getMiningDays() {
            return miningDays;
        }

        public void setMiningDays(int miningDays) {
            this.miningDays = miningDays;
        }

        public int getMiningedDays() {
            return miningedDays;
        }

        public void setMiningedDays(int miningedDays) {
            this.miningedDays = miningedDays;
        }

        public String getMiningUnit() {
            return miningUnit;
        }

        public void setMiningUnit(String miningUnit) {
            this.miningUnit = miningUnit;
        }

        public String getMiningDaysprofit() {
            return miningDaysprofit;
        }

        public void setMiningDaysprofit(String miningDaysprofit) {
            this.miningDaysprofit = miningDaysprofit;
        }

        public String getCurrentDaysprofit() {
            return currentDaysprofit;
        }

        public void setCurrentDaysprofit(String currentDaysprofit) {
            this.currentDaysprofit = currentDaysprofit;
        }

        public String getTotalProfit() {
            return totalProfit;
        }

        public void setTotalProfit(String totalProfit) {
            this.totalProfit = totalProfit;
        }

        public double getMiningInvite() {
            return miningInvite;
        }

        public void setMiningInvite(double miningInvite) {
            this.miningInvite = miningInvite;
        }

        public double getMiningInvitelimit() {
            return miningInvitelimit;
        }

        public void setMiningInvitelimit(double miningInvitelimit) {
            this.miningInvitelimit = miningInvitelimit;
        }

        public String getEndTime() {
            return endTime;
        }

        public void setEndTime(String endTime) {
            this.endTime = endTime;
        }

        public String getCreateTime() {
            return createTime;
        }

        public void setCreateTime(String createTime) {
            this.createTime = createTime;
        }
    }
}
