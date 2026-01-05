package com.bizzan.ui.home;

import com.bizzan.data.DataSource;

/**
 * Created by Administrator on 2018/2/24.
 */

public class EightPresenter implements MainContract.SixPresenter {
    private MainContract.SixView view;
    private DataSource dataRepository;

    public EightPresenter(DataSource dataRepository, MainContract.SixView view) {
        this.view = view;
        this.dataRepository = dataRepository;
        this.view.setPresenter(this);
    }

}
