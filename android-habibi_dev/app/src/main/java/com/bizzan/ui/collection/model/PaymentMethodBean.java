package com.bizzan.ui.collection.model;

import java.io.Serializable;

public class PaymentMethodBean implements Serializable {


    /**
     * id : 1
     * memberId : 600800
     * type : 12
     * field_1 : 哈哈哈哈哈哈了呢xxxxx
     * field_2 : 1111122222000xxx
     * field_3 :
     * field_4 :
     * field_5 :
     * field_6 :
     * field_7 :
     * typeName : Banesco Panama
     * fieldType : {"field_1":"input","field_2":"input"}
     * color : #f0a70a
     */

    private String id;
    private String memberId;
    private String type;
    private String field_1;
    private String field_2;
    private String field_3;
    private String field_4;
    private String field_5;
    private String field_6;
    private String field_7;
    private String typeName;
    private FieldTypeBean fieldType;
    private String color;

    private boolean isSelect;

    public boolean isSelect() {
        return isSelect;
    }

    public void setSelect(boolean select) {
        isSelect = select;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getMemberId() {
        return memberId;
    }

    public void setMemberId(String memberId) {
        this.memberId = memberId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getField_1() {
        return field_1;
    }

    public void setField_1(String field_1) {
        this.field_1 = field_1;
    }

    public String getField_2() {
        return field_2;
    }

    public void setField_2(String field_2) {
        this.field_2 = field_2;
    }

    public String getField_3() {
        return field_3;
    }

    public void setField_3(String field_3) {
        this.field_3 = field_3;
    }

    public String getField_4() {
        return field_4;
    }

    public void setField_4(String field_4) {
        this.field_4 = field_4;
    }

    public String getField_5() {
        return field_5;
    }

    public void setField_5(String field_5) {
        this.field_5 = field_5;
    }

    public String getField_6() {
        return field_6;
    }

    public void setField_6(String field_6) {
        this.field_6 = field_6;
    }

    public String getField_7() {
        return field_7;
    }

    public void setField_7(String field_7) {
        this.field_7 = field_7;
    }

    public String getTypeName() {
        return typeName;
    }

    public void setTypeName(String typeName) {
        this.typeName = typeName;
    }

    public FieldTypeBean getFieldType() {
        return fieldType;
    }

    public void setFieldType(FieldTypeBean fieldType) {
        this.fieldType = fieldType;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    @Override
    public String toString() {
        return "PaymentMethodBean{" +
                "id=" + id +
                ", memberId=" + memberId +
                ", type=" + type +
                ", field_1='" + field_1 + '\'' +
                ", field_2='" + field_2 + '\'' +
                ", field_3='" + field_3 + '\'' +
                ", field_4='" + field_4 + '\'' +
                ", field_5='" + field_5 + '\'' +
                ", field_6='" + field_6 + '\'' +
                ", field_7='" + field_7 + '\'' +
                ", typeName='" + typeName + '\'' +
                ", fieldType=" + fieldType +
                ", color='" + color + '\'' +
                '}';
    }

    public class FieldTypeBean implements Serializable{
        /**
         * field_1 : input
         * field_2 : input
         */

        private String field_1;
        private String field_2;
        private String field_3;
        private String field_4;
        private String field_5;
        private String field_6;
        private String field_7;

        public String getField_3() {
            return field_3;
        }

        public void setField_3(String field_3) {
            this.field_3 = field_3;
        }

        public String getField_1() {
            return field_1;
        }

        public void setField_1(String field_1) {
            this.field_1 = field_1;
        }

        public String getField_2() {
            return field_2;
        }

        public void setField_2(String field_2) {
            this.field_2 = field_2;
        }

        public String getField_4() {
            return field_4;
        }

        public void setField_4(String field_4) {
            this.field_4 = field_4;
        }

        public String getField_5() {
            return field_5;
        }

        public void setField_5(String field_5) {
            this.field_5 = field_5;
        }

        public String getField_6() {
            return field_6;
        }

        public void setField_6(String field_6) {
            this.field_6 = field_6;
        }

        public String getField_7() {
            return field_7;
        }

        public void setField_7(String field_7) {
            this.field_7 = field_7;
        }

        @Override
        public String toString() {
            return "FieldTypeBean{" +
                    "field_1='" + field_1 + '\'' +
                    ", field_2='" + field_2 + '\'' +
                    ", field_3='" + field_3 + '\'' +
                    ", field_4='" + field_4 + '\'' +
                    ", field_5='" + field_5 + '\'' +
                    ", field_6='" + field_6 + '\'' +
                    ", field_7='" + field_7 + '\'' +
                    '}';
        }
    }
}
