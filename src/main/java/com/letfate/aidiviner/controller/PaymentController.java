package com.letfate.aidiviner.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;

import com.alipay.api.AlipayApiException;
import com.letfate.aidiviner.service.AlipayService;
import com.letfate.aidiviner.util.response.ExceptionResponse;
import com.letfate.aidiviner.util.response.ExceptionResponseCode;
import com.letfate.aidiviner.util.response.GenerateResponse;
import com.letfate.aidiviner.dto.payment.AlipayCreateOrderParameter;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.HashMap;
import java.util.Enumeration;

@RestController
@RequestMapping("/payment")
public class PaymentController {

    @Autowired
    private AlipayService alipayService;

    @PostMapping("/alipay/notify")
    public void handleAlipayNotification(HttpServletRequest request, HttpServletResponse response) {
        response.setContentType("text/plain;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        
        try {
            System.out.println("=== 收到支付宝回调通知 ===");
            
            // 获取所有参数
            Map<String, String> params = new HashMap<>();
            Enumeration<String> parameterNames = request.getParameterNames();
            while (parameterNames.hasMoreElements()) {
                String name = parameterNames.nextElement();
                String value = request.getParameter(name);
                params.put(name, value);
                System.out.println("参数: " + name + " = " + value);
            }
            
            // 处理回调
            boolean success = alipayService.handleAlipayNotification(params);
            
            if (success) {
                System.out.println("支付回调处理成功");
                response.getWriter().write("success");
            } else {
                System.out.println("支付回调处理失败");
                response.getWriter().write("failure");
            }
            response.getWriter().flush();
            
        } catch (Exception e) {
            System.err.println("支付回调处理异常: " + e.getMessage());
            e.printStackTrace();
            try {
                response.getWriter().write("failure");
                response.getWriter().flush();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    @PostMapping("/alipay/test")
    public String testCallback(@RequestParam Map<String, String> params) {
        System.out.println("收到测试回调请求: " + params);
        return "success";
    }

    @PostMapping("/create_order")
    public GenerateResponse<String> createOrder(@Validated @RequestBody AlipayCreateOrderParameter parameter) {
        try {
            // 前端直接传递正确的金额 (money)，后端负责转换为点数 (point)
            // 1元 = 10点 (Special.moneyPointProportion)
            java.math.BigDecimal money = parameter.getMoney();
            int points = money.multiply(java.math.BigDecimal.valueOf(com.letfate.aidiviner.entity.Special.moneyPointProportion)).intValue();

            String orderString = alipayService.createOrder(points, money);
            return new GenerateResponse<>(orderString);
        } catch (AlipayApiException e) {
            System.err.println("创建支付订单失败 - 支付宝API异常: " + e.getErrMsg());
            e.printStackTrace();
            throw new ExceptionResponse(ExceptionResponseCode.RUN_ERROR, "创建订单失败: " + e.getErrMsg());
        } catch (Exception e) {
            System.err.println("创建支付订单失败 - 未知异常: " + e.getMessage());
            e.printStackTrace();
            throw new ExceptionResponse(ExceptionResponseCode.RUN_ERROR, "创建支付订单失败，系统内部错误。");
        }
    }
}