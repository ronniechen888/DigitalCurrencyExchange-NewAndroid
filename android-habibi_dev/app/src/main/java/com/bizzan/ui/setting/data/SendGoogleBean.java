package com.bizzan.ui.setting.data;

import java.io.Serializable;

public class SendGoogleBean implements Serializable {

    /**
     * link : otpauth://totp/3703@bizzan.com?secret=ARPN733TK63GGNKK
     * secret : ARPN733TK63GGNKK
     */

    //连接（生成二维码）
    private String link;

    //秘钥
    private String secret;

    public String getLink() {
        return link;
    }

    public void setLink(String link) {
        this.link = link;
    }

    public String getSecret() {
        return secret;
    }

    public void setSecret(String secret) {
        this.secret = secret;
    }
}
