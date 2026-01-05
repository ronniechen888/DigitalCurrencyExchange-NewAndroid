package com.bizzan.ui.reason.model;

import java.io.Serializable;

public class AllScheduledVoteBean implements Serializable {


   /**
    * id : 3
    * activityId : 1
    * memberId : 600200
    * coinUnit : ETH
    * baseUnit : USDT
    * cycle : 0
    * amount : 101
    * averagePrice : 0
    * cumulativeAmount : 0
    * cumulativeBuyAmount : 0
    * status : 0
    * delFlag : 0
    * nextTime : 2022-07-04 00:00:00
    * startTime : 00:00:00
    * createTime : 2022-07-03 13:26:17
    * updateTime : 2022-07-03 13:26:17
    * profitLoss : 0.0000
    * roi : 0%
    */

   private String id;
   private String activityId;
   private String memberId;
   private String coinUnit;
   private String baseUnit;
   private int cycle;
   private String amount;
   private String averagePrice;

   //累计投资
   private String cumulativeAmount;

   //持有
   private String cumulativeBuyAmount;
   private String status;
   private String delFlag;
   private String nextTime;
   private String startTime;
   private String createTime;
   private String updateTime;
   private String profitLoss;
   private String roi;


   public String getId() {
      return id;
   }

   public void setId(String id) {
      this.id = id;
   }

   public String getActivityId() {
      return activityId;
   }

   public void setActivityId(String activityId) {
      this.activityId = activityId;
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

   public String getBaseUnit() {
      return baseUnit;
   }

   public void setBaseUnit(String baseUnit) {
      this.baseUnit = baseUnit;
   }

   public int getCycle() {
      return cycle;
   }

   public void setCycle(int cycle) {
      this.cycle = cycle;
   }

   public String getAmount() {
      return amount;
   }

   public void setAmount(String amount) {
      this.amount = amount;
   }

   public String getAveragePrice() {
      return averagePrice;
   }

   public void setAveragePrice(String averagePrice) {
      this.averagePrice = averagePrice;
   }

   public String getCumulativeAmount() {
      return cumulativeAmount;
   }

   public void setCumulativeAmount(String cumulativeAmount) {
      this.cumulativeAmount = cumulativeAmount;
   }

   public String getCumulativeBuyAmount() {
      return cumulativeBuyAmount;
   }

   public void setCumulativeBuyAmount(String cumulativeBuyAmount) {
      this.cumulativeBuyAmount = cumulativeBuyAmount;
   }

   public String getStatus() {
      return status;
   }

   public void setStatus(String status) {
      this.status = status;
   }

   public String getDelFlag() {
      return delFlag;
   }

   public void setDelFlag(String delFlag) {
      this.delFlag = delFlag;
   }

   public String getNextTime() {
      return nextTime;
   }

   public void setNextTime(String nextTime) {
      this.nextTime = nextTime;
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

   public String getProfitLoss() {
      return profitLoss;
   }

   public void setProfitLoss(String profitLoss) {
      this.profitLoss = profitLoss;
   }

   public String getRoi() {
      return roi;
   }

   public void setRoi(String roi) {
      this.roi = roi;
   }
}
