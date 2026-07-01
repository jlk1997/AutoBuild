package com.letfate.aidiviner.controller;

import java.util.Map;
import java.util.List;

import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;

import com.letfate.aidiviner.service.CommonService;
import com.letfate.aidiviner.service.tool.BaZiService;
import com.letfate.aidiviner.service.tool.TarotService;
import com.letfate.aidiviner.service.tool.MeiHuaService;
import com.letfate.aidiviner.service.tool.ConstellationService;
import com.letfate.aidiviner.service.IncenseService;
import com.letfate.aidiviner.util.response.GenerateResponse;
import com.letfate.aidiviner.dto.common.GetRecordIdParameter;
import com.letfate.aidiviner.dto.common.GetRecordParameter;
import com.letfate.aidiviner.dto.tool.bazi.BaZiArrangeParameter;
import com.letfate.aidiviner.dto.tool.bazi.BaZiSolveParameter;
import com.letfate.aidiviner.dto.tool.tarot.TarotCommonParameter;
import com.letfate.aidiviner.dto.tool.tarot.TarotSelectParameter;
import com.letfate.aidiviner.dto.tool.meihua.MeiHuaArrangeParameter;
import com.letfate.aidiviner.dto.tool.meihua.MeiHuaSolveParameter;
import com.letfate.aidiviner.dto.tool.constellation.ConstellationParameter;
import com.letfate.aidiviner.dto.incense.IncenseRequest;
import com.letfate.aidiviner.dto.incense.IncenseResponse;
import com.letfate.aidiviner.diviner.type.BaZiArrangeResponse;
import com.letfate.aidiviner.diviner.type.TarotResponse;
import com.letfate.aidiviner.diviner.type.MeiHuaArrangeResponse;
import com.letfate.aidiviner.dto.tool.constellation.ConstellationResponse;
import com.letfate.aidiviner.entity.database.IncenseType;
import com.letfate.aidiviner.entity.database.UserIncenseRecord;

@RestController
public class CommonController {

    @Autowired
    private CommonService commonService;

    @Autowired
    private BaZiService baZiService;

    @Autowired
    private TarotService tarotService;

    @Autowired
    private MeiHuaService meiHuaService;

    @Autowired
    private ConstellationService constellationService;

    @Autowired
    private IncenseService incenseService;

    @GetMapping("/common/get_captcha")
    public GenerateResponse<Map<String, String>> getCaptcha() {
        return commonService.getCaptcha();
    }

    @GetMapping("/common/get_captcha_mobile")
    public GenerateResponse<Map<String, String>> getCaptchaMobile() {
        return commonService.getCaptchaForMobile();
    }

    @GetMapping("/common/get_tool")
    public GenerateResponse<List<com.letfate.aidiviner.entity.database.Tool>> getTool() {
        return commonService.getTool();
    }

    @GetMapping("/common/get_group")
    public GenerateResponse<List<Map<String, Object>>> getGroup() {
        return commonService.getVIP();
    }

    @PostMapping("/common/get_record")
    public GenerateResponse<Map<String, Object>> getRecord(@Validated @RequestBody GetRecordParameter parameter) {
        return commonService.getRecord(parameter);
    }

    @PostMapping("/common/get_record_id")
    public GenerateResponse<Map<String, Object>> getRecordId(@Validated @RequestBody GetRecordIdParameter parameter) {
        return commonService.getRecordId(parameter);
    }

    @PostMapping("/common/yi_pay_callback")
    public String yiPayCallback(@RequestParam Map<String, String> params) {
        GenerateResponse<String> response = commonService.yiPayCallback(params);
        return response.getData();
    }

    @PostMapping("/tool/bazi/arrange")
    public GenerateResponse<BaZiArrangeResponse> baziArrange(@Validated @RequestBody BaZiArrangeParameter parameter) {
        try {
            System.out.println("=== CommonController: 开始处理八字排盘请求 ===");
            System.out.println("参数: " + parameter.getYear() + "-" + parameter.getMonth() + "-" + parameter.getDay() + 
                              " " + parameter.getHour() + ":" + parameter.getMinute() + " 性别:" + parameter.getGender());
            GenerateResponse<BaZiArrangeResponse> result = baZiService.arrange(parameter);
            System.out.println("=== CommonController: 八字排盘请求处理完成 ===");
            return result;
        } catch (Exception e) {
            System.err.println("=== CommonController: 八字排盘请求异常 ===");
            System.err.println("异常类型: " + e.getClass().getName());
            System.err.println("异常消息: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    @PostMapping("/tool/bazi/solve")
    public GenerateResponse<String> baziSolve(@Validated @RequestBody BaZiSolveParameter parameter) {
        try {
            System.out.println("=== CommonController: 开始处理八字解盘请求 ===");
            System.out.println("参数: 性别=" + parameter.getGender() + " 八字=" + parameter.getBazi());
            GenerateResponse<String> result = baZiService.solve(parameter);
            System.out.println("=== CommonController: 八字解盘请求处理完成 ===");
            return result;
        } catch (Exception e) {
            System.err.println("=== CommonController: 八字解盘请求异常 ===");
            System.err.println("异常类型: " + e.getClass().getName());
            System.err.println("异常消息: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    @PostMapping("/tool/tarot/common")
    public GenerateResponse<TarotResponse> tarotCommon(@Validated @RequestBody TarotCommonParameter parameter) {
        try {
            System.out.println("=== CommonController: 开始处理塔罗牌普通占卜请求 ===");
            System.out.println("参数: 问题=" + parameter.getQuestion());
            GenerateResponse<TarotResponse> result = tarotService.common(parameter, false); // false表示普通版
            System.out.println("=== CommonController: 塔罗牌普通占卜请求处理完成 ===");
            return result;
        } catch (Exception e) {
            System.err.println("=== CommonController: 塔罗牌普通占卜请求异常 ===");
            System.err.println("异常类型: " + e.getClass().getName());
            System.err.println("异常消息: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    @PostMapping("/tool/tarot/select")
    public GenerateResponse<TarotResponse> tarotSelect(@Validated @RequestBody TarotSelectParameter parameter) {
        try {
            System.out.println("=== CommonController: 开始处理塔罗牌自选占卜请求 ===");
            System.out.println("参数: 问题=" + parameter.getQuestion() + " 牌阵=" + parameter.getSpreadName());
            GenerateResponse<TarotResponse> result = tarotService.select(parameter, false); // false表示普通版
            System.out.println("=== CommonController: 塔罗牌自选占卜请求处理完成 ===");
            return result;
        } catch (Exception e) {
            System.err.println("=== CommonController: 塔罗牌自选占卜请求异常 ===");
            System.err.println("异常类型: " + e.getClass().getName());
            System.err.println("异常消息: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    @PostMapping("/tool/meihua/arrange")
    public GenerateResponse<MeiHuaArrangeResponse> meihuaArrange(@Validated @RequestBody MeiHuaArrangeParameter parameter) {
        try {
            System.out.println("=== CommonController: 开始处理梅花易数排盘请求 ===");
            System.out.println("参数: 类型=" + parameter.getType() + " 数字=" + parameter.getNumber());
            GenerateResponse<MeiHuaArrangeResponse> result = meiHuaService.arrange(parameter);
            System.out.println("=== CommonController: 梅花易数排盘请求处理完成 ===");
            return result;
        } catch (Exception e) {
            System.err.println("=== CommonController: 梅花易数排盘请求异常 ===");
            System.err.println("异常类型: " + e.getClass().getName());
            System.err.println("异常消息: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    @PostMapping("/tool/meihua/solve")
    public GenerateResponse<String> meihuaSolve(@Validated @RequestBody MeiHuaSolveParameter parameter) {
        try {
            System.out.println("=== CommonController: 开始处理梅花易数解盘请求 ===");
            System.out.println("参数: 问题=" + parameter.getQuestion());
            GenerateResponse<String> result = meiHuaService.solve(parameter);
            System.out.println("=== CommonController: 梅花易数解盘请求处理完成 ===");
            return result;
        } catch (Exception e) {
            System.err.println("=== CommonController: 梅花易数解盘请求异常 ===");
            System.err.println("异常类型: " + e.getClass().getName());
            System.err.println("异常消息: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    @PostMapping("/tool/tarot/select_pro")
    public GenerateResponse<TarotResponse> tarotSelectPro(@Validated @RequestBody TarotSelectParameter parameter) {
        try {
            System.out.println("=== CommonController: 开始处理高级塔罗牌自选占卜请求 ===");
            System.out.println("参数: 问题=" + parameter.getQuestion() + " 牌阵=" + parameter.getSpreadName());
            GenerateResponse<TarotResponse> result = tarotService.select(parameter, true); // true表示高级版
            System.out.println("=== CommonController: 高级塔罗牌自选占卜请求处理完成 ===");
            return result;
        } catch (Exception e) {
            System.err.println("=== CommonController: 高级塔罗牌自选占卜请求异常 ===");
            System.err.println("异常类型: " + e.getClass().getName());
            System.err.println("异常消息: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    @PostMapping("/tool/constellation")
    public GenerateResponse<ConstellationResponse> constellation(@Validated @RequestBody ConstellationParameter parameter) {
        try {
            System.out.println("=== CommonController: 开始处理星座占卜请求 ===");
            System.out.println("参数: 星座=" + parameter.getConstellation());
            GenerateResponse<ConstellationResponse> result = constellationService.getConstellation(parameter);
            System.out.println("=== CommonController: 星座占卜请求处理完成 ===");
            return result;
        } catch (Exception e) {
            System.err.println("=== CommonController: 星座占卜请求异常 ===");
            System.err.println("异常类型: " + e.getClass().getName());
            System.err.println("异常消息: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    @GetMapping("/incense/types")
    public GenerateResponse<List<IncenseType>> getIncenseTypes() {
        try {
            System.out.println("=== CommonController: 开始处理获取上香类型请求 ===");
            GenerateResponse<List<IncenseType>> result = incenseService.getAllIncenseTypes();
            System.out.println("=== CommonController: 获取上香类型请求处理完成 ===");
            return result;
        } catch (Exception e) {
            System.err.println("=== CommonController: 获取上香类型请求异常 ===");
            System.err.println("异常类型: " + e.getClass().getName());
            System.err.println("异常消息: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    @PostMapping("/incense/light")
    public GenerateResponse<IncenseResponse> lightIncense(@Validated @RequestBody IncenseRequest request) {
        try {
            System.out.println("=== CommonController: 开始处理点燃上香请求 ===");
            System.out.println("参数: 上香类型ID=" + request.getIncenseTypeId() + " 愿望内容=" + request.getWishContent());
            GenerateResponse<IncenseResponse> result = incenseService.lightIncense(request);
            System.out.println("=== CommonController: 点燃上香请求处理完成 ===");
            return result;
        } catch (Exception e) {
            System.err.println("=== CommonController: 点燃上香请求异常 ===");
            System.err.println("异常类型: " + e.getClass().getName());
            System.err.println("异常消息: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    @GetMapping("/incense/active")
    public GenerateResponse<List<UserIncenseRecord>> getUserActiveIncense() {
        try {
            System.out.println("=== CommonController: 开始处理获取用户活跃上香记录请求 ===");
            GenerateResponse<List<UserIncenseRecord>> result = incenseService.getUserActiveIncense();
            System.out.println("=== CommonController: 获取用户活跃上香记录请求处理完成 ===");
            return result;
        } catch (Exception e) {
            System.err.println("=== CommonController: 获取用户活跃上香记录请求异常 ===");
            System.err.println("异常类型: " + e.getClass().getName());
            System.err.println("异常消息: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }
}