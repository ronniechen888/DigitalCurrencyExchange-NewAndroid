package com.bizzan.ui.reason.model;

import java.io.Serializable;

public class RegularBean implements Serializable {

   /**
    * id : 8
    * coinUnit : BTC
    * name : BTC(30天)定期理财
    * rate : 0.15
    * duration : 30
    * num : 0.01
    * sort : 5
    * status : 1
    * createTime : 2022-07-02 17:35:26
    * updateTime : 2022-07-02 17:41:52
    */

   private String id;
   private String coinUnit;
   private String name;
   private String rate;
   private String duration;
   private String num;
   private String sort;
   private String status;
   private String createTime;
   private String updateTime;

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

   public String getName() {
      return name;
   }

   public void setName(String name) {
      this.name = name;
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
}
