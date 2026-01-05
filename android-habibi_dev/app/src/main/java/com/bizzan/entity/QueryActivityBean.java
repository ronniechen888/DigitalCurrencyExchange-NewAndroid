package com.bizzan.entity;

import java.io.Serializable;
import java.util.List;

public class QueryActivityBean implements Serializable {

    /**
     * content : [{"id":7,"status":1,"step":1,"progress":0,"startTime":"2021-11-30 00:00:00","endTime":"2021-12-10 00:00:00","type":2,"leveloneCount":0,"totalSupply":1.0E8,"tradedAmount":0,"freezeAmount":0,"price":2,"priceScale":2,"unit":"BTC","acceptUnit":"USDT","amountScale":2,"maxLimitAmout":0,"minLimitAmout":0,"holdLimit":999,"holdUnit":"ETH","limitTimes":0,"miningPeriod":0,"miningDays":0,"miningDaysprofit":null,"miningUnit":"","lockedUnit":"","lockedPeriod":0,"lockedDays":0,"releaseType":0,"releasePercent":0,"lockedFee":0,"releaseAmount":0,"releaseTimes":0,"miningInvite":0,"miningInvitelimit":0,"settings":"","title":"","titleEN":null,"detail":"","detailEN":null,"content":"<p><br><\/p>","contentEN":"","smallImageUrl":"","bannerImageUrl":"","noticeLink":"","activityLink":"","createTime":"2021-11-30 11:06:35"},{"id":6,"status":1,"step":1,"progress":0,"startTime":"2021-11-30 00:00:00","endTime":"2021-12-10 00:00:00","type":3,"leveloneCount":1,"totalSupply":1.0E7,"tradedAmount":0,"freezeAmount":0,"price":30,"priceScale":2,"unit":"USDT","acceptUnit":"BDZ","amountScale":2,"maxLimitAmout":5,"minLimitAmout":20,"holdLimit":99,"holdUnit":"BZD","limitTimes":0,"miningPeriod":0,"miningDays":0,"miningDaysprofit":null,"miningUnit":"","lockedUnit":"","lockedPeriod":0,"lockedDays":0,"releaseType":0,"releasePercent":0,"lockedFee":0,"releaseAmount":0,"releaseTimes":0,"miningInvite":0,"miningInvitelimit":0,"settings":"","title":"持仓瓜分","titleEN":null,"detail":"持仓瓜分！！！！！！！！","detailEN":null,"content":"<p><br><\/p>","contentEN":"","smallImageUrl":"","bannerImageUrl":"","noticeLink":"","activityLink":"","createTime":"2021-11-30 11:01:15"},{"id":5,"status":1,"step":1,"progress":0,"startTime":"2021-11-16 03:08:00","endTime":"2021-12-11 00:00:00","type":6,"leveloneCount":0,"totalSupply":1000000,"tradedAmount":10000,"freezeAmount":0,"price":99.9,"priceScale":2,"unit":"ETH","acceptUnit":"BTC","amountScale":2,"maxLimitAmout":100000,"minLimitAmout":10,"holdLimit":0,"holdUnit":"EOS","limitTimes":2,"miningPeriod":0,"miningDays":0,"miningDaysprofit":null,"miningUnit":"","lockedUnit":"USDT","lockedPeriod":0,"lockedDays":2,"releaseType":1,"releasePercent":8,"lockedFee":1000,"releaseAmount":1000,"releaseTimes":2,"miningInvite":10,"miningInvitelimit":1000,"settings":"111","title":"锁仓挖矿","titleEN":null,"detail":"锁仓挖矿11","detailEN":null,"content":"<p><br><\/p><p>11<\/p>","contentEN":"","smallImageUrl":"","bannerImageUrl":"","noticeLink":"11","activityLink":"11","createTime":"2021-11-16 04:30:03"},{"id":4,"status":1,"step":1,"progress":90,"startTime":"2021-11-16 03:08:00","endTime":"2021-11-16 20:00:00","type":4,"leveloneCount":1,"totalSupply":100000,"tradedAmount":90000,"freezeAmount":0,"price":1,"priceScale":2,"unit":"BZB","acceptUnit":"usdt","amountScale":2,"maxLimitAmout":1.0E7,"minLimitAmout":5000,"holdLimit":500,"holdUnit":"usdt","limitTimes":2,"miningPeriod":0,"miningDays":0,"miningDaysprofit":null,"miningUnit":"","lockedUnit":"","lockedPeriod":0,"lockedDays":0,"releaseType":0,"releasePercent":0,"lockedFee":0,"releaseAmount":0,"releaseTimes":0,"miningInvite":0,"miningInvitelimit":0,"settings":"11","title":"狗狗ieo","titleEN":null,"detail":"狗狗币发行","detailEN":null,"content":"<p>11<\/p>","contentEN":"","smallImageUrl":"","bannerImageUrl":"","noticeLink":"11","activityLink":"11","createTime":"2021-11-16 04:06:16"},{"id":3,"status":1,"step":1,"progress":1,"startTime":"2021-06-09 00:00:00","endTime":"2021-11-30 00:00:00","type":6,"leveloneCount":1,"totalSupply":1000000,"tradedAmount":115,"freezeAmount":0,"price":0.058,"priceScale":1,"unit":"usdt","acceptUnit":"usdt","amountScale":2,"maxLimitAmout":111,"minLimitAmout":1,"holdLimit":0,"holdUnit":"100","limitTimes":50,"miningPeriod":0,"miningDays":0,"miningDaysprofit":null,"miningUnit":"","lockedUnit":"USDT","lockedPeriod":0,"lockedDays":11,"releaseType":0,"releasePercent":0,"lockedFee":0,"releaseAmount":1,"releaseTimes":1,"miningInvite":1,"miningInvitelimit":1,"settings":"1111","title":"USDT锁仓挖矿活动","titleEN":null,"detail":"USDT锁仓活动进行中！","detailEN":null,"content":"<p>11111<\/p>","contentEN":"","smallImageUrl":"","bannerImageUrl":"","noticeLink":"111","activityLink":"1111","createTime":"2021-06-10 21:57:20"},{"id":2,"status":1,"step":1,"progress":11,"startTime":"2021-06-09 00:00:00","endTime":"2021-06-30 00:00:00","type":1,"leveloneCount":1,"totalSupply":100000,"tradedAmount":0,"freezeAmount":0,"price":1,"priceScale":2,"unit":"BTC","acceptUnit":"USDT","amountScale":2,"maxLimitAmout":0,"minLimitAmout":0,"holdLimit":0,"holdUnit":"","limitTimes":10,"miningPeriod":0,"miningDays":0,"miningDaysprofit":null,"miningUnit":"","lockedUnit":"","lockedPeriod":0,"lockedDays":0,"releaseType":0,"releasePercent":0,"lockedFee":0,"releaseAmount":0,"releaseTimes":0,"miningInvite":0,"miningInvitelimit":0,"settings":"","title":"限时抢购","titleEN":null,"detail":"限时抢购","detailEN":null,"content":"<p><br><\/p>","contentEN":"","smallImageUrl":"","bannerImageUrl":"","noticeLink":"","activityLink":"","createTime":"2021-05-29 15:22:15"},{"id":1,"status":1,"step":1,"progress":1200,"startTime":"2020-10-05 00:00:00","endTime":"2021-11-30 00:00:00","type":5,"leveloneCount":1,"totalSupply":1.0E8,"tradedAmount":45,"freezeAmount":0,"price":6,"priceScale":2,"unit":"台","acceptUnit":"USDT","amountScale":2,"maxLimitAmout":200,"minLimitAmout":1,"holdLimit":90,"holdUnit":"ETH","limitTimes":999,"miningPeriod":0,"miningDays":180,"miningDaysprofit":31,"miningUnit":"BTC","lockedUnit":"bzb","lockedPeriod":2,"lockedDays":3,"releaseType":0,"releasePercent":0,"lockedFee":200,"releaseAmount":0,"releaseTimes":1,"miningInvite":2,"miningInvitelimit":6,"settings":"","title":"BIZZAN合伙人云矿机(4A）1","titleEN":null,"detail":"本活动由BIZZAN（BIZZAN.PRO）独家举行","detailEN":null,"content":"<p><br><\/p><p><span style=\"font-size: medium; font-weight: bolder;\">关于【合伙人云矿机（3A<\/span><span style=\"font-size: medium; font-weight: bolder;\">）】<\/span><br><\/p><div><div>合伙人云矿机（3A）是BIZZAN本次推出的带邀请增加产能的云矿机，同时限量发售，每人限购一台。具体规格如下：<br><\/div><div><span style=\"color: rgb(0, 0, 0); font-family: 宋体; font-size: 16px; letter-spacing: normal;\">●&nbsp;<\/span>认购价格：5,000 BZB<\/div><div><span style=\"color: rgb(0, 0, 0); font-family: 宋体; font-size: 16px; letter-spacing: normal;\">●&nbsp;<\/span>挖矿时长：6个月（180天）<\/div><div><span style=\"color: rgb(0, 0, 0); font-family: 宋体; font-size: 16px; letter-spacing: normal;\">●&nbsp;<\/span>基础日产出：31 BZB/天<\/div><div><span style=\"color: rgb(0, 0, 0); font-family: 宋体; font-size: 16px; letter-spacing: normal;\">●&nbsp;<\/span>年化收益率：15% ~ 200%<\/div><div><span style=\"color: rgb(0, 0, 0); font-family: 宋体; font-size: 16px; letter-spacing: normal;\">●&nbsp;<\/span>发售数量：1000台<\/div><div><span style=\"color: rgb(0, 0, 0); font-family: 宋体; font-size: 16px; letter-spacing: normal;\">●&nbsp;<\/span>邀请增加产能：每邀请一人认购相同类型云矿机，日产能增加2%，上限100%<\/div><\/div><div><br><\/div><div><span style=\"font-weight: bolder;\"><font size=\"3\">关于合伙人云矿机<\/font><\/span><\/div><div><p>BIZZAN合伙人云矿机是由BIZZAN(BIZZAN.PRO)推出的BIZZAN平台币BZB矿机，该系列矿机以扩充平台级合伙人，提升BIZZAN综合实力为核心目标，并根据合伙人的贡献度给予相应的收益。BIZZAN合伙人云矿机分为6大类别，分别是：合伙人云矿机（矿霸）、合伙人云矿机（顶级）、合伙人云矿机（豪华）、合伙人云矿机（5A）、合伙人云矿机（4A）、合伙人云矿机（3A）。<br><\/p><p><br><\/p><\/div><div><p><span style=\"font-weight: bolder; font-size: medium;\">关于BIZZAN与BZB<\/span><br><\/p><div>BIZZAN(BIZZAN.PRO)数字资产交易平台以\u201c严选全球优质数字资产\u201d为核心理念，为用户过滤诸如\u201c资金盘\u201d、\u201c传销盘\u201d等伪区块链数字资产，仅为具有独立公链、拥有极大发展潜力、被大众认可的数字资产提供交易通道。平台币BZB是由BIZZAN发布的平台通证，是BIZZAN数字资产交易平台的唯一权益通证。持有BZB可享未来平台分红、空投等权益。<\/div><\/div><div><br><\/div><div><span style=\"font-weight: bolder;\"><font size=\"3\">关于认购与部署<\/font><\/span><\/div><div>认购合伙人云矿机后，平台将从您的账户扣除对应数量的BZB，并将由BIZZAN工作人员于次日部署，部署完成后，将于第三日开始产生收益。<br><\/div><div><br><\/div><div><span style=\"font-weight: bolder;\"><font size=\"3\">关于产出BZB发放<\/font><\/span><\/div><div>合伙人云矿机每日产出BZB，产出BZB每日发放到账。<\/div><div><br><\/div><div><span style=\"font-weight: bolder;\"><font size=\"3\">关于邀请增加产能<\/font><\/span><\/div><div>本次BIZZAN合伙人云矿机仅有合伙人云矿机（5A）、合伙人云矿机（4A）、合伙人云矿机（3A）三款矿机支持邀请增加产能，即邀请好友注册并认购矿机，邀请人即可获得2%的日产能提升。<\/div><div><br><\/div><div>注意：本活动最终解释权归BIZZAN(BIZZAN.PRO)官方所有<\/div><div><br><\/div><div><p style=\"padding-top: 0px; padding-bottom: 0px; text-align: justify; color: rgb(116, 119, 122); font-family: &quot;Helvetica Neue&quot;, Helvetica, &quot;PingFang SC&quot;, &quot;Hiragino Sans GB&quot;, &quot;Microsoft YaHei&quot;, &quot;\\\\5FAE软雅黑&quot;, Arial, sans-serif; letter-spacing: 1px;\"><span style=\"font-weight: bolder;\"><font size=\"3\">风险提示<\/font><font style=\"font-size: 14px;\">：<\/font><\/span><\/p><p style=\"padding-top: 0px; padding-bottom: 0px; text-align: justify; color: rgb(116, 119, 122); font-family: &quot;Helvetica Neue&quot;, Helvetica, &quot;PingFang SC&quot;, &quot;Hiragino Sans GB&quot;, &quot;Microsoft YaHei&quot;, &quot;\\\\5FAE软雅黑&quot;, Arial, sans-serif; font-size: 14px; letter-spacing: 1px;\">数字资产是创新的投资产品，价格波动较大，请您理性判断自己的投资能力，谨慎做出投资决策。<\/p><p style=\"padding-top: 0px; padding-bottom: 0px; text-align: justify; color: rgb(116, 119, 122); font-family: &quot;Helvetica Neue&quot;, Helvetica, &quot;PingFang SC&quot;, &quot;Hiragino Sans GB&quot;, &quot;Microsoft YaHei&quot;, &quot;\\\\5FAE软雅黑&quot;, Arial, sans-serif; font-size: 14px; letter-spacing: 1px;\"><br><\/p><p style=\"padding-top: 0px; padding-bottom: 0px; text-align: justify; color: rgb(116, 119, 122); font-family: &quot;Helvetica Neue&quot;, Helvetica, &quot;PingFang SC&quot;, &quot;Hiragino Sans GB&quot;, &quot;Microsoft YaHei&quot;, &quot;\\\\5FAE软雅黑&quot;, Arial, sans-serif; letter-spacing: 1px;\"><span style=\"font-weight: bolder;\"><font size=\"3\">BIZZAN GROUP<span style=\"font-size: 14px;\">：<\/span><\/font><\/span><\/p><p style=\"padding-top: 0px; padding-bottom: 0px; text-align: justify; color: rgb(116, 119, 122); font-family: &quot;Helvetica Neue&quot;, Helvetica, &quot;PingFang SC&quot;, &quot;Hiragino Sans GB&quot;, &quot;Microsoft YaHei&quot;, &quot;\\\\5FAE软雅黑&quot;, Arial, sans-serif; font-size: 14px; letter-spacing: 1px;\">微信：添加\u201cbizzan01\u201d为微信好友，进入微信社群<\/p><p style=\"padding-top: 0px; padding-bottom: 0px; text-align: justify; color: rgb(116, 119, 122); font-family: &quot;Helvetica Neue&quot;, Helvetica, &quot;PingFang SC&quot;, &quot;Hiragino Sans GB&quot;, &quot;Microsoft YaHei&quot;, &quot;\\\\5FAE软雅黑&quot;, Arial, sans-serif; font-size: 14px; letter-spacing: 1px;\">客户服务：service@bizzan.pro<\/p><p style=\"padding-top: 0px; padding-bottom: 0px; text-align: justify; color: rgb(116, 119, 122); font-family: &quot;Helvetica Neue&quot;, Helvetica, &quot;PingFang SC&quot;, &quot;Hiragino Sans GB&quot;, &quot;Microsoft YaHei&quot;, &quot;\\\\5FAE软雅黑&quot;, Arial, sans-serif; font-size: 14px; letter-spacing: 1px;\">技术支持：support@bizzan.pro<\/p><p style=\"padding-top: 0px; padding-bottom: 0px; text-align: justify; color: rgb(116, 119, 122); font-family: &quot;Helvetica Neue&quot;, Helvetica, &quot;PingFang SC&quot;, &quot;Hiragino Sans GB&quot;, &quot;Microsoft YaHei&quot;, &quot;\\\\5FAE软雅黑&quot;, Arial, sans-serif; font-size: 14px; letter-spacing: 1px;\">投诉建议：ceo@bizzan.pro<\/p><p style=\"padding-top: 0px; padding-bottom: 0px; text-align: justify; color: rgb(116, 119, 122); font-family: &quot;Helvetica Neue&quot;, Helvetica, &quot;PingFang SC&quot;, &quot;Hiragino Sans GB&quot;, &quot;Microsoft YaHei&quot;, &quot;\\\\5FAE软雅黑&quot;, Arial, sans-serif; font-size: 14px; letter-spacing: 1px;\"><br><\/p><p style=\"padding-top: 0px; padding-bottom: 0px; text-align: justify; color: rgb(116, 119, 122); font-family: &quot;Helvetica Neue&quot;, Helvetica, &quot;PingFang SC&quot;, &quot;Hiragino Sans GB&quot;, &quot;Microsoft YaHei&quot;, &quot;\\\\5FAE软雅黑&quot;, Arial, sans-serif; font-size: 14px; letter-spacing: 1px;\">感谢您对BIZZAN.PRO的支持，BIZZAN.PRO团队期待您的宝贵意见。<\/p><\/div>","contentEN":"","smallImageUrl":"https://bizzanex.oss-cn-hangzhou.aliyuncs.com/2021/02/25/bc11e28f-a5f2-43cc-9b84-c788ac42a92b.png","bannerImageUrl":"","noticeLink":"","activityLink":"","createTime":"2020-10-05 22:40:57"}]
     * last : true
     * totalPages : 1
     * totalElements : 7
     * sort : [{"direction":"DESC","property":"createTime","ignoreCase":false,"nullHandling":"NATIVE","ascending":false,"descending":true}]
     * first : true
     * numberOfElements : 7
     * size : 20
     * number : 0
     */

