package com.letfate.aidiviner.entity;

public class Special {
    public static String authSecret = "myTestJWTSecretKeyThatIsAtLeast32BytesLongForHMACSHA256Algorithm";
    public static class AttributeName {
        public static String user = "user";
        public static String trade = "trade";
    }
    public static class RedisSurvivalTime {
        public static int captcha = 30;
        public static int accessToken = 7;
    }
    public static int commonGroupId = 1;
    public static class CoreName {
        public static String openTool = "openTool";
        public static String yiPayId = "yiPayId";
        public static String yiPayMerchantPrivateKey = "yiPayMerchantPrivateKey";
        public static String yiPayNoticeUrlPrefix = "yiPayNoticeUrlPrefix";
        public static String yiPayReturnUrl = "yiPayReturnUrl";
        public static String yiPayPlatformPublicKey = "yiPayPlatformPublicKey";
        public static String alipayAppId = "alipayAppId";
        public static String alipayMerchantPrivateKey = "alipayMerchantPrivateKey";
        public static String alipayPublicKey = "alipayPublicKey";
        public static String alipayNotifyUrl = "alipayNotifyUrl";
        public static String alipayReturnUrl = "alipayReturnUrl";
    }
    public static final int moneyPointProportion = 10;
}