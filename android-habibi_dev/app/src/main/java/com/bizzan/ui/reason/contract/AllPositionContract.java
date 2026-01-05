package com.bizzan.ui.reason.contract;


import com.bizzan.base.Contract;
import com.bizzan.ui.reason.model.AllPositionsBean;
import com.bizzan.ui.reason.model.RegularBean;

import java.util.List;

/**
 * Created by Administrator on 2017/9/25.
 */

public interface AllPositionContract {
    interface View extends Contract.BaseView<Presenter> {

        void goingOrderListFail(Integer code, String toastMessage);

        void goingOrderListSuccess(List<AllPositionsBean> obj);
    }
        
    interface Presenter extends Contract.BasePresenter {
        void goingOrderList(String token, int pageNo, int pageSize);
    }
}
