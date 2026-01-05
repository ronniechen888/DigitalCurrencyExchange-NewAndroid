package com.bizzan.ui.setting;

import com.bizzan.base.Contract;
import com.bizzan.entity.SafeSetting;
import com.bizzan.entity.Vision;

/**
 * Created by Administrator on 2018/4/24 0024.
 */

public class SettingContact {

    interface View extends Contract.BaseView<SettingContact.Presenter> {

        void getNewVisionSuccess(Vision obj);

        void getNewVisionFail(Integer code, String toastMessage);

        void safeSettingSuccess(SafeSetting obj);

        void safeSettingFail(Integer code, String toastMessage);

        void uploadBase64PicSuccess(String obj);

        void uploadBase64PicFail(Integer code, String toastMessage);

        void avatarSuccess(String obj);

        void avatarFail(Integer code, String toastMessage);
    }

    interface Presenter extends Contract.BasePresenter {

        void getNewVision(String token);

        void safeSetting(String token);

        void uploadBase64Pic(String token, String s);

        void avatar(String token, String url);

    }
}
