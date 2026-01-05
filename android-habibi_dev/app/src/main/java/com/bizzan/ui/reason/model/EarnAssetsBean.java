package com.bizzan.ui.reason.model;

import java.io.Serializable;

public class EarnAssetsBean implements Serializable {

   /**
    * total : 80208.48
    * earn : 91.43584368
    * totalBtc : 4.10231588
    */

   //总价值（U）
   private String total;
   //价值BTC
   private String totalBtc;

   //earn总收益（U）
   private String earn;

   public String getTotal() {
      return total;
   }

   public void setTotal(String total) {
      this.total = total;
   }

   public String getTotalBtc() {
      return totalBtc;
   }

   public void setTotalBtc(String totalBtc) {
      this.totalBtc = totalBtc;
   }

   public String getEarn() {
      return earn;
   }

   public void setEarn(String earn) {
      this.earn = earn;
   }
}
