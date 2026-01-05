package com.bizzan.ui.contract;

import java.io.Serializable;

public class CangWeiBean implements Serializable {


    private String direction;
    private String openPrice;

    public String getDirection() {
        return direction;
    }

    public void setDirection(String direction) {
        this.direction = direction;
    }

    public String getOpenPrice() {
        return openPrice;
    }

    public void setOpenPrice(String openPrice) {
        this.openPrice = openPrice;
    }
}
