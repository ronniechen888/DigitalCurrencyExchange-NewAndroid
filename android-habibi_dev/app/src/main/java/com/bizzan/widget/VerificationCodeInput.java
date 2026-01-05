package com.bizzan.widget;

import android.app.Activity;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextWatcher;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import com.bizzan.R;
import com.bizzan.utils.WonderfulDpPxUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 自定义输入框
 * @author Luotm
 * @date 2020-09-12
 */
public class VerificationCodeInput extends LinearLayout implements TextWatcher, View.OnKeyListener{

    private static final String TAG = "VerificationCodeEdit";
    private int maxLength =6;
    private int boxWidth = 60;
    private int boxHeight = 60;
    private int marginStart = 30;
    private int marginEnd = 30;
    private int childHPadding = 14;
    private int childVPadding = 14;
    private String inputType = "";
    private Drawable etBgFocus = null;
    private Drawable etBgNormal = null;
    private Listener listener;
    private boolean focus = false;
    private boolean showHint=false;
    private List<EditText> mEditTextList = new ArrayList<>();
    private int currentPosition = 0;
    private int textColor= Color.BLACK;
    private int textHintColor= Color.BLACK;
    private int textSize=30;
    private Drawable etBgError = null;
    private Drawable etBgSuccess = null;
    private int textErrorColor= Color.RED;
    private int textSuccessColor= Color.BLUE;
    private Typeface heeboLight;


