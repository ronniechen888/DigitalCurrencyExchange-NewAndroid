package com.bizzan.ui.collection.model;

import java.io.Serializable;

public class AddPaymentBean implements Serializable {

   /**
    * fieldName : field_1
    * require : true
    * showText :
    * placeholder :
    * type : input
    */

   //字段名称
   private String fieldName;
   //是否必填
   private boolean require;
   //显示名称
   private String showText;
   //输入框内显示
   private String placeholder;
   //类型 input输入框  image图片 tip提示
   private String type;

   private String inputInfo;


   private String imageCodeUrl = "";

   public String getImageCodeUrl() {
      return imageCodeUrl;
   }

   public void setImageCodeUrl(String imageCodeUrl) {
      this.imageCodeUrl = imageCodeUrl;
   }

   public String getFieldName() {
      return fieldName;
   }

   public void setFieldName(String fieldName) {
      this.fieldName = fieldName;
   }

   public boolean isRequire() {
      return require;
   }

   public void setRequire(boolean require) {
      this.require = require;
   }

   public String getShowText() {
      return showText;
   }

   public void setShowText(String showText) {
      this.showText = showText;
   }

   public String getPlaceholder() {
      return placeholder;
   }

   public void setPlaceholder(String placeholder) {
      this.placeholder = placeholder;
   }

   public String getType() {
      return type;
   }

   public void setType(String type) {
      this.type = type;
   }

   public String getInputInfo() {
      return inputInfo;
   }

   public void setInputInfo(String inputInfo) {
      this.inputInfo = inputInfo;
   }
}
