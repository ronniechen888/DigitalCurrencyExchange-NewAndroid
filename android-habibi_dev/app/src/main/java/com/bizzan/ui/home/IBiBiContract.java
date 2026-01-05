package com.bizzan.ui.home;

import com.bizzan.entity.CurrentEntrust;
import com.bizzan.entity.Detail;
import com.bizzan.entity.Exchange;
import com.bizzan.entity.SixInfo;
import com.bizzan.entity.modifyleverage;
import com.bizzan.entity.switchpattern;

import java.util.List;

/**
 * author: wuzongjie
 * time  : 2018/4/17 0017 19:12
 * desc  :
 */

public interface IBiBiContract {
    interface View {

        void errorMes(int e, String meg);

        /**
         * 盘口信息
         *
         * @param ask 买
         * @param bid 卖
         */
        void getSuccess(List<Exchange> ask, List<Exchange> bid);

        /**
         * 当前委托
         */
        void getDataLoaded(CurrentEntrust entrusts);

        /**
         * 历史委托
         */
//        void getHistorySuccess(List<EntrustHistory> success);

        /**
         * 提交委托成功(买入或者卖出成功)
         */
        void getDataLoad(int code, String message);

        /**
         * 取消委托
         */
        void getCancelSuccess(String success);


        void getAccuracy(int one, int two, SixInfo info);

        void showDialog();

        void hideDialog();

        void getCancelFail();

        void getswitch(switchpattern switchpattern);
        void getdetail(Detail detail);
        void GetModifyLeverage(modifyleverage modifyleverage);
    }

    interface Presenter {
        /**
         * 获取盘口的信息
         */
        void getExchangeBiBi(String symbol);

        /**
         * 获取当前的委托
         */
        void  getCurrentOrderBiBi(String token, int getCurrentOrder,int pageNo, int pageSize);

        /**
         * 获取历史委托
         */
//        void getOrderHistory(String token, int pageNo, int pageSize, String symbol, String type, String direction, String startTime, String endTime);

        /**
         * 提交委托  开仓
         */
        void getAddOrderBiBi(String token, String type, String direction, String contractCoinId, String triggerPrice, String entrustPrice, String leverage, String volume);

        /**
         * 提交委托  开仓
         */
        void getcloseOrderBiBi(String token, String type, String direction, String contractCoinId, String triggerPrice, String entrustPrice, String leverage, String volume);


        /**
         * 取消委托  合约
         */
        void getCancelEntrustBiBi(String token, String entrustId);


        /**
         * 获取精确度
         */
        void getSymbolInfoBiBi(String symbol);

        /**
         * 修改全仓逐仓模式
         */
        void getSwitchPatternBiBi(String contractCoinId, String targetPattern);


        void getDetailBiBi(String contractCoinId, String token);

        void getModifyLeverageBiBi(String contractCoinId, String leverage, String direction);
    }
}
