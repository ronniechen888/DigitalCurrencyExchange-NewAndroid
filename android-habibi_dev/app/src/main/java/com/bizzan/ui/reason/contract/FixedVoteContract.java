package com.bizzan.ui.reason.contract;


import com.bizzan.base.Contract;
import com.bizzan.ui.reason.model.FixedVoteBean;
import com.bizzan.ui.reason.model.RegularBean;

import java.util.List;

/**
 * Created by Administrator on 2017/9/25.
 */

public interface FixedVoteContract {
    interface View extends Contract.BaseView<Presenter> {

        void FixedVoteListFail(Integer code, String toastMessage);
        void FixedVoteListSuccess(List<FixedVoteBean> obj);
    }
        
    interface Presenter extends Contract.BasePresenter {
        void FixedVoteList(String token, int pageNo, int pageSize);
    }
}
