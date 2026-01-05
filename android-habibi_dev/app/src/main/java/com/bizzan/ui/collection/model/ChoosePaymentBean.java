package com.bizzan.ui.collection.model;

import java.io.Serializable;

public class ChoosePaymentBean implements Serializable {

   /**
    * id : 1
    * code : Absolut Bank
    * configJson : [{"fieldName":"field_1","placeholder":"absolutBank_name_placeholder","require":true,"showText":"absolutBank_name","type":"input"},{"fieldName":"field_2","placeholder":"absolutBank_no_placeholder","require":true,"showText":"absolutBank_no","type":"input"},{"fieldName":"field_3","placeholder":"absolutBank_detail_placeholder","require":false,"showText":"absolutBank_detail","type":"input"},{"fieldName":"field_4","placeholder":"absolutBank_tip_placeholder","require":false,"showText":"absolutBank_tip","type":"tip"}]
    */

   private String id;
   private String code;
   private String configJson;

   public String getId() {
      return id;
   }

   public void setId(String id) {
      this.id = id;
   }

   public String getCode() {
      return code;
   }

   public void setCode(String code) {
      this.code = code;
   }

   public String getConfigJson() {
      return configJson;
   }

   public void setConfigJson(String configJson) {
      this.configJson = configJson;
   }
}
