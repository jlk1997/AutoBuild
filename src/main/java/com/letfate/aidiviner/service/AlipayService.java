package com.letfate.aidiviner.service;

import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.internal.util.AlipaySignature;
import com.alipay.api.request.AlipayTradeAppPayRequest;
import com.alipay.api.request.AlipayFundTransUniTransferRequest;
import com.alipay.api.response.AlipayFundTransUniTransferResponse;
import com.letfate.aidiviner.entity.Special;
import com.letfate.aidiviner.entity.database.*;
import com.letfate.aidiviner.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Map;

import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

@Service
public class AlipayService {
    @Autowired
    private UtilService util;

    @Autowired
    private RechargeMapper rechargeMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ActivityParticipationMapper activityParticipationMapper;

    @Autowired
    private ClanActivityMapper clanActivityMapper;

    @Autowired
    private ClanRevenueRecordMapper clanRevenueRecordMapper;


    public String createOrder(int point, BigDecimal money) throws AlipayApiException {
        // 1. Get user ID
        int userId = util.getUserId();

        // 2. Fetch Alipay configuration from database
        System.out.println("=== [AlipayService] Generating App Pay Order String (Certificate Mode) ===");
        String appId = util.getCoreContent(Special.CoreName.alipayAppId);
        String privateKey = util.getCoreContent(Special.CoreName.alipayMerchantPrivateKey);
        String notifyUrl = util.getCoreContent(Special.CoreName.alipayNotifyUrl);
        
        String appCertPath = util.getCoreContent("alipayAppCertPath");
        String alipayCertPath = util.getCoreContent("alipayAlipayCertPath");
        String alipayRootCertPath = util.getCoreContent("alipayRootCertPath");

        if (appId == null || privateKey == null || notifyUrl == null || appCertPath == null || alipayCertPath == null || alipayRootCertPath == null) {
            System.err.println("[AlipayService-Error] Alipay certificate configuration is missing for App Pay.");
            throw new AlipayApiException("支付宝证书配置不完整，请检查数据库core表。");
        }

        // 3. Generate a unique trade ID for our system
        String tradeId = userId + RandomUtil.randomString(4) + Instant.now().getEpochSecond();

        // 4. Money is now passed directly from controller

        // 5. Create and save a Recharge entity
        Recharge recharge = new Recharge();
        recharge.setId(tradeId);
        recharge.setPoint(point);
        recharge.setMoney(money);
        recharge.setUrl("");
        recharge.setUserId(userId);
        rechargeMapper.insert(recharge);

        // 6. Initialize AlipayClient using Certificate Mode
        AlipayClient alipayClient;
        try {
            com.alipay.api.CertAlipayRequest certAlipayRequest = new com.alipay.api.CertAlipayRequest();
            certAlipayRequest.setServerUrl("https://openapi.alipay.com/gateway.do");
            certAlipayRequest.setAppId(appId);
            certAlipayRequest.setPrivateKey(privateKey);
            certAlipayRequest.setFormat("json");
            certAlipayRequest.setCharset("UTF-8");
            certAlipayRequest.setSignType("RSA2");
            certAlipayRequest.setCertPath(appCertPath);
            certAlipayRequest.setAlipayPublicCertPath(alipayCertPath);
            certAlipayRequest.setRootCertPath(alipayRootCertPath);
            alipayClient = new DefaultAlipayClient(certAlipayRequest);
        } catch (AlipayApiException e) {
            throw new AlipayApiException("创建支付宝客户端失败", e);
        }

        // 7. Create the request object for App Pay
        AlipayTradeAppPayRequest alipayRequest = new AlipayTradeAppPayRequest();
        alipayRequest.setNotifyUrl(notifyUrl);

        // 8. Set biz content for App Payment
        String subject = "充值" + point + "点数";
        alipayRequest.setBizContent("{" +
                "\"out_trade_no\":\"" + tradeId + "\"," +
                "\"total_amount\":\"" + money.toPlainString() + "\"," +
                "\"subject\":\"" + subject + "\"," +
                "\"product_code\":\"QUICK_MSECURITY_PAY\"" + // APP支付固定产品码
                "}");

        // 9. Use sdkExecute on a certificate-based client.
        // This performs a local signing operation using certificate info and returns the order string.
        // It DOES NOT send an HTTP request.
        return alipayClient.sdkExecute(alipayRequest).getBody();
    }

