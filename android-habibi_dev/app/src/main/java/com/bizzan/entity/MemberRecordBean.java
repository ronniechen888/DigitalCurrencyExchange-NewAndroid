package com.bizzan.entity;

import java.io.Serializable;

public class MemberRecordBean implements Serializable {

   /**
    * id : 8
    * activityId : 1
    * activityName : null
    * memberId : 600834
    * state : 2
    * type : 5
    * freezeAmount : 0
    * amount : 2
    * price : 1
    * turnover : 2
    * coinSymbol : 台
    * baseSymbol : USDT
    * createTime : 2021-11-25 16:44:27
    */

   private int id;
   private int activityId;
   private Object activityName;
   private int memberId;
   private int state;
   private int type;
   private int freezeAmount;
   private int amount;
   private int price;
   private int turnover;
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

   public Object getActivityName() {
      return activityName;
   }

   public void setActivityName(Object activityName) {
      this.activityName = activityName;
   }

   public int getMemberId() {
      return memberId;
   }

   public void setMemberId(int memberId) {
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

   public int getFreezeAmount() {
      return freezeAmount;
   }

   public void setFreezeAmount(int freezeAmount) {
      this.freezeAmount = freezeAmount;
   }

   public int getAmount() {
      return amount;
   }

   public void setAmount(int amount) {
      this.amount = amount;
   }

   public int getPrice() {
      return price;
   }

   public void setPrice(int price) {
      this.price = price;
   }

   public int getTurnover() {
      return turnover;
   }

   public void setTurnover(int turnover) {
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
