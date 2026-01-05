package com.bizzan.entity;

import com.bizzan.ui.kline.depth.Depth;

import java.util.ArrayList;

/**
 * Created by Administrator on 2018/6/4 0004.
 */

public class DepthResult {
    private DepthList ask;
    private DepthList bid;

    public DepthList getAsk() {
        return ask;
    }

    public DepthList getBid() {
        return bid;
    }

    public class DepthList {
        private double minAmount;
        private double highestPrice;
        private double lowestPrice;
        private double maxAmount;
        private String direction;
        private String symbol;
        private ArrayList<DepthListInfo> items;

        public String getSymbol() {
            return symbol;
        }

        public double getMinAmount() {
            return minAmount;
        }

        public double getHighestPrice() {
            return highestPrice;
        }

        public double getLowestPrice() {
            return lowestPrice;
        }

        public double getMaxAmount() {
            return maxAmount;
        }

        public ArrayList<DepthListInfo> getItems() {
            return items;
        }

        public String getDirection() {
            return direction;
        }
    }

    public class DepthListInfo implements Comparable<DepthListInfo>{
        private double price;
        private double amount;

        private int tradeType;
        private float x;
        private float y;

        public DepthListInfo() {
        }

        public DepthListInfo(double price, double amount, int tradeType) {
            this.price = price;
            this.amount = amount;
            this.tradeType = tradeType;
        }


        public double getPrice() {
            return price;
        }

        public double getAmount() {
            return amount;
        }


        public void setPrice(double price) {
            this.price = price;
        }

        public void setAmount(double amount) {
            this.amount = amount;
        }

        public int getTradeType() {
            return tradeType;
        }

        public void setTradeType(int tradeType) {
            this.tradeType = tradeType;
        }

        public float getX() {
            return x;
        }

        public void setX(float x) {
            this.x = x;
        }

        public float getY() {
            return y;
        }

        public void setY(float y) {
            this.y = y;
        }

        @Override
        public int compareTo(DepthListInfo depthListInfo) {
            double diff = this.getPrice() - depthListInfo.getPrice();
            if (diff > 0){
                return 1;
            }else if (diff < 0){
                return -1;
            }else {
                return 0;
            }
        }
    }
}
