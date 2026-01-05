package com.bizzan.adapter;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;

import com.bizzan.base.BaseFragment;
import com.bizzan.utils.LogUtil;

import java.util.List;

/**
 * Created by Administrator on 2018/1/30.
 */

public class PagerAdapter extends FragmentPagerAdapter {
    private List<BaseFragment> fragments;
    private List<String> tabls;

    public PagerAdapter(FragmentManager fm, List<BaseFragment> fragments, List<String> tabls) {
        super(fm, BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT);
        this.fragments = fragments;
        this.tabls = tabls;
    }

    public PagerAdapter(FragmentManager fm, List<BaseFragment> fragments) {
        super(fm, BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT);
        this.fragments = fragments;
    }

    @Override
    public Fragment getItem(int position) {
        return fragments.get(position);
    }

    @Override
    public int getCount() {
        return fragments.size();
    }

    @Override
    public CharSequence getPageTitle(int position) {
        if (tabls == null || tabls.size() == 0 || position >= tabls.size())
            return super.getPageTitle(position);
        return tabls.get(position);
    }
}