    private boolean last;
    private int totalPages;
    private int totalElements;
    private boolean first;
    private int numberOfElements;
    private int size;
    private int number;
    private List<ContentBean> content;

    public boolean isLast() {
        return last;
    }

    public void setLast(boolean last) {
        this.last = last;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public void setTotalPages(int totalPages) {
        this.totalPages = totalPages;
    }

    public int getTotalElements() {
        return totalElements;
    }

    public void setTotalElements(int totalElements) {
        this.totalElements = totalElements;
    }

    public boolean isFirst() {
        return first;
    }

    public void setFirst(boolean first) {
        this.first = first;
    }

    public int getNumberOfElements() {
        return numberOfElements;
    }

    public void setNumberOfElements(int numberOfElements) {
        this.numberOfElements = numberOfElements;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }

    public int getNumber() {
        return number;
    }

    public void setNumber(int number) {
        this.number = number;
    }

    public List<ContentBean> getContent() {
        return content;
    }

    public void setContent(List<ContentBean> content) {
        this.content = content;
    }

    public static class ContentBean implements Serializable{
        /**
         * id : 7
         * status : 1
         * step : 1
         * progress : 0
         * startTime : 2021-11-30 00:00:00
         * endTime : 2021-12-10 00:00:00
         * type : 2
         * leveloneCount : 0
         * totalSupply : 1.0E8
         * tradedAmount : 0.0
         * freezeAmount : 0.0
         * price : 2.0
         * priceScale : 2
         * unit : BTC
         * acceptUnit : USDT
         * amountScale : 2
         * maxLimitAmout : 0.0
         * minLimitAmout : 0.0
         * holdLimit : 999.0
         * holdUnit : ETH
         * limitTimes : 0
         * miningPeriod : 0
         * miningDays : 0
         * miningDaysprofit : null
         * miningUnit :
         * lockedUnit :
         * lockedPeriod : 0
         * lockedDays : 0
         * releaseType : 0
         * releasePercent : 0.0
         * lockedFee : 0.0
         * releaseAmount : 0.0
         * releaseTimes : 0.0
         * miningInvite : 0.0
         * miningInvitelimit : 0.0
         * settings :
         * title :
         * titleEN : null
         * detail :
         * detailEN : null
         * content : <p><br></p>
         * contentEN :
         * smallImageUrl :
         * bannerImageUrl :
         * noticeLink :
         * activityLink :
         * createTime : 2021-11-30 11:06:35
         */

        private int id;
        private int status;
        private int step;
        private int progress;
        private String startTime;
        private String endTime;
        private int type;
        private int leveloneCount;
        private String totalSupply;
        private String tradedAmount;
        private int freezeAmount;
        private double price;
        private int priceScale;
        private String unit;
        private String acceptUnit;
        private int amountScale;
        private double maxLimitAmout;
        private double minLimitAmout;
        private double holdLimit;
        private String holdUnit;
        private int limitTimes;
        private int miningPeriod;
        private int miningDays;
        private Object miningDaysprofit;
        private String miningUnit;
        private String lockedUnit;
        private int lockedPeriod;
        private int lockedDays;
        private int releaseType;
        private String releasePercent;
        private String lockedFee;
        private String releaseAmount;
        private String releaseTimes;
        private String miningInvite;
        private String miningInvitelimit;
        private String settings;
        private String title;
        private Object titleEN;
        private String detail;
        private Object detailEN;
        private String content;
        private String contentEN;
        private String smallImageUrl;
        private String bannerImageUrl;
        private String noticeLink;
        private String activityLink;
        private String createTime;

        public int getId() {
            return id;
        }

        public void setId(int id) {
            this.id = id;
        }

        public int getStatus() {
            return status;
        }

        public void setStatus(int status) {
            this.status = status;
        }

        public int getStep() {
            return step;
        }

        public void setStep(int step) {
            this.step = step;
        }

        public int getProgress() {
            return progress;
        }

        public void setProgress(int progress) {
            this.progress = progress;
        }

        public String getStartTime() {
            return startTime;
        }

        public void setStartTime(String startTime) {
            this.startTime = startTime;
        }

        public String getEndTime() {
            return endTime;
        }

        public void setEndTime(String endTime) {
            this.endTime = endTime;
        }

        public int getType() {
            return type;
        }

        public void setType(int type) {
            this.type = type;
        }

        public int getLeveloneCount() {
            return leveloneCount;
        }

        public void setLeveloneCount(int leveloneCount) {
            this.leveloneCount = leveloneCount;
        }

        public String getTotalSupply() {
            return totalSupply;
        }

        public void setTotalSupply(String totalSupply) {
            this.totalSupply = totalSupply;
        }

        public String getTradedAmount() {
            return tradedAmount;
        }

        public void setTradedAmount(String tradedAmount) {
            this.tradedAmount = tradedAmount;
        }

        public int getFreezeAmount() {
            return freezeAmount;
        }

        public void setFreezeAmount(int freezeAmount) {
            this.freezeAmount = freezeAmount;
        }

        public double getPrice() {
            return price;
        }

        public void setPrice(double price) {
            this.price = price;
        }

        public int getPriceScale() {
            return priceScale;
        }

        public void setPriceScale(int priceScale) {
            this.priceScale = priceScale;
        }

        public String getUnit() {
            return unit;
        }

        public void setUnit(String unit) {
            this.unit = unit;
        }

        public String getAcceptUnit() {
            return acceptUnit;
        }

        public void setAcceptUnit(String acceptUnit) {
            this.acceptUnit = acceptUnit;
        }

        public int getAmountScale() {
            return amountScale;
        }

        public void setAmountScale(int amountScale) {
            this.amountScale = amountScale;
        }

        public double getMaxLimitAmout() {
            return maxLimitAmout;
        }

        public void setMaxLimitAmout(double maxLimitAmout) {
            this.maxLimitAmout = maxLimitAmout;
        }

        public double getMinLimitAmout() {
            return minLimitAmout;
        }

        public void setMinLimitAmout(double minLimitAmout) {
            this.minLimitAmout = minLimitAmout;
        }

        public double getHoldLimit() {
            return holdLimit;
        }

        public void setHoldLimit(double holdLimit) {
            this.holdLimit = holdLimit;
        }

        public String getHoldUnit() {
            return holdUnit;
        }

        public void setHoldUnit(String holdUnit) {
            this.holdUnit = holdUnit;
        }

        public int getLimitTimes() {
            return limitTimes;
        }

        public void setLimitTimes(int limitTimes) {
            this.limitTimes = limitTimes;
        }

        public int getMiningPeriod() {
            return miningPeriod;
        }

        public void setMiningPeriod(int miningPeriod) {
            this.miningPeriod = miningPeriod;
        }

        public int getMiningDays() {
            return miningDays;
        }

        public void setMiningDays(int miningDays) {
            this.miningDays = miningDays;
        }

        public Object getMiningDaysprofit() {
            return miningDaysprofit;
        }

        public void setMiningDaysprofit(Object miningDaysprofit) {
            this.miningDaysprofit = miningDaysprofit;
        }

        public String getMiningUnit() {
            return miningUnit;
        }

        public void setMiningUnit(String miningUnit) {
            this.miningUnit = miningUnit;
        }

        public String getLockedUnit() {
            return lockedUnit;
        }

        public void setLockedUnit(String lockedUnit) {
            this.lockedUnit = lockedUnit;
        }

        public int getLockedPeriod() {
            return lockedPeriod;
        }

        public void setLockedPeriod(int lockedPeriod) {
            this.lockedPeriod = lockedPeriod;
        }

        public int getLockedDays() {
            return lockedDays;
        }

        public void setLockedDays(int lockedDays) {
            this.lockedDays = lockedDays;
        }

        public int getReleaseType() {
            return releaseType;
        }

        public void setReleaseType(int releaseType) {
            this.releaseType = releaseType;
        }

        public String getReleasePercent() {
            return releasePercent;
        }

        public void setReleasePercent(String releasePercent) {
            this.releasePercent = releasePercent;
        }

        public String getLockedFee() {
            return lockedFee;
        }

        public void setLockedFee(String lockedFee) {
            this.lockedFee = lockedFee;
        }

        public String getReleaseAmount() {
            return releaseAmount;
        }

        public void setReleaseAmount(String releaseAmount) {
            this.releaseAmount = releaseAmount;
        }

        public String getReleaseTimes() {
            return releaseTimes;
        }

        public void setReleaseTimes(String releaseTimes) {
            this.releaseTimes = releaseTimes;
        }

        public String getMiningInvite() {
            return miningInvite;
        }

        public void setMiningInvite(String miningInvite) {
            this.miningInvite = miningInvite;
        }

        public String getMiningInvitelimit() {
            return miningInvitelimit;
        }

        public void setMiningInvitelimit(String miningInvitelimit) {
            this.miningInvitelimit = miningInvitelimit;
        }

        public String getSettings() {
            return settings;
        }

        public void setSettings(String settings) {
            this.settings = settings;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public Object getTitleEN() {
            return titleEN;
        }

        public void setTitleEN(Object titleEN) {
            this.titleEN = titleEN;
        }

        public String getDetail() {
            return detail;
        }

        public void setDetail(String detail) {
            this.detail = detail;
        }

        public Object getDetailEN() {
            return detailEN;
        }

        public void setDetailEN(Object detailEN) {
            this.detailEN = detailEN;
        }

        public String getContent() {
            return content;
        }

        public void setContent(String content) {
            this.content = content;
        }

        public String getContentEN() {
            return contentEN;
        }

        public void setContentEN(String contentEN) {
            this.contentEN = contentEN;
        }

        public String getSmallImageUrl() {
            return smallImageUrl;
        }

        public void setSmallImageUrl(String smallImageUrl) {
            this.smallImageUrl = smallImageUrl;
        }

        public String getBannerImageUrl() {
            return bannerImageUrl;
        }

        public void setBannerImageUrl(String bannerImageUrl) {
            this.bannerImageUrl = bannerImageUrl;
        }

        public String getNoticeLink() {
            return noticeLink;
        }

        public void setNoticeLink(String noticeLink) {
            this.noticeLink = noticeLink;
        }

        public String getActivityLink() {
            return activityLink;
        }

        public void setActivityLink(String activityLink) {
            this.activityLink = activityLink;
        }

        public String getCreateTime() {
            return createTime;
        }

        public void setCreateTime(String createTime) {
            this.createTime = createTime;
        }
    }
}
