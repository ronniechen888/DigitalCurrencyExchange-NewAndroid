package com.bizzan.ui.collection.model;

import java.io.Serializable;

public class AddPaymentMethodBean implements Serializable {

   private String inputInfo;

   private String title;
   private String hint;

   public String getTitle() {
      return title;
   }

   public void setTitle(String title) {
      this.title = title;
   }

   public String getHint() {
      return hint;
   }

   public void setHint(String hint) {
      this.hint = hint;
   }

   public String getInputInfo() {
      return inputInfo;
   }

   public void setInputInfo(String inputInfo) {
      this.inputInfo = inputInfo;
   }
}
