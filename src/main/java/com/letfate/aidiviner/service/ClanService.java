package com.letfate.aidiviner.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.HashMap;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.letfate.aidiviner.mapper.UserMapper;
import com.letfate.aidiviner.mapper.ClanAuthCodeMapper;
import com.letfate.aidiviner.mapper.ClanRevenueRecordMapper;
import com.letfate.aidiviner.mapper.ClanWithdrawalRecordMapper;
import com.letfate.aidiviner.util.response.GenerateResponse;
import com.letfate.aidiviner.util.response.ExceptionResponse;
import com.letfate.aidiviner.util.response.ExceptionResponseCode;
import com.letfate.aidiviner.dto.clan.ClanAuthParameter;
import com.letfate.aidiviner.dto.clan.AlipayBindParameter;
import com.letfate.aidiviner.dto.clan.WithdrawalParameter;
import com.letfate.aidiviner.entity.database.User;
import com.letfate.aidiviner.entity.database.ClanAuthCode;
import com.letfate.aidiviner.entity.database.ClanRevenueRecord;
import com.letfate.aidiviner.entity.database.ClanWithdrawalRecord;
import com.letfate.aidiviner.service.AlipayService;

import com.alipay.api.AlipayApiException;

@Service
@Transactional
public class ClanService {
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private ClanAuthCodeMapper clanAuthCodeMapper;
    @Autowired
    private ClanRevenueRecordMapper clanRevenueRecordMapper;
    @Autowired
    private ClanWithdrawalRecordMapper clanWithdrawalRecordMapper;
    @Autowired
    private UtilService utilService;
    @Autowired
    private AlipayService alipayService;

    public GenerateResponse<String> authenticateClan(ClanAuthParameter parameter) {
        System.out.println("=== 开始族长认证流程 ===");
        int userId = utilService.getUserId();
        String authCode = parameter.getAuthCode();
        System.out.println("用户ID: " + userId + ", 认证码: " + authCode);

        // 查找认证码
        LambdaQueryWrapper<ClanAuthCode> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ClanAuthCode::getAuthCode, authCode)
               .eq(ClanAuthCode::isUsed, false);
        ClanAuthCode clanAuthCode = clanAuthCodeMapper.selectOne(wrapper);

        if (clanAuthCode == null) {
            System.out.println("认证码不存在或已被使用: " + authCode);
            throw new ExceptionResponse(ExceptionResponseCode.PARAMETER_ERROR, "认证码不存在或已被使用");
        }

        // 检查用户是否已经是族长
        User user = userMapper.selectById(userId);
        if ("CLAN_LEADER".equals(user.getUserType())) {
            System.out.println("用户已经是族长: " + userId);
            throw new ExceptionResponse(ExceptionResponseCode.USER_ERROR, "您已经是族长了");
        }

        // 更新用户为族长
        user.setUserType("CLAN_LEADER");
        user.setClanAuthCodeId(clanAuthCode.getId());
        user.setClanName(clanAuthCode.getClanName());
        user.setClanCertifiedAt(LocalDateTime.now());
        userMapper.updateById(user);

        // 更新认证码为已使用
        clanAuthCode.setUsed(true);
        clanAuthCode.setUsedByUserId(userId);
        clanAuthCode.setUsedTime(LocalDateTime.now());
        clanAuthCodeMapper.updateById(clanAuthCode);

