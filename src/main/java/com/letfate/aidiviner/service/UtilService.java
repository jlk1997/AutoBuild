package com.letfate.aidiviner.service;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import com.letfate.aidiviner.mapper.CoreMapper;
import com.letfate.aidiviner.mapper.UserMapper;
import com.letfate.aidiviner.mapper.RecordMapper;
import com.letfate.aidiviner.entity.Auth;
import com.letfate.aidiviner.entity.Special;
import com.letfate.aidiviner.entity.PayType;
import com.letfate.aidiviner.entity.Pay;
import com.letfate.aidiviner.entity.Trade;
import com.letfate.aidiviner.entity.database.Core;
import com.letfate.aidiviner.entity.database.User;
import com.letfate.aidiviner.entity.database.Record;

@Service
public class UtilService {
    @Autowired
    private CoreMapper core;
    @Autowired
    private UserMapper user;
    @Autowired
    private RecordMapper record;

    public <T> void setAttribute(String key, T value) {
        RequestContextHolder.currentRequestAttributes().setAttribute(key, value, ServletRequestAttributes.SCOPE_REQUEST);
    }

    public <T> T getAttribute(String key) {
        return (T) RequestContextHolder.currentRequestAttributes().getAttribute(key, ServletRequestAttributes.SCOPE_REQUEST);
    }

    public int getUserId() {
        Object userAttribute = this.getAttribute(Special.AttributeName.user);
        if (userAttribute == null) {
            System.out.println("UtilService: 无用户信息，返回默认用户ID");
            return 0; // 返回默认用户ID，或者抛出异常
        }
        return ((Auth) userAttribute).getId();
    }

    public String getCoreContent(String name) {
        LambdaQueryWrapper<Core> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Core::getName, name);
        Core core = this.core.selectOne(wrapper);
        if (core == null) {
            // 记录错误日志，并提供默认值或抛出更有意义的异常
            System.err.println("核心配置项缺失: " + name);
            // 对于openTool配置，默认返回"1"表示开放
            if ("openTool".equals(name)) {
                return "1";
            }
            // 对于其他配置项，抛出更明确的异常
            throw new RuntimeException("核心配置项不存在: " + name + "，请联系管理员配置");
        }
        return core.getContent();
    }

    public Pay pay(PayType type, int price) {
        Pay pay = new Pay();
        if (price == 0) {
            pay.setType(PayType.FREE);
        } else {
            pay.setType(type);
            User user = this.user.selectById(this.getUserId());
            switch (type) {
                case RECHARGE_BALANCE -> {
                    if (price > user.getRechargeBalance()) {
                        return pay;
                    }

                    pay.setRecharge(price);
                    user.setRechargeBalance(user.getRechargeBalance() - price);
                }
                case BALANCE -> {
                    if (price <= user.getRewardBalance()) {
                        pay.setReward(price);
                        user.setRewardBalance(user.getRewardBalance() - price);
                    } else {
                        int miss = price - user.getRewardBalance();
                        if (miss > user.getRechargeBalance()) {
                            return pay;
                        }

                        pay.setReward(user.getRewardBalance());
                        pay.setRecharge(miss);
                        user.setRewardBalance(0);
                        user.setRechargeBalance(user.getRechargeBalance() - miss);
                    }
                }
            }
            this.user.updateById(user);
        }
        pay.setState(true);
        return pay;
    }

    public void refund() {
        Object tradeAttribute = this.getAttribute(Special.AttributeName.trade);
        if (tradeAttribute == null) {
            System.out.println("UtilService: 无trade属性，跳过退款操作");
            return;
        }
        
        Pay pay = ((Trade) tradeAttribute).getPay();
        if (pay.getType() == PayType.FREE) {
            return;
        }

        User user = this.user.selectById(this.getUserId());
        switch (pay.getType()) {
            case RECHARGE_BALANCE -> {
                user.setRechargeBalance(user.getRechargeBalance() + pay.getRecharge());
            }
            case BALANCE -> {
                user.setRewardBalance(user.getRewardBalance() + pay.getReward());
                user.setRechargeBalance(user.getRechargeBalance() + pay.getRecharge());
            }
        }
        this.user.updateById(user);
    }

    public void record(String request, String response) {
        Object tradeAttribute = this.getAttribute(Special.AttributeName.trade);
        if (tradeAttribute == null) {
            System.out.println("UtilService: 无trade属性，跳过记录操作");
            return;
        }
        
        Record record = new Record();
        record.setId(UUID.randomUUID().toString());
        record.setToolId(((Trade) tradeAttribute).getId());
        record.setRequest(request);
        record.setResponse(response);
        record.setUserId(this.getUserId());
        this.record.insert(record);
    }
}