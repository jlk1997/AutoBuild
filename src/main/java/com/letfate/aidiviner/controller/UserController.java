package com.letfate.aidiviner.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;

import com.letfate.aidiviner.service.UserService;
import com.letfate.aidiviner.util.response.GenerateResponse;
import com.letfate.aidiviner.dto.user.RegisterLoginParameter;
import com.letfate.aidiviner.dto.user.ModifyAccountParameter;
import com.letfate.aidiviner.dto.user.OpenVIPParameter;
import com.letfate.aidiviner.dto.user.RechargeParameter;
import com.letfate.aidiviner.dto.user.GetRechargeParameter;
import com.letfate.aidiviner.dto.user.GetRecordParameter;
import com.letfate.aidiviner.dto.user.UseCardParameter;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/register_login")
    public GenerateResponse<Map<String, String>> registerLogin(@Validated @RequestBody RegisterLoginParameter parameter) {
        try {
            System.out.println("=== UserController: 开始处理登录请求 ===");
            System.out.println("手机号: " + parameter.getPhoneNumber());
            GenerateResponse<Map<String, String>> result = userService.registerLogin(parameter);
            System.out.println("=== UserController: 登录请求处理完成 ===");
            return result;
        } catch (Exception e) {
            System.err.println("=== UserController: 登录请求异常 ===");
            System.err.println("异常类型: " + e.getClass().getName());
            System.err.println("异常消息: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    @GetMapping("/get_base_information")
    public GenerateResponse<Map<String, Object>> getBaseInformation() {
        return userService.getBaseInformation();
    }

    @PostMapping("/modify_account")
    public GenerateResponse<String> modifyAccount(@Validated @RequestBody ModifyAccountParameter parameter) {
        return userService.modifyAccount(parameter);
    }

    @PostMapping("/check_in")
    public GenerateResponse<String> checkIn() {
        try {
            System.out.println("=== UserController: 开始处理签到请求 ===");
            System.out.println("=== UserController: 签到请求处理完成 ===");
        return userService.checkIn();
        } catch (Exception e) {
            System.err.println("=== UserController: 签到请求异常 ===");
            System.err.println("异常类型: " + e.getClass().getName());
            System.err.println("异常消息: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    @PostMapping("/open_vip")
    public GenerateResponse<String> openVip(@Validated @RequestBody OpenVIPParameter parameter) {
        return userService.openVIP(parameter);
    }

    @PostMapping("/recharge")
    public GenerateResponse<String> recharge(@Validated @RequestBody RechargeParameter parameter) {
        return userService.recharge(parameter);
    }

    @PostMapping("/get_recharge")
    public GenerateResponse<Map<String, Object>> getRecharge(@Validated @RequestBody GetRechargeParameter parameter) {
        try {
            System.out.println("=== UserController: 开始处理get_recharge请求 ===");
            GenerateResponse<Map<String, Object>> result = userService.getRecharge(parameter);
            System.out.println("=== UserController: get_recharge请求处理完成 ===");
            return result;
        } catch (Exception e) {
            System.err.println("=== UserController: get_recharge请求异常 ===");
            System.err.println("异常类型: " + e.getClass().getName());
            System.err.println("异常消息: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    @PostMapping("/get_all_records")
    public GenerateResponse<Map<String, Object>> getAllRecords(@Validated @RequestBody GetRecordParameter parameter) {
        try {
            System.out.println("=== UserController: 开始处理get_all_records请求 ===");
            System.out.println("参数: toolId=" + parameter.getToolId() + ", pageSize=" + parameter.getPageSize() + ", pageNumber=" + parameter.getPageNumber());
            GenerateResponse<Map<String, Object>> result = userService.getAllRecords(parameter);
            System.out.println("=== UserController: get_all_records请求处理完成 ===");
            return result;
        } catch (Exception e) {
            System.err.println("=== UserController: get_all_records请求异常 ===");
            System.err.println("异常类型: " + e.getClass().getName());
            System.err.println("异常消息: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    @PostMapping("/use_card")
    public GenerateResponse<Integer> useCard(@Validated @RequestBody UseCardParameter parameter) {
        return userService.useCard(parameter);
    }

    @GetMapping("/logout")
    public GenerateResponse<String> logout() {
        return userService.logout();
    }

    @GetMapping("/get_record")
    public GenerateResponse<Map<String, Object>> getRecord(@RequestParam int toolId, @RequestParam int pageSize, @RequestParam int pageNumber) {
        com.letfate.aidiviner.dto.user.GetRecordParameter parameter = new com.letfate.aidiviner.dto.user.GetRecordParameter();
        parameter.setToolId(toolId);
        parameter.setPageSize(pageSize);
        parameter.setPageNumber(pageNumber);
        return userService.getRecord(parameter);
    }

    @GetMapping("/get_all_records")
    public GenerateResponse<Map<String, Object>> getAllRecordsGet(@RequestParam int toolId, @RequestParam int pageSize, @RequestParam int pageNumber) {
        try {
            System.out.println("=== UserController: 开始处理GET get_all_records请求 ===");
            System.out.println("参数: toolId=" + toolId + ", pageSize=" + pageSize + ", pageNumber=" + pageNumber);
            com.letfate.aidiviner.dto.user.GetRecordParameter parameter = new com.letfate.aidiviner.dto.user.GetRecordParameter();
            parameter.setToolId(toolId);
            parameter.setPageSize(pageSize);
            parameter.setPageNumber(pageNumber);
            GenerateResponse<Map<String, Object>> result = userService.getAllRecords(parameter);
            System.out.println("=== UserController: GET get_all_records请求处理完成 ===");
            return result;
        } catch (Exception e) {
            System.err.println("=== UserController: GET get_all_records请求异常 ===");
            System.err.println("异常类型: " + e.getClass().getName());
            System.err.println("异常消息: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    @GetMapping("/get_recharge")
    public GenerateResponse<Map<String, Object>> getRechargeGet(@RequestParam int pageSize, @RequestParam int pageNumber) {
        try {
            System.out.println("=== UserController: 开始处理GET get_recharge请求 ===");
            System.out.println("参数: pageSize=" + pageSize + ", pageNumber=" + pageNumber);
            com.letfate.aidiviner.dto.user.GetRechargeParameter parameter = new com.letfate.aidiviner.dto.user.GetRechargeParameter();
            parameter.setPageSize(pageSize);
            parameter.setPageNumber(pageNumber);
            GenerateResponse<Map<String, Object>> result = userService.getRecharge(parameter);
            System.out.println("=== UserController: GET get_recharge请求处理完成 ===");
            return result;
        } catch (Exception e) {
            System.err.println("=== UserController: GET get_recharge请求异常 ===");
            System.err.println("异常类型: " + e.getClass().getName());
            System.err.println("异常消息: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    @PostMapping("/add_balance")
    public GenerateResponse<String> addBalance() {
        return userService.addBalance();
    }

    @PostMapping("/create_order")
    public GenerateResponse<String> createOrder(@Validated @RequestBody RechargeParameter parameter) {
        return userService.recharge(parameter);
    }
}