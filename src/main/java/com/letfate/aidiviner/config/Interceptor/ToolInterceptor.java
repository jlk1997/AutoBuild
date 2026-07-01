package com.letfate.aidiviner.config.Interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Arrays;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import com.letfate.aidiviner.mapper.ToolMapper;
import com.letfate.aidiviner.service.UtilService;
import com.letfate.aidiviner.entity.database.Tool;
import com.letfate.aidiviner.entity.Trade;
import com.letfate.aidiviner.entity.Pay;
import com.letfate.aidiviner.entity.PayType;
import com.letfate.aidiviner.entity.Special;
import com.letfate.aidiviner.util.response.ExceptionResponse;
import com.letfate.aidiviner.util.response.ExceptionResponseCode;

@Component
public class ToolInterceptor implements HandlerInterceptor {
    @Autowired
    private ToolMapper tool;
    @Autowired
    private UtilService util;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        try {
            // 忽略CORS预检请求
            if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
                System.out.println("ToolInterceptor: 忽略OPTIONS预检请求");
                return true;
            }
            
            // 获取工具别名
            String[] paths = request.getServletPath().split("/");
            String alias = String.join("_", Arrays.copyOfRange(paths, 2, paths.length));
            System.out.println("ToolInterceptor: 处理工具请求 - " + alias);
            
            // 查询工具信息
            LambdaQueryWrapper<Tool> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Tool::getAlias, alias);
            Tool tool = this.tool.selectOne(wrapper);
            
            if (tool == null) {
                System.out.println("ToolInterceptor: 工具不存在 - " + alias);
                throw new ExceptionResponse(ExceptionResponseCode.PARAMETER_ERROR, "工具不存在或未正确配置");
            }
            
            // 检查工具是否开放
            String openTool = this.util.getCoreContent(Special.CoreName.openTool);
            if ("0".equals(openTool)) {
                System.out.println("ToolInterceptor: 工具维护中 - " + alias);
                throw new ExceptionResponse(ExceptionResponseCode.RUN_ERROR, "该功能正在维护中，请稍后再试");
            }

            // 检查是否有用户信息（API接口可能没有用户信息）
            Object userAttribute = this.util.getAttribute(Special.AttributeName.user);
            if (userAttribute == null) {
                System.out.println("ToolInterceptor: 无用户信息，按免费模式处理");
                // 为API接口创建免费的支付记录
                Trade trade = new Trade();
                trade.setId(tool.getId());
                
                Pay pay = new Pay();
                pay.setType(PayType.FREE);
                pay.setState(true);
                
                trade.setPay(pay);
                this.util.setAttribute(Special.AttributeName.trade, trade);
                
                System.out.println("ToolInterceptor: API接口免费模式处理成功 - " + alias);
                return true;
            }

            // 处理支付（APP内用户）
            Trade trade = new Trade();
            trade.setId(tool.getId());
            
            Pay pay = this.util.pay(PayType.BALANCE, tool.getPrice());
            if (!pay.isState()) {
                System.out.println("ToolInterceptor: 余额不足 - 用户ID: " + userAttribute);
                throw new ExceptionResponse(ExceptionResponseCode.USER_ERROR, "余额不足，请充值后再试");
            }
            
            trade.setPay(pay);
            this.util.setAttribute(Special.AttributeName.trade, trade);
            
            System.out.println("ToolInterceptor: 工具请求处理成功 - " + alias);
            return true;
            
        } catch (ExceptionResponse e) {
            throw e;
        } catch (Exception e) {
            System.out.println("ToolInterceptor: 未预期的错误 - " + e.getMessage());
            e.printStackTrace();
            throw new ExceptionResponse(ExceptionResponseCode.RUN_ERROR, "系统处理异常，请稍后再试");
        }
    }
}