package com.bizzan.ui.reason.contract;


import com.bizzan.base.Contract;
import com.bizzan.ui.reason.model.AllPositionsBean;
import com.bizzan.ui.reason.model.EarnAssetsBean;

import java.util.List;

/**
 * Created by Administrator on 2017/9/25.
 */

public interface EarnContract {
    interface View extends Contract.BaseView<Presenter> {

        void assetsTotaltFail(Integer code, String toastMessage);

        void assetsTotalSuccess(EarnAssetsBean obj);
    }
        
    interface Presenter extends Contract.BasePresenter {
        void assetsTotal(String token);
    }
}
