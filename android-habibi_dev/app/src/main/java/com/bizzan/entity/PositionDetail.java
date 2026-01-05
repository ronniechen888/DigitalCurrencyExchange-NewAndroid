package com.bizzan.entity;

import java.util.List;
import java.util.Map;

/**
 * data: 2020/9/1.
 */
public class PositionDetail {

    private DatasBean data;
    private int code;
    private String message;
    private String totalPage;
    private String totalElement;


    public DatasBean getData() {
        return data;
    }

    public void setData(DatasBean data) {
        this.data = data;
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getTotalPage() {
        return totalPage;
    }

    public void setTotalPage(String totalPage) {
        this.totalPage = totalPage;
    }

    public String getTotalElement() {
        return totalElement;
    }

    public void setTotalElement(String totalElement) {
        this.totalElement = totalElement;
    }

    public static class DatasBean {
        private List<PositionsBean> positions;
//        private PriceMapBean priceMap;
        private Map<String, Double> priceMap;

        public Map<String, Double> getPriceMap() {
            return priceMap;
        }

        public void setPriceMap(Map<String, Double> priceMap) {
            this.priceMap = priceMap;
        }

        public List<PositionsBean> getPositions() {
            return positions;
        }

        public void setPositions(List<PositionsBean> positions) {
            this.positions = positions;
        }

        public static class PositionsBean {
            private String id;
            private String direction;
            private int leverage;
            private double price;
            private double forcePrice;
            private double principalAmount;
            private String frozenPrincipalAmount;
            private int frozenPosition;
            private int position;
            private int pattern;
            private double shareNumber;
            private double profit;
            private String memberId;
            private int contractId;
            private String minPrice;
            private String maxPrice;
            private String symbol;
            private double initPrincipalAmount;

            @Override
            public String toString() {
                return "PositionsBean{" +
                        "id='" + id + '\'' +
                        ", direction='" + direction + '\'' +
                        ", leverage=" + leverage +
                        ", price=" + price +
                        ", forcePrice=" + forcePrice +
                        ", principalAmount=" + principalAmount +
                        ", frozenPrincipalAmount=" + frozenPrincipalAmount +
                        ", frozenPosition=" + frozenPosition +
                        ", position=" + position +
                        ", pattern=" + pattern +
                        ", shareNumber=" + shareNumber +
                        ", profit=" + profit +
                        ", memberId='" + memberId + '\'' +
                        ", contractId=" + contractId +
                        ", minPrice='" + minPrice + '\'' +
                        ", maxPrice='" + maxPrice + '\'' +
                        ", symbol='" + symbol + '\'' +
                        ", initPrincipalAmount=" + initPrincipalAmount +
                        '}';
            }

            public String getId() {
                return id;
            }

            public void setId(String id) {
                this.id = id;
            }

            public String getDirection() {
                return direction;
            }

            public void setDirection(String direction) {
                this.direction = direction;
            }

            public int getLeverage() {
                return leverage;
            }

            public void setLeverage(int leverage) {
                this.leverage = leverage;
            }

            public double getPrice() {
                return price;
            }

            public void setPrice(double price) {
                this.price = price;
            }

            public double getForcePrice() {
                return forcePrice;
            }

            public void setForcePrice(double forcePrice) {
                this.forcePrice = forcePrice;
            }

            public double getPrincipalAmount() {
                return principalAmount;
            }

            public void setPrincipalAmount(double principalAmount) {
                this.principalAmount = principalAmount;
            }

            public String getFrozenPrincipalAmount() {
                return frozenPrincipalAmount;
            }

            public void setFrozenPrincipalAmount(String frozenPrincipalAmount) {
                this.frozenPrincipalAmount = frozenPrincipalAmount;
            }

            public int getFrozenPosition() {
                return frozenPosition;
            }

            public void setFrozenPosition(int frozenPosition) {
                this.frozenPosition = frozenPosition;
            }

            public int getPosition() {
                return position;
            }

            public void setPosition(int position) {
                this.position = position;
            }

            public int getPattern() {
                return pattern;
            }

            public void setPattern(int pattern) {
                this.pattern = pattern;
            }

            public double getShareNumber() {
                return shareNumber;
            }

            public void setShareNumber(double shareNumber) {
                this.shareNumber = shareNumber;
            }

            public double getProfit() {
                return profit;
            }

            public void setProfit(double profit) {
                this.profit = profit;
            }

            public String getMemberId() {
                return memberId;
            }

            public void setMemberId(String memberId) {
                this.memberId = memberId;
            }

            public int getContractId() {
                return contractId;
            }

            public void setContractId(int contractId) {
                this.contractId = contractId;
            }

            public String getMinPrice() {
                return minPrice;
            }

            public void setMinPrice(String minPrice) {
                this.minPrice = minPrice;
            }

            public String getMaxPrice() {
                return maxPrice;
            }

            public void setMaxPrice(String maxPrice) {
                this.maxPrice = maxPrice;
            }

            public String getSymbol() {
                return symbol;
            }

            public void setSymbol(String symbol) {
                this.symbol = symbol;
            }

            public double getInitPrincipalAmount() {
                return initPrincipalAmount;
            }

            public void setInitPrincipalAmount(double initPrincipalAmount) {
                this.initPrincipalAmount = initPrincipalAmount;
            }
        }
    }
}