    public String createActivityOrder(String orderId, BigDecimal amount, String subject) throws Exception {
        System.out.println("=== 创建活动支付订单（App Pay String in Certificate Mode) ===");
        
        // Fetch Alipay configuration
        String appId = util.getCoreContent(Special.CoreName.alipayAppId);
        String privateKey = util.getCoreContent(Special.CoreName.alipayMerchantPrivateKey);
        String notifyUrl = util.getCoreContent(Special.CoreName.alipayNotifyUrl);
        String appCertPath = util.getCoreContent("alipayAppCertPath");
        String alipayCertPath = util.getCoreContent("alipayAlipayCertPath");
        String alipayRootCertPath = util.getCoreContent("alipayRootCertPath");

        // Initialize AlipayClient using Certificate Mode
        com.alipay.api.CertAlipayRequest certAlipayRequest = new com.alipay.api.CertAlipayRequest();
        certAlipayRequest.setServerUrl("https://openapi.alipay.com/gateway.do");
        certAlipayRequest.setAppId(appId);
        certAlipayRequest.setPrivateKey(privateKey);
        certAlipayRequest.setFormat("json");
        certAlipayRequest.setCharset("UTF-8");
        certAlipayRequest.setSignType("RSA2");
        certAlipayRequest.setCertPath(appCertPath);
        certAlipayRequest.setAlipayPublicCertPath(alipayCertPath);
        certAlipayRequest.setRootCertPath(alipayRootCertPath);
        AlipayClient alipayClient = new DefaultAlipayClient(certAlipayRequest);

        // Create the request
        AlipayTradeAppPayRequest alipayRequest = new AlipayTradeAppPayRequest();
        alipayRequest.setNotifyUrl(notifyUrl);

        alipayRequest.setBizContent("{" +
                "\"out_trade_no\":\"" + orderId + "\"," +
                "\"total_amount\":\"" + amount.doubleValue() + "\"," +
                "\"subject\":\"" + subject + "\"," +
                "\"product_code\":\"QUICK_MSECURITY_PAY\"" +
                "}");
        
        // Use sdkExecute to generate and return the signed order string for the App
        return alipayClient.sdkExecute(alipayRequest).getBody();
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean handleAlipayNotification(Map<String, String> params) throws AlipayApiException {
        System.out.println("开始处理支付宝回调通知...");
        
        try {
            // 1. 使用证书模式验证签名
            System.out.println("步骤1：使用证书模式验证签名");
            String alipayCertPath = util.getCoreContent("alipayAlipayCertPath");
            boolean signVerified = AlipaySignature.rsaCertCheckV1(params, alipayCertPath, "UTF-8", "RSA2");
            if (!signVerified) {
                System.err.println("支付宝回调签名验证失败！");
                return false;
            }
            System.out.println("签名验证成功");

            // 2. Check trade status
            System.out.println("步骤2：检查交易状态");
            String tradeStatus = params.get("trade_status");
            if (!"TRADE_SUCCESS".equals(tradeStatus)) {
                System.out.println("交易状态不是TRADE_SUCCESS，当前状态: " + tradeStatus);
                return false;
            }
            System.out.println("交易状态验证成功");

            // 3. Verify business data
            System.out.println("步骤3：验证业务数据");
            
            // a. Order ID
            String outTradeNo = params.get("out_trade_no");
            System.out.println("查询订单: " + outTradeNo);
            
            // 判断订单类型：充值订单还是活动参与订单
            if (outTradeNo.startsWith("ACT")) {
                // 处理活动参与订单
                return handleActivityParticipationPayment(params, outTradeNo);
            } else {
                // 处理充值订单（原有逻辑）
                return handleRechargePayment(params, outTradeNo);
            }
            
        } catch (Exception e) {
            System.err.println("处理支付回调时发生异常: " + e.getMessage());
            e.printStackTrace();
            throw new AlipayApiException("处理支付回调时发生未知异常", e);
        }
    }

    /**
     * 处理充值订单支付回调
     */
    private boolean handleRechargePayment(Map<String, String> params, String outTradeNo) {
        Recharge recharge = rechargeMapper.selectById(outTradeNo);
        if (recharge == null) {
            System.err.println("充值订单不存在: " + outTradeNo);
            return false;
        }
        if (recharge.isState()) {
            System.out.println("充值订单已处理过，直接返回成功: " + outTradeNo);
            return true;
        }
        
        // b. App ID验证
        String appId = params.get("app_id");
        String configuredAppId = util.getCoreContent(Special.CoreName.alipayAppId);
        if (!configuredAppId.equals(appId)) {
            System.err.println("AppID不匹配！配置的: " + configuredAppId + "，收到的: " + appId);
            return false;
        }

        // c. 金额验证
        String totalAmount = params.get("total_amount");
        if (recharge.getMoney().compareTo(new BigDecimal(totalAmount)) != 0) {
            System.err.println("金额不匹配！订单金额: " + recharge.getMoney() + "，支付金额: " + totalAmount);
            return false;
        }

        // 更新充值订单
        recharge.setState(true);
        recharge.setPaymentTime(LocalDateTime.now());
        recharge.setAlipayNo(params.get("trade_no"));
        rechargeMapper.updateById(recharge);

        // 更新用户余额
        User user = userMapper.selectById(recharge.getUserId());
        int oldBalance = user.getRechargeBalance();
        user.setRechargeBalance(user.getRechargeBalance() + recharge.getPoint());
        userMapper.updateById(user);
        System.out.println("用户余额已更新：" + oldBalance + " -> " + user.getRechargeBalance() + " (+" + recharge.getPoint() + ")");

        System.out.println("充值支付回调处理完成");
        return true;
    }

    /**
     * 处理活动参与订单支付回调
     */
    private boolean handleActivityParticipationPayment(Map<String, String> params, String outTradeNo) {
        System.out.println("=== 处理活动参与支付回调 ===");
        
        try {
            // 查找参与记录
            LambdaQueryWrapper<ActivityParticipation> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(ActivityParticipation::getOrderId, outTradeNo);
            ActivityParticipation participation = activityParticipationMapper.selectOne(wrapper);
            
            if (participation == null) {
                System.err.println("活动参与记录不存在: " + outTradeNo);
                return false;
            }
            
            if ("paid".equals(participation.getPaymentStatus())) {
                System.out.println("活动参与订单已处理过，直接返回成功: " + outTradeNo);
                return true;
            }
            
            // 验证金额
            String totalAmount = params.get("total_amount");
            if (participation.getPaymentAmount().compareTo(new BigDecimal(totalAmount)) != 0) {
                System.err.println("金额不匹配！订单金额: " + participation.getPaymentAmount() + "，支付金额: " + totalAmount);
                return false;
            }
            
            // 更新参与记录状态
            participation.setPaymentStatus("paid");
            participation.setPaymentTime(LocalDateTime.now());
            participation.setAlipayTradeNo(params.get("trade_no"));
            activityParticipationMapper.updateById(participation);
            
            // 获取活动信息
            ClanActivity activity = clanActivityMapper.selectById(participation.getActivityId());
            if (activity == null) {
                System.err.println("活动不存在: " + participation.getActivityId());
                return false;
            }
            
            // 更新活动参与人数
            activity.setCurrentParticipants(activity.getCurrentParticipants() + 1);
            clanActivityMapper.updateById(activity);
            
            // 处理收入分配
            processActivityRevenueDistribution(activity, participation);
            
            System.out.println("活动参与支付回调处理完成，订单: " + outTradeNo);
            return true;
            
        } catch (Exception e) {
            System.err.println("处理活动参与支付回调时发生异常: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * 处理活动收入分配
     */
    private void processActivityRevenueDistribution(ClanActivity activity, ActivityParticipation participation) {
        System.out.println("=== 处理活动收入分配 ===");
        BigDecimal totalAmount = participation.getPaymentAmount();
        BigDecimal clanRevenue = totalAmount.multiply(new BigDecimal("0.8")); // 族长收入80%
        BigDecimal platformFee = totalAmount.multiply(new BigDecimal("0.2")); // 平台抽成20%

        // 更新活动收入统计
        activity.setTotalRevenue(activity.getTotalRevenue().add(totalAmount));
        activity.setClanRevenue(activity.getClanRevenue().add(clanRevenue));
        activity.setPlatformFee(activity.getPlatformFee().add(platformFee));
        clanActivityMapper.updateById(activity);

        // 更新族长收入余额
        User clanLeader = userMapper.selectById(activity.getClanLeaderId());
        BigDecimal currentBalance = clanLeader.getClanRevenueBalance() != null ? clanLeader.getClanRevenueBalance() : BigDecimal.ZERO;
        clanLeader.setClanRevenueBalance(currentBalance.add(clanRevenue));
        userMapper.updateById(clanLeader);

        // 创建收入记录
        ClanRevenueRecord revenueRecord = new ClanRevenueRecord();
        revenueRecord.setClanLeaderId(activity.getClanLeaderId());
        revenueRecord.setActivityId(activity.getId());
        revenueRecord.setParticipationId(participation.getId());
        revenueRecord.setRevenueAmount(clanRevenue);
        revenueRecord.setPlatformCommission(platformFee);
        revenueRecord.setOriginalAmount(totalAmount);
        clanRevenueRecordMapper.insert(revenueRecord);

        System.out.println("活动收入分配完成，族长收入: " + clanRevenue + ", 平台抽成: " + platformFee);
    }

    /**
     * 自动转账到支付宝 - 使用证书模式
     *
     * @param outBizNo      商户转账唯一订单号
     * @param alipayAccount 收款方支付宝账户
     * @param realName      收款方真实姓名
     * @param amount        转账金额
     * @param remark        转账备注
     * @return 是否成功
     */
    public boolean transferToAlipay(String outBizNo, String alipayAccount, String realName, BigDecimal amount, String remark) throws AlipayApiException {
        try {
            System.out.println("=== 开始自动转账到支付宝 (证书模式) ===");
            
            String appId = util.getCoreContent(Special.CoreName.alipayAppId);
            String privateKey = util.getCoreContent(Special.CoreName.alipayMerchantPrivateKey);
            String appCertPath = util.getCoreContent("alipayAppCertPath");
            String alipayCertPath = util.getCoreContent("alipayAlipayCertPath"); 
            String alipayRootCertPath = util.getCoreContent("alipayRootCertPath");
            
            AlipayClient alipayClient;
            try {
                com.alipay.api.CertAlipayRequest certAlipayRequest = new com.alipay.api.CertAlipayRequest();
                certAlipayRequest.setServerUrl("https://openapi.alipay.com/gateway.do");
                certAlipayRequest.setAppId(appId);
                certAlipayRequest.setPrivateKey(privateKey);
                certAlipayRequest.setFormat("json");
                certAlipayRequest.setCharset("UTF-8");
                certAlipayRequest.setSignType("RSA2");
                certAlipayRequest.setCertPath(appCertPath);
                certAlipayRequest.setAlipayPublicCertPath(alipayCertPath);
                certAlipayRequest.setRootCertPath(alipayRootCertPath);
                alipayClient = new DefaultAlipayClient(certAlipayRequest);
                System.out.println("证书模式AlipayClient创建成功 (提现)");
            } catch (Exception e) {
                System.err.println("证书模式创建失败 (提现): " + e.getMessage());
                e.printStackTrace();
                throw new RuntimeException("证书配置错误，无法进行转账操作。错误：" + e.getMessage(), e);
            }

            AlipayFundTransUniTransferRequest request = new AlipayFundTransUniTransferRequest();
            request.setBizContent("{" +
                    "\"out_biz_no\":\"" + outBizNo + "\"," +
                    "\"trans_amount\":\"" + amount.toPlainString() + "\"," +
                    "\"product_code\":\"TRANS_ACCOUNT_NO_PWD\"," +
                    "\"biz_scene\":\"DIRECT_TRANSFER\"," +
                    "\"order_title\":\"族长提现\"," +
                    "\"payee_info\":{" +
                    "\"identity\":\"" + alipayAccount + "\"," +
                    "\"identity_type\":\"ALIPAY_LOGON_ID\"," +
                    "\"name\":\"" + realName + "\"}," +
                    "\"remark\":\"" + (remark != null ? remark : "族长自动提现") + "\"}");

            System.out.println("转账请求参数: " + request.getBizContent());
            
            // 证书模式必须使用 certificateExecute 方法
            AlipayFundTransUniTransferResponse response = alipayClient.certificateExecute(request);
            System.out.println("支付宝转账响应: " + response.getBody());
            
            if (response.isSuccess()) {
                System.out.println("自动转账到支付宝成功: " + response.getOrderId());
                return true;
            } else {
                System.err.println("自动转账到支付宝失败: " + response.getSubMsg());
                // 抛出带有详细子消息的异常
                throw new AlipayApiException(response.getSubCode(), response.getSubMsg());
            }
        } catch (AlipayApiException e) {
            // 如果已经是AlipayApiException，直接重新抛出
            throw e;
        } catch (Exception e) {
            System.err.println("自动转账到支付宝异常: " + e.getMessage());
            e.printStackTrace();
            // 对于其他异常，也包装成AlipayApiException抛出，以便上层统一处理
            throw new AlipayApiException("转账时发生未知系统错误", e);
        }
    }
} 