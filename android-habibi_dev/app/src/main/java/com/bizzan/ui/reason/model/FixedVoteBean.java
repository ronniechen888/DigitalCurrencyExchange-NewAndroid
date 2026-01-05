package com.bizzan.ui.reason.model;

import java.io.Serializable;

public class FixedVoteBean implements Serializable {

   /**
    * id : 1
    * coinUnit : ETH
    * baseUnit : USDT
    * rate : {"ty":"30","oy":"40","sm":"20","tm":"-23"}
    * fee : 0.001
    * num : 100
    * sort : 0
    * status : 1
    * createTime : 2022-06-27 14:14:58
    * updateTime : 2022-06-27 15:03:21
    * price : 1055.85
    */

   private String id;
   private String coinUnit;
   private String baseUnit;
   private String rate;
   private String fee;
   private String num;
   private String sort;
   private String status;
   private String createTime;
   private String updateTime;
   private String price;

   private int seletedRate = 0;

   public int getSeletedRate() {
      return seletedRate;
   }

   public void setSeletedRate(int seletedRate) {
      this.seletedRate = seletedRate;
   }

   public String getId() {
      return id;
   }

   public void setId(String id) {
      this.id = id;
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

   public String getSort() {
      return sort;
   }

   public void setSort(String sort) {
      this.sort = sort;
   }

   public String getStatus() {
      return status;
   }

   public void setStatus(String status) {
      this.status = status;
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

   public String getPrice() {
      return price;
   }

   public void setPrice(String price) {
      this.price = price;
   }

   public String getRate() {
      return rate;
   }

   public void setRate(String rate) {
      this.rate = rate;
   }
}
