package com.bizzan.ui.login;


import com.bizzan.base.Contract;
import com.bizzan.entity.Country;
import com.bizzan.entity.User;

import org.json.JSONObject;

import java.util.List;

/**
 * Created by Administrator on 2017/9/25.
 */

public interface LoginContract {
    interface View extends Contract.BaseView<Presenter> {

        void loginFail(Integer code, String toastMessage);

        void loginSuccess(User obj);

        void captchSuccess(JSONObject obj);

        void captchFail(Integer code, String toastMessage);

        void countrySuccess(List<Country> obj);

        void countryFail(Integer code, String toastMessage);
    }
        
    interface Presenter extends Contract.BasePresenter {
        //void login(String token,String username, String password, String challenge, String validate, String seccode);
        void login(String username, String password, String challenge, String validate, String seccode, String code, String country);

        void captch();

        void country();
    }
}