        System.out.println("族长认证成功，用户: " + userId + ", 家族: " + clanAuthCode.getClanName());
        return new GenerateResponse<>("族长认证成功！欢迎您，" + clanAuthCode.getClanName() + " 族长！");
    }

    public GenerateResponse<String> bindAlipayAccount(AlipayBindParameter parameter) {
        System.out.println("=== 开始绑定支付宝账号 ===");
        int userId = utilService.getUserId();
        User user = userMapper.selectById(userId);

        if (!"CLAN_LEADER".equals(user.getUserType())) {
            throw new ExceptionResponse(ExceptionResponseCode.USER_ERROR, "只有族长才能绑定支付宝账号");
        }

        user.setAlipayAccount(parameter.getAlipayAccount());
        user.setAlipayRealName(parameter.getAlipayRealName());
        userMapper.updateById(user);

        System.out.println("支付宝账号绑定成功，用户: " + userId);
        return new GenerateResponse<>("支付宝账号绑定成功");
    }

    public GenerateResponse<Map<String, Object>> getClanInfo() {
        System.out.println("=== 获取族长信息 ===");
        int userId = utilService.getUserId();
        User user = userMapper.selectById(userId);

        if (!"CLAN_LEADER".equals(user.getUserType())) {
            throw new ExceptionResponse(ExceptionResponseCode.USER_ERROR, "只有族长才能查看此信息");
        }

        Map<String, Object> clanInfo = new HashMap<>();
        clanInfo.put("userId", userId);
        clanInfo.put("clanName", user.getClanName());
        clanInfo.put("revenueBalance", user.getClanRevenueBalance() != null ? user.getClanRevenueBalance() : BigDecimal.ZERO);
        clanInfo.put("alipayAccount", user.getAlipayAccount());
        clanInfo.put("alipayRealName", user.getAlipayRealName());
        clanInfo.put("certifiedAt", user.getClanCertifiedAt());

        return new GenerateResponse<>(clanInfo);
    }

    public GenerateResponse<String> requestWithdrawal(WithdrawalParameter parameter) {
        System.out.println("=== 开始自动提现 ===");
        int userId = utilService.getUserId();
        User user = userMapper.selectById(userId);

        if (!"CLAN_LEADER".equals(user.getUserType())) {
            throw new ExceptionResponse(ExceptionResponseCode.USER_ERROR, "只有族长才能提现");
        }

        if (user.getAlipayAccount() == null || user.getAlipayRealName() == null) {
            throw new ExceptionResponse(ExceptionResponseCode.USER_ERROR, "请先绑定支付宝账号");
        }

        BigDecimal withdrawalAmount = parameter.getWithdrawalAmount();
        BigDecimal currentBalance = user.getClanRevenueBalance() != null ? user.getClanRevenueBalance() : BigDecimal.ZERO;

        if (withdrawalAmount.compareTo(currentBalance) > 0) {
            throw new ExceptionResponse(ExceptionResponseCode.USER_ERROR, "提现金额超过可用余额");
        }

        // 生成唯一转账单号
        String outBizNo = "WD" + userId + System.currentTimeMillis();
        boolean success = false;
        String failureReason = null;

        try {
            success = alipayService.transferToAlipay(outBizNo, user.getAlipayAccount(), user.getAlipayRealName(), withdrawalAmount, "族长自动提现");
        } catch (AlipayApiException e) {
            System.err.println("提现失败 - 支付宝API错误: " + e.getErrMsg());
            failureReason = e.getErrMsg();
        }

        // 创建提现记录
        ClanWithdrawalRecord record = new ClanWithdrawalRecord();
        record.setClanLeaderId(userId);
        record.setWithdrawalAmount(withdrawalAmount);
        record.setAlipayAccount(user.getAlipayAccount());
        record.setAlipayRealName(user.getAlipayRealName());
        record.setStatus(success ? "SUCCESS" : "FAILED");
        if (!success) {
            record.setFailureReason(failureReason);
        }
        clanWithdrawalRecordMapper.insert(record);

        // 扣减用户余额（仅成功时）
        if (success) {
            user.setClanRevenueBalance(currentBalance.subtract(withdrawalAmount));
            userMapper.updateById(user);
        } else {
            // 如果失败，抛出异常，将支付宝返回的错误信息告知前端
            throw new ExceptionResponse(ExceptionResponseCode.RUN_ERROR, "提现失败: " + failureReason);
        }

        return new GenerateResponse<>("提现处理中，请稍后查看支付宝到账情况");
    }

    public GenerateResponse<Page<ClanRevenueRecord>> getRevenueRecords(int pageSize, int pageNumber) {
        System.out.println("=== 获取收入记录 ===");
        int userId = utilService.getUserId();
        User user = userMapper.selectById(userId);

        if (!"CLAN_LEADER".equals(user.getUserType())) {
            throw new ExceptionResponse(ExceptionResponseCode.USER_ERROR, "只有族长才能查看收入记录");
        }

        Page<ClanRevenueRecord> page = new Page<>(pageNumber, pageSize);
        LambdaQueryWrapper<ClanRevenueRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ClanRevenueRecord::getClanLeaderId, userId)
               .orderByDesc(ClanRevenueRecord::getCreatedAt);

        Page<ClanRevenueRecord> result = clanRevenueRecordMapper.selectPage(page, wrapper);
        return new GenerateResponse<>(result);
    }

    public GenerateResponse<Page<ClanWithdrawalRecord>> getWithdrawalRecords(int pageSize, int pageNumber) {
        System.out.println("=== 获取提现记录 ===");
        int userId = utilService.getUserId();
        User user = userMapper.selectById(userId);

        if (!"CLAN_LEADER".equals(user.getUserType())) {
            throw new ExceptionResponse(ExceptionResponseCode.USER_ERROR, "只有族长才能查看提现记录");
        }

        Page<ClanWithdrawalRecord> page = new Page<>(pageNumber, pageSize);
        LambdaQueryWrapper<ClanWithdrawalRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ClanWithdrawalRecord::getClanLeaderId, userId)
               .orderByDesc(ClanWithdrawalRecord::getCreatedAt);

        Page<ClanWithdrawalRecord> result = clanWithdrawalRecordMapper.selectPage(page, wrapper);
        return new GenerateResponse<>(result);
    }
}
