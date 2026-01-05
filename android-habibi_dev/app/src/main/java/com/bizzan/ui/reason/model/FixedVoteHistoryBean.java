package com.bizzan.ui.reason.model;

import java.io.Serializable;

public class FixedVoteHistoryBean implements Serializable {

   /**
    * id : 30
    * planId : 3
    * memberId : 600200
    * coinUnit : ETH
    * baseUnit : USDT
    * fee : 8.3E-5
    * num : 0.08295109
    * baseNum : 101
    * status : 0
    * investTime : 2022-07-10 00:00:00
    * createTime : 2022-07-10 00:00:02
    * updateTime : 2022-07-10 00:00:02
    */

   private String id;
   private String planId;
   private String memberId;
   private String coinUnit;
   private String baseUnit;
   private String fee;
   private String num;
   private String baseNum;
   private int status;
   private String investTime;
   private String createTime;
   private String updateTime;

   public String getId() {
      return id;
   }

   public void setId(String id) {
      this.id = id;
   }

   public String getPlanId() {
      return planId;
   }

   public void setPlanId(String planId) {
      this.planId = planId;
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

   public String getFee() {
      return fee;
   }

   public void setFee(String fee) {
      this.fee = fee;
   }

   public String getNum() {
      return num;
   }

   public void setNum(String num) {
      this.num = num;
   }

   public String getBaseNum() {
      return baseNum;
   }

   public void setBaseNum(String baseNum) {
      this.baseNum = baseNum;
   }

   public int getStatus() {
      return status;
   }

   public void setStatus(int status) {
      this.status = status;
   }

   public String getInvestTime() {
      return investTime;
   }

   public void setInvestTime(String investTime) {
      this.investTime = investTime;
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
