package com.letfate.aidiviner.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.letfate.aidiviner.service.ClanService;
import com.letfate.aidiviner.util.response.GenerateResponse;
import com.letfate.aidiviner.dto.clan.ClanAuthParameter;
import com.letfate.aidiviner.dto.clan.AlipayBindParameter;
import com.letfate.aidiviner.dto.clan.WithdrawalParameter;
import com.letfate.aidiviner.entity.database.ClanRevenueRecord;
import com.letfate.aidiviner.entity.database.ClanWithdrawalRecord;

@RestController
@RequestMapping("/clan")
public class ClanController {
    @Autowired
    private ClanService clanService;

    @PostMapping("/authenticate")
    public GenerateResponse<String> authenticateClan(@RequestBody @Validated ClanAuthParameter parameter) {
        System.out.println("=== ClanController.authenticateClan 被调用 ===");
        System.out.println("参数: " + parameter.getAuthCode());
        try {
            GenerateResponse<String> result = clanService.authenticateClan(parameter);
            System.out.println("=== ClanController.authenticateClan 成功返回 ===");
            return result;
        } catch (Exception e) {
            System.out.println("=== ClanController.authenticateClan 异常: " + e.getMessage() + " ===");
            e.printStackTrace();
            throw e;
        }
    }

    @PostMapping("/bind-alipay")
    public GenerateResponse<String> bindAlipayAccount(@RequestBody @Validated AlipayBindParameter parameter) {
        System.out.println("=== ClanController.bindAlipayAccount 被调用 ===");
        return clanService.bindAlipayAccount(parameter);
    }

    @GetMapping("/info")
    public GenerateResponse<Map<String, Object>> getClanInfo() {
        System.out.println("=== ClanController.getClanInfo 被调用 ===");
        return clanService.getClanInfo();
    }

    @PostMapping("/withdraw")
    public GenerateResponse<String> requestWithdrawal(@RequestBody @Validated WithdrawalParameter parameter) {
        System.out.println("=== ClanController.requestWithdrawal 被调用 ===");
        return clanService.requestWithdrawal(parameter);
    }

    @GetMapping("/revenue-records")
    public GenerateResponse<Page<ClanRevenueRecord>> getRevenueRecords(
            @RequestParam int pageSize,
            @RequestParam int pageNumber) {
        System.out.println("=== ClanController.getRevenueRecords 被调用 ===");
        return clanService.getRevenueRecords(pageSize, pageNumber);
    }

    @GetMapping("/withdrawal-records")
    public GenerateResponse<Page<ClanWithdrawalRecord>> getWithdrawalRecords(
            @RequestParam int pageSize,
            @RequestParam int pageNumber) {
        System.out.println("=== ClanController.getWithdrawalRecords 被调用 ===");
        return clanService.getWithdrawalRecords(pageSize, pageNumber);
    }
}
