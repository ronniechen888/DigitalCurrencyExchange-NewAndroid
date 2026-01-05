package com.bizzan.entity;

import java.io.Serializable;
import java.util.List;

public class MyLockBean implements Serializable {

    /**
     * content : [{"id":4,"image":"","title":"USDT锁仓挖矿活动","memberId":600834,"activityId":3,"period":0,"lockedStatus":1,"lockedDays":11,"releasedDays":1,"releaseUnit":"USDT","totalLocked":5,"releaseType":0,"releasePercent":0,"releaseCurrentpercent":0,"releaseTimes":1,"originReleaseamount":0.45454545,"currentReleaseamount":0.45454545,"totalRelease":0.45454545,"lockedInvite":1,"lockedInvitelimit":1,"endTime":"2021-12-06 16:49:32","createTime":"2021-11-25 16:49:32"},{"id":3,"image":"","title":"USDT锁仓挖矿活动","memberId":600834,"activityId":3,"period":0,"lockedStatus":1,"lockedDays":11,"releasedDays":1,"releaseUnit":"USDT","totalLocked":100,"releaseType":0,"releasePercent":0,"releaseCurrentpercent":0,"releaseTimes":1,"originReleaseamount":9.09090909,"currentReleaseamount":9.09090909,"totalRelease":9.09090909,"lockedInvite":1,"lockedInvitelimit":1,"endTime":"2021-12-06 16:49:30","createTime":"2021-11-25 16:49:31"}]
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
         * id : 4
         * image :
         * title : USDT锁仓挖矿活动
         * memberId : 600834
         * activityId : 3
         * period : 0
         * lockedStatus : 1
         * lockedDays : 11
         * releasedDays : 1
         * releaseUnit : USDT
         * totalLocked : 5.0
         * releaseType : 0
         * releasePercent : 0.0
         * releaseCurrentpercent : 0.0
         * releaseTimes : 1.0
         * originReleaseamount : 0.45454545
         * currentReleaseamount : 0.45454545
         * totalRelease : 0.45454545
         * lockedInvite : 1.0
         * lockedInvitelimit : 1.0
         * endTime : 2021-12-06 16:49:32
         * createTime : 2021-11-25 16:49:32
         */

        private int id;
        private String image;
        private String title;
        private int memberId;
        private int activityId;
        private int period;
        private int lockedStatus;
        private int lockedDays;
        private int releasedDays;
        private String releaseUnit;
        private String totalLocked;
        private int releaseType;
        private String releasePercent;
        private String releaseCurrentpercent;
        private String releaseTimes;
        private String originReleaseamount;
        private String currentReleaseamount;
        private String totalRelease;
        private String lockedInvite;
        private String lockedInvitelimit;
        private String endTime;
        private String createTime;

        public int getId() {
            return id;
        }

        public void setId(int id) {
            this.id = id;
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

        public int getLockedStatus() {
            return lockedStatus;
        }

        public void setLockedStatus(int lockedStatus) {
            this.lockedStatus = lockedStatus;
        }

        public int getLockedDays() {
            return lockedDays;
        }

        public void setLockedDays(int lockedDays) {
            this.lockedDays = lockedDays;
        }

        public int getReleasedDays() {
            return releasedDays;
        }

        public void setReleasedDays(int releasedDays) {
            this.releasedDays = releasedDays;
        }

        public String getReleaseUnit() {
            return releaseUnit;
        }

        public void setReleaseUnit(String releaseUnit) {
            this.releaseUnit = releaseUnit;
        }

        public String getTotalLocked() {
            return totalLocked;
        }

        public void setTotalLocked(String totalLocked) {
            this.totalLocked = totalLocked;
        }

        public int getReleaseType() {
            return releaseType;
        }

        public void setReleaseType(int releaseType) {
            this.releaseType = releaseType;
        }

        public String getReleasePercent() {
            return releasePercent;
        }

        public void setReleasePercent(String releasePercent) {
            this.releasePercent = releasePercent;
        }

        public String getReleaseCurrentpercent() {
            return releaseCurrentpercent;
        }

        public void setReleaseCurrentpercent(String releaseCurrentpercent) {
            this.releaseCurrentpercent = releaseCurrentpercent;
        }

        public String getReleaseTimes() {
            return releaseTimes;
        }

        public void setReleaseTimes(String releaseTimes) {
            this.releaseTimes = releaseTimes;
        }

        public String getOriginReleaseamount() {
            return originReleaseamount;
        }

        public void setOriginReleaseamount(String originReleaseamount) {
            this.originReleaseamount = originReleaseamount;
        }

        public String getCurrentReleaseamount() {
            return currentReleaseamount;
        }

        public void setCurrentReleaseamount(String currentReleaseamount) {
            this.currentReleaseamount = currentReleaseamount;
        }

        public String getTotalRelease() {
            return totalRelease;
        }

        public void setTotalRelease(String totalRelease) {
            this.totalRelease = totalRelease;
        }

        public String getLockedInvite() {
            return lockedInvite;
        }

        public void setLockedInvite(String lockedInvite) {
            this.lockedInvite = lockedInvite;
        }

        public String getLockedInvitelimit() {
            return lockedInvitelimit;
        }

        public void setLockedInvitelimit(String lockedInvitelimit) {
            this.lockedInvitelimit = lockedInvitelimit;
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
