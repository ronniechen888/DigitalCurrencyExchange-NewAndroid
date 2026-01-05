package com.bizzan.entity;


import java.math.BigDecimal;

public class PromotionMyReward {
/**
 *      "id": 17,
 * 		"btcReward": 0.0,
 * 		"estimatedReward": 0.0,
 * 		"ethReward": 0.0,
 * 		"extraReward": 0.0,
 * 		"isRobot": 1,
 * 		"levelOne": 0,
 * 		"levelTwo": 0,
 * 		"memberId": 18,
 * 		"otherReward": null,
 * 		"stasticDate": "2025-11-30 13:02:20",
 * 		"usdtReward": 0.0,
 * 		"userIdentify": "4354178628"
 */
    // 返佣总额（BTC）
    private BigDecimal btcReward;

    //折合返佣总额（估算折合USDT，用户总额排名比较）
    private BigDecimal estimatedReward;

    //返佣总额（BTC）
    private BigDecimal ethReward;
    // 额外奖励（折合USDT）
    private BigDecimal extraReward;

    //邀请一级好友数量
    private int levelOne;

    //邀请二级好友数量
    private int levelTwo;

    // 其他返佣（json格式{"LTC":123, "EOS":22.3})
    private String otherReward;

    //统计日期
    private String stasticDate;

    // 返佣总额（USDT）
    private BigDecimal usdtReward;

    // 用户账户标识，手机或邮箱
    private String userIdentify;

    public BigDecimal getBtcReward() {
        return btcReward;
    }

    public void setBtcReward(BigDecimal btcReward) {
        this.btcReward = btcReward;
    }

    public BigDecimal getEstimatedReward() {
        return estimatedReward;
    }

    public void setEstimatedReward(BigDecimal estimatedReward) {
        this.estimatedReward = estimatedReward;
    }

    public BigDecimal getEthReward() {
        return ethReward;
    }

    public void setEthReward(BigDecimal ethReward) {
        this.ethReward = ethReward;
    }

    public BigDecimal getExtraReward() {
        return extraReward;
    }

    public void setExtraReward(BigDecimal extraReward) {
        this.extraReward = extraReward;
    }

    public int getLevelOne() {
        return levelOne;
    }

    public void setLevelOne(int levelOne) {
        this.levelOne = levelOne;
    }

    public int getLevelTwo() {
        return levelTwo;
    }

    public void setLevelTwo(int levelTwo) {
        this.levelTwo = levelTwo;
    }

    public String getOtherReward() {
        return otherReward;
    }

    public void setOtherReward(String otherReward) {
        this.otherReward = otherReward;
    }

    public String getStasticDate() {
        return stasticDate;
    }

    public void setStasticDate(String stasticDate) {
        this.stasticDate = stasticDate;
    }

    public BigDecimal getUsdtReward() {
        return usdtReward;
    }

    public void setUsdtReward(BigDecimal usdtReward) {
        this.usdtReward = usdtReward;
    }

    public String getUserIdentify() {
        return userIdentify;
    }

    public void setUserIdentify(String userIdentify) {
        this.userIdentify = userIdentify;
    }
}
