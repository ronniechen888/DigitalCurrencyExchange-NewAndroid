package com.bizzan.ui.reason.model;

import java.io.Serializable;

public class AllPositionsBean implements Serializable {


   /**
    * id : 10
    * lockedId : 8
    * memberId : 600200
    * coinUnit : BTC
    * rate : 0.15
    * duration : 30
    * num : 1.1
    * earnNum : 0.01356168
    * status : 0
    * endTime : 2022-08-02 00:00:00
    * startTime : 2022-07-03 00:00:00
    * createTime : 2022-07-02 21:04:53
    * updateTime : 2022-07-02 21:04:53
    */

   private String id;
   private String lockedId;
   private String memberId;
   private String coinUnit;
   private String rate;
   private String duration;
   private String num;
   private String earnNum;
   private String status;
   private String endTime;
   private String startTime;
   private String createTime;
   private String updateTime;

   public String getId() {
      return id;
   }

   public void setId(String id) {
      this.id = id;
   }

   public String getLockedId() {
      return lockedId;
   }

   public void setLockedId(String lockedId) {
      this.lockedId = lockedId;
   }

   public String getMemberId() {
      return memberId;
   }

   public void setMemberId(String memberId) {
      this.memberId = memberId;
   }

   public String getCoinUnit() {
      return coinUnit;
   }

   public void setCoinUnit(String coinUnit) {
      this.coinUnit = coinUnit;
   }

   public String getRate() {
      return rate;
   }

   public void setRate(String rate) {
      this.rate = rate;
   }

   public String getDuration() {
      return duration;
   }

   public void setDuration(String duration) {
      this.duration = duration;
   }

   public String getNum() {
      return num;
   }

   public void setNum(String num) {
      this.num = num;
   }

   public String getEarnNum() {
      return earnNum;
   }

   public void setEarnNum(String earnNum) {
      this.earnNum = earnNum;
   }

   public String getStatus() {
      return status;
   }

   public void setStatus(String status) {
      this.status = status;
   }

   public String getEndTime() {
      return endTime;
   }

   public void setEndTime(String endTime) {
      this.endTime = endTime;
   }

   public String getStartTime() {
      return startTime;
   }

   public void setStartTime(String startTime) {
      this.startTime = startTime;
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
