package com.bizzan.ui.reason.contract;


import com.bizzan.base.Contract;
import com.bizzan.ui.reason.model.RegularBean;

import java.util.List;

/**
 * Created by Administrator on 2017/9/25.
 */

public interface RegularContract {
    interface View extends Contract.BaseView<Presenter> {

        void activityListFail(Integer code, String toastMessage);

        void activityListSuccess(List<RegularBean> obj);
    }
        
    interface Presenter extends Contract.BasePresenter {
        void activityList(String token, int pageNo, int pageSize);
    }
}