    public VerificationCodeInput(Context context, AttributeSet attrs) {
        super(context, attrs);
        TypedArray typedArray = context.obtainStyledAttributes(attrs, R.styleable.vericationCodeInput);
        maxLength = typedArray.getInt(R.styleable.vericationCodeInput_max_length, 6);
        childHPadding = typedArray.getDimensionPixelSize(R.styleable.vericationCodeInput_child_h_padding, 0);
        childVPadding = typedArray.getDimensionPixelSize(R.styleable.vericationCodeInput_child_v_padding, 0);
        marginStart = typedArray.getDimensionPixelSize(R.styleable.vericationCodeInput_child_h_margin_start, 30);
        marginEnd = typedArray.getDimensionPixelSize(R.styleable.vericationCodeInput_child_h_margin_end, 30);
        etBgFocus =  typedArray.getDrawable(R.styleable.vericationCodeInput_et_bg_focus);
        etBgNormal = typedArray.getDrawable(R.styleable.vericationCodeInput_et_bg_normal);
        inputType = typedArray.getString(R.styleable.vericationCodeInput_et_inputType);
        boxWidth = typedArray.getDimensionPixelSize(R.styleable.vericationCodeInput_child_width, boxWidth);
        boxHeight = typedArray.getDimensionPixelSize(R.styleable.vericationCodeInput_child_height, boxHeight);
        textColor  = typedArray.getColor(R.styleable.vericationCodeInput_text_color, Color.BLACK);
        textHintColor  = typedArray.getColor(R.styleable.vericationCodeInput_text_hint_color, Color.BLACK);
        textSize = typedArray.getInteger(R.styleable.vericationCodeInput_text_size,30);
        etBgError =  typedArray.getDrawable(R.styleable.vericationCodeInput_et_bg_error);
        etBgSuccess = typedArray.getDrawable(R.styleable.vericationCodeInput_et_bg_success);
        textErrorColor = typedArray.getColor(R.styleable.vericationCodeInput_text_error_color, Color.RED);
        textSuccessColor = typedArray.getColor(R.styleable.vericationCodeInput_text_success_color, Color.BLUE);
        showHint = typedArray.getBoolean(R.styleable.vericationCodeInput_text_show_hint,true);
        heeboLight = Typeface.createFromAsset(context.getAssets(), "font/heebo_light.ttf");
        int screenWidth = WonderfulDpPxUtils.getWindowWidth(context);
        if (screenWidth>0&&maxLength>4){
            boxWidth = (screenWidth-(marginStart+marginEnd+maxLength*childHPadding))/maxLength;
        }
        initViews();
    }


    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
    }

    private void initViews() {
        for (int i = 0; i < maxLength; i++) {
            EditText editText = new EditText(getContext());
            LayoutParams layoutParams = new LayoutParams(boxWidth, boxHeight);
            layoutParams.bottomMargin = childVPadding;
            layoutParams.topMargin = childVPadding;
//            layoutParams.leftMargin = childHPadding;
            layoutParams.rightMargin = childHPadding;
            layoutParams.gravity = Gravity.CENTER_VERTICAL;

            editText.setOnKeyListener(this);
            if(i == 0){
                setBg(editText, true);
                editText.setFocusable(true);
                editText.setFocusableInTouchMode(true);
                //请求获得焦点
                editText.requestFocus();
            }
            else{
                setBg(editText, false);
            }
            editText.setLayoutParams(layoutParams);
            editText.setGravity(Gravity.CENTER);
            editText.setInputType(EditorInfo.TYPE_CLASS_NUMBER);
            editText.setFilters(new InputFilter[]{new InputFilter.LengthFilter(1)});
            editText.setId(i);
            editText.setEms(1);
            editText.addTextChangedListener(this);
            editText.setTextColor(textColor);
//            editText.setHint(showHint?"0":"");
            editText.setHint("");
            editText.setHintTextColor(textHintColor);
            editText.setTextSize(TypedValue.COMPLEX_UNIT_SP,textSize);
//            editText.setTypeface(showHint? heeboLight :rubikRegular);
            editText.setTypeface(heeboLight);
            addView(editText,i);
            mEditTextList.add(editText);
        }
    }

    private void backFocus() {
        int count = getChildCount();
        EditText editText ;
        for (int i = count-1; i>= 0; i--) {
            editText = (EditText) getChildAt(i);
            if (editText.getText().length() == 1) {
                editText.requestFocus();
                setBg(mEditTextList.get(i),true);
                //setBg(mEditTextList.get(i-1),true);
                editText.setSelection(1);
                return;
            }
        }
    }

    private void focus() {
        int count = getChildCount();
        EditText editText ;
        for (int i = 0; i< count; i++) {
            editText = (EditText) getChildAt(i);
            if (editText.getText().length() < 1) {
                editText.requestFocus();
                return;
            }
        }
    }

    private void setBg(EditText editText, boolean focus) {
        if (etBgNormal != null && !focus) {
            editText.setBackground(etBgNormal);
        } else if (etBgFocus != null && focus) {
            editText.setBackground(etBgFocus);
        }
        editText.setTextColor(textColor);
    }

    private void setBg(){
        int count = getChildCount();
        EditText editText ;
        for(int i = 0; i< count; i++){
            editText = (EditText) getChildAt(i);
            if (etBgNormal != null && !focus) {
                editText.setBackground(etBgNormal);
            } else if (etBgFocus != null && focus) {
                editText.setBackground(etBgFocus);
            }
        }
    }

    private void checkAndCommit() {
        StringBuilder stringBuilder = new StringBuilder();
        boolean full = true;
        for (int i = 0 ;i < maxLength; i++){
            EditText editText = (EditText) getChildAt(i);
            String content = editText.getText().toString();
            if ( content.length() == 0) {
                full = false;
                break;
            } else {
                stringBuilder.append(content);
            }
        }
        if (full){
            if (listener != null) {
                listener.onComplete(stringBuilder.toString());
//                setEnabled(false);
            }
        }
    }

    @Override
    public void setEnabled(boolean enabled) {
        int childCount = getChildCount();
        for (int i = 0; i < childCount; i++) {
            View child = getChildAt(i);
            child.setEnabled(enabled);
        }
    }

    public void setOnCompleteListener(Listener listener){
        this.listener = listener;
    }

    @Override

    public LayoutParams generateLayoutParams(AttributeSet attrs) {
        return new LayoutParams(getContext(), attrs);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        int count = getChildCount();

        for (int i = 0; i < count; i++) {
            View child = getChildAt(i);
            this.measureChild(child, widthMeasureSpec, heightMeasureSpec);
        }
        if (count > 0) {
            View child = getChildAt(0);
            int cHeight = child.getMeasuredHeight();
            int cWidth = child.getMeasuredWidth();
            int maxH = cHeight + 2 * childVPadding;
            int maxW = (cWidth + childHPadding) * maxLength + childHPadding;
            setMeasuredDimension(resolveSize(maxW, widthMeasureSpec),
                    resolveSize(maxH, heightMeasureSpec));
        }

    }

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        int childCount = getChildCount();

        for (int i = 0; i < childCount; i++) {
            View child = getChildAt(i);

            child.setVisibility(View.VISIBLE);
            int cWidth = child.getMeasuredWidth();
            int cHeight = child.getMeasuredHeight();
            int cl =  (i) * (cWidth + childHPadding);
            int cr = cl + cWidth;
            int ct = childVPadding;
            int cb = ct + cHeight;
            child.layout(cl, ct, cr, cb);
        }


    }

    @Override
    public void beforeTextChanged(CharSequence s, int start, int count, int after) {

    }

    @Override
    public void onTextChanged(CharSequence s, int start, int before, int count) {
//        mEditTextList.get(currentPosition).setTypeface(s.length() == 0? heeboLight :rubikRegular);
        mEditTextList.get(currentPosition).setTypeface(heeboLight);
        if (start == 0 && count >= 1 && currentPosition != mEditTextList.size() - 1) {
            currentPosition++;
            mEditTextList.get(currentPosition).requestFocus();
            setBg(mEditTextList.get(currentPosition),true);
            setBg(mEditTextList.get(currentPosition-1),false);
        }
    }

    @Override
    public void afterTextChanged(Editable s) {
        if (s.length() == 0) {
//            mEditTextList.get(currentPosition).setTypeface(rubikLight);
            if (listener != null) {
                listener.onUndone();
            }
        } else {
//            mEditTextList.get(currentPosition).setTypeface(rubikRegular);
            focus();
            checkAndCommit();
        }
    }

    @Override
    public boolean onKey(View view, int keyCode, KeyEvent event) {
        EditText editText = (EditText) view;
        if (keyCode == KeyEvent.KEYCODE_DEL && editText.getText().length() == 0) {
            int action = event.getAction();
            if (currentPosition != 0 && action == KeyEvent.ACTION_DOWN) {
                currentPosition--;
                mEditTextList.get(currentPosition).requestFocus();
                setBg(mEditTextList.get(currentPosition),true);
                setBg(mEditTextList.get(currentPosition+1),false);
                mEditTextList.get(currentPosition).setText("");
            }
        }
        return false;
    }


    /**
     * 错误显示
     */
    public void setErrorResult(){
        for (EditText edit:mEditTextList){
            edit.setBackground(etBgError);
            edit.setTextColor(textErrorColor);
            edit.setClickable(true);
            edit.setEnabled(true);
        }
    }


    /**
     * 成功显示
     */
    public void setSuccessResult(){
        for (EditText edit:mEditTextList){
            edit.setBackground(etBgSuccess);
            edit.setTextColor(textSuccessColor);
            edit.setEnabled(false);
        }
    }

    /**
     * 设置背景颜色
     */
    public void setDefBg(){
        int count = getChildCount();
        EditText editText ;
        for(int i = 0; i< count; i++){
            editText = (EditText) getChildAt(i);
            if (etBgNormal != null ) {
                editText.setBackground(etBgNormal);
            }
        }
    }

    /**
     * 重置输入框字体颜色
     */
    public void resetEditHint(){
        int count = getChildCount();
        EditText editText ;
        for(int i = 0; i< count; i++){
            editText = (EditText) getChildAt(i);
            editText.setTextColor(textColor);
            editText.setText("");
            editText.setHint("");
            editText.setHintTextColor(textHintColor);
            editText.setTextSize(TypedValue.COMPLEX_UNIT_SP,textSize);
//            editText.setTypeface(this.showHint? heeboLight :rubikRegular);
            editText.setTypeface(heeboLight);
        }
    }

    /**
     * 设置显示值
     * @param verificationCode
     */
    public void setTextVerification(String verificationCode){
        for (int i=0;i<maxLength;i++){
            EditText editText = (EditText) getChildAt(i);
            char charAtS = verificationCode.charAt(i);
            editText.setText(String.valueOf(charAtS));
            if (etBgNormal != null ) {
                editText.setBackground(etBgNormal);
                editText.setSelection(1);
            }
        }
    }

    /**
     * 自动关闭软键盘
     * @param activity
     */
    public static void closeKeybord(Activity activity) {
        InputMethodManager imm =  (InputMethodManager)activity.getSystemService(Context.INPUT_METHOD_SERVICE);
        if(imm != null) {
            imm.hideSoftInputFromWindow(activity.getWindow().getDecorView().getWindowToken(), 0);
        }
    }

    public interface Listener {
        void onComplete(String content);
        void onUndone();
    }

}
