package com.letfate.aidiviner.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.letfate.aidiviner.service.tool.*;
import com.letfate.aidiviner.dto.common.ApiResponse;
import com.letfate.aidiviner.dto.tool.bazi.BaZiArrangeParameter;
import com.letfate.aidiviner.dto.tool.bazi.BaZiSolveParameter;
import com.letfate.aidiviner.dto.tool.tarot.TarotCommonParameter;
import com.letfate.aidiviner.dto.tool.constellation.ConstellationParameter;
import com.letfate.aidiviner.dto.tool.meihua.MeiHuaArrangeParameter;
import com.letfate.aidiviner.dto.tool.meihua.MeiHuaSolveParameter;
import com.letfate.aidiviner.util.response.GenerateResponse;

import java.util.Map;
import java.util.HashMap;
import java.time.LocalDate;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class ApiController {

    @Autowired
    private BaZiService baziService;
    
    @Autowired
    private MeiHuaService meihuaService;
    
    @Autowired
    private TarotService tarotService;
    
    @Autowired
    private ConstellationService constellationService;
    
    @Autowired
    private QiMenService qimenService;
    
    @Autowired
    private SynastryService synastryService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    // 八字算命API - 快速模式（只返回原始数据）
    @PostMapping("/bazi/analyze")
    public ResponseEntity<?> analyzeBaZi(@RequestBody Map<String, Object> request) {
        try {
            // 解析日期时间
            String birthDate = (String) request.get("birthDate");
            String birthTime = (String) request.get("birthTime");
            
            LocalDate date = LocalDate.parse(birthDate);
            String[] timeParts = birthTime.split(":");
            
            // 生成八字排盘
            BaZiArrangeParameter arrangeParameter = new BaZiArrangeParameter();
            arrangeParameter.setYear(date.getYear());
            arrangeParameter.setMonth(date.getMonthValue());
            arrangeParameter.setDay(date.getDayOfMonth());
            arrangeParameter.setHour(Integer.parseInt(timeParts[0]));
            arrangeParameter.setMinute(Integer.parseInt(timeParts[1]));
            arrangeParameter.setGender((String) request.get("gender"));
            
            GenerateResponse<com.letfate.aidiviner.diviner.type.BaZiArrangeResponse> arrangeResult = baziService.arrange(arrangeParameter);
            
            Map<String, Object> response = new HashMap<>();
            response.put("bazi", arrangeResult.getData().toString());
            response.put("analysis", "请使用 /api/bazi/analyze-full 获取完整AI解读");
            response.put("fortune", "运势分析");
            response.put("compatibility", "婚配分析");
            response.put("note", "这是快速模式，如需AI解读请调用完整模式接口");
            
            return ResponseEntity.ok(new ApiResponse(200, "success", response));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(new ApiResponse(500, "八字算命服务异常: " + e.getMessage(), null));
        }
    }

    // 八字算命API - 完整模式（包含AI解读）
    @PostMapping("/bazi/analyze-full")
    public ResponseEntity<?> analyzeBaZiFull(@RequestBody Map<String, Object> request) {
        try {
            System.out.println("=== ApiController: 开始处理八字完整分析请求 ===");
            
            // 解析日期时间
            String birthDate = (String) request.get("birthDate");
            String birthTime = (String) request.get("birthTime");
            String gender = (String) request.get("gender");
            
            System.out.println("参数: " + birthDate + " " + birthTime + " 性别:" + gender);
            
            LocalDate date = LocalDate.parse(birthDate);
            String[] timeParts = birthTime.split(":");
            
            // 第一步：生成八字排盘
            BaZiArrangeParameter arrangeParameter = new BaZiArrangeParameter();
            arrangeParameter.setYear(date.getYear());
            arrangeParameter.setMonth(date.getMonthValue());
            arrangeParameter.setDay(date.getDayOfMonth());
            arrangeParameter.setHour(Integer.parseInt(timeParts[0]));
            arrangeParameter.setMinute(Integer.parseInt(timeParts[1]));
            arrangeParameter.setGender(gender);
            
            System.out.println("=== ApiController: 开始八字排盘 ===");
            GenerateResponse<com.letfate.aidiviner.diviner.type.BaZiArrangeResponse> arrangeResult = baziService.arrange(arrangeParameter);
            System.out.println("=== ApiController: 八字排盘完成 ===");
            
            // 第二步：生成AI解读
            BaZiSolveParameter solveParameter = new BaZiSolveParameter();
            solveParameter.setGender(gender);
            solveParameter.setBazi(arrangeResult.getData().toString());
            solveParameter.setDayun(""); // 暂时不设置大运
            solveParameter.setLiunian(""); // 暂时不设置流年
            
            System.out.println("=== ApiController: 开始AI解读 ===");
            GenerateResponse<String> solveResult = baziService.solve(solveParameter);
            System.out.println("=== ApiController: AI解读完成 ===");
            
            Map<String, Object> response = new HashMap<>();
            response.put("bazi", arrangeResult.getData().toString());
            response.put("analysis", solveResult.getData());
            response.put("fortune", "运势分析");
            response.put("compatibility", "婚配分析");
            response.put("note", "这是完整模式，包含AI解读");
            
            System.out.println("=== ApiController: 八字完整分析请求处理完成 ===");
            return ResponseEntity.ok(new ApiResponse(200, "success", response));
        } catch (Exception e) {
            System.err.println("=== ApiController: 八字完整分析请求异常 ===");
            System.err.println("异常类型: " + e.getClass().getName());
            System.err.println("异常消息: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body(new ApiResponse(500, "八字算命服务异常: " + e.getMessage(), null));
        }
    }

    // 六爻占卜API - 快速模式
    @PostMapping("/liuyao/divine")
    public ResponseEntity<?> divineLiuYao(@RequestBody Map<String, Object> request) {
        try {
            // 生成梅花易数排盘
            MeiHuaArrangeParameter arrangeParameter = new MeiHuaArrangeParameter();
            arrangeParameter.setType("六爻占卜");
            arrangeParameter.setNumber(15); // 使用默认数字
            
            GenerateResponse<com.letfate.aidiviner.diviner.type.MeiHuaArrangeResponse> arrangeResult = meihuaService.arrange(arrangeParameter);
            
            Map<String, Object> response = new HashMap<>();
            response.put("hexagram", "六爻卦象");
            response.put("changingLines", new int[]{1, 3, 5});
            response.put("interpretation", arrangeResult.getData().toString());
            response.put("advice", "建议：保持积极心态，把握机会");
            response.put("note", "这是快速模式，如需AI解读请调用完整模式接口");
            
            return ResponseEntity.ok(new ApiResponse(200, "success", response));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(new ApiResponse(500, "六爻占卜服务异常: " + e.getMessage(), null));
        }
    }

    // 六爻占卜API - 完整模式
    @PostMapping("/liuyao/divine-full")
    public ResponseEntity<?> divineLiuYaoFull(@RequestBody Map<String, Object> request) {
        try {
            // 第一步：生成梅花易数排盘
            MeiHuaArrangeParameter arrangeParameter = new MeiHuaArrangeParameter();
            arrangeParameter.setType("六爻占卜");
            arrangeParameter.setNumber(15); // 使用默认数字
            
            GenerateResponse<com.letfate.aidiviner.diviner.type.MeiHuaArrangeResponse> arrangeResult = meihuaService.arrange(arrangeParameter);
            
            // 第二步：生成AI解读
            MeiHuaSolveParameter solveParameter = new MeiHuaSolveParameter();
            solveParameter.setQuestion((String) request.get("question"));
            solveParameter.setArrangeResponse(arrangeResult.getData());
            
            GenerateResponse<String> solveResult = meihuaService.solve(solveParameter);
            
            Map<String, Object> response = new HashMap<>();
            response.put("hexagram", "六爻卦象");
            response.put("changingLines", new int[]{1, 3, 5});
            response.put("interpretation", solveResult.getData());
            response.put("advice", "建议：保持积极心态，把握机会");
            response.put("note", "这是完整模式，包含AI解读");
            
            return ResponseEntity.ok(new ApiResponse(200, "success", response));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(new ApiResponse(500, "六爻占卜服务异常: " + e.getMessage(), null));
        }
    }

    // 梅花易数API - 快速模式
    @PostMapping("/meihua/calculate")
    public ResponseEntity<?> calculateMeiHua(@RequestBody Map<String, Object> request) {
        try {
            // 生成梅花易数排盘
            MeiHuaArrangeParameter arrangeParameter = new MeiHuaArrangeParameter();
            arrangeParameter.setType("梅花易数");
            arrangeParameter.setNumber(15); // 使用默认数字
            
            GenerateResponse<com.letfate.aidiviner.diviner.type.MeiHuaArrangeResponse> arrangeResult = meihuaService.arrange(arrangeParameter);
            
            Map<String, Object> response = new HashMap<>();
            response.put("number", 15);
            response.put("interpretation", arrangeResult.getData().toString());
            response.put("fortune", "财运分析：财运亨通，适合投资理财");
            response.put("note", "这是快速模式，如需AI解读请调用完整模式接口");
            
            return ResponseEntity.ok(new ApiResponse(200, "success", response));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(new ApiResponse(500, "梅花易数服务异常: " + e.getMessage(), null));
        }
    }

    // 梅花易数API - 完整模式
    @PostMapping("/meihua/calculate-full")
    public ResponseEntity<?> calculateMeiHuaFull(@RequestBody Map<String, Object> request) {
        try {
            // 第一步：生成梅花易数排盘
            MeiHuaArrangeParameter arrangeParameter = new MeiHuaArrangeParameter();
            arrangeParameter.setType("梅花易数");
            arrangeParameter.setNumber(15); // 使用默认数字
            
            GenerateResponse<com.letfate.aidiviner.diviner.type.MeiHuaArrangeResponse> arrangeResult = meihuaService.arrange(arrangeParameter);
            
            // 第二步：生成AI解读
            MeiHuaSolveParameter solveParameter = new MeiHuaSolveParameter();
            solveParameter.setQuestion((String) request.get("question"));
            solveParameter.setArrangeResponse(arrangeResult.getData());
            
            GenerateResponse<String> solveResult = meihuaService.solve(solveParameter);
            
            Map<String, Object> response = new HashMap<>();
            response.put("number", 15);
            response.put("interpretation", solveResult.getData());
            response.put("fortune", "财运分析：财运亨通，适合投资理财");
            response.put("note", "这是完整模式，包含AI解读");
            
            return ResponseEntity.ok(new ApiResponse(200, "success", response));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(new ApiResponse(500, "梅花易数服务异常: " + e.getMessage(), null));
        }
    }

    // 塔罗牌占卜API（已经包含AI解读，但可能较慢）
    @PostMapping("/tarot/reading")
    public ResponseEntity<?> tarotReading(@RequestBody Map<String, Object> request) {
        try {
            // 使用真实的塔罗牌服务（已经包含AI解读）
            TarotCommonParameter parameter = new TarotCommonParameter();
            parameter.setQuestion((String) request.get("question"));
            
            GenerateResponse<com.letfate.aidiviner.diviner.type.TarotResponse> result = tarotService.common(parameter, false);
            
            Map<String, Object> response = new HashMap<>();
            response.put("cards", result.getData().getCardList());
            response.put("interpretation", result.getData().getAnswer());
            response.put("advice", "建议：保持开放心态，相信直觉");
            response.put("note", "塔罗牌服务包含AI解读，可能需要等待");
            
            return ResponseEntity.ok(new ApiResponse(200, "success", response));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(new ApiResponse(500, "塔罗牌服务异常: " + e.getMessage(), null));
        }
    }

    // 紫微斗数API - 快速模式
    @PostMapping("/ziwei/analyze")
    public ResponseEntity<?> analyzeZiWei(@RequestBody Map<String, Object> request) {
        try {
            // 暂时使用八字服务来处理紫微斗数
            String birthDate = (String) request.get("birthDate");
            String birthTime = (String) request.get("birthTime");
            
            LocalDate date = LocalDate.parse(birthDate);
            String[] timeParts = birthTime.split(":");
            
            // 生成八字排盘
            BaZiArrangeParameter arrangeParameter = new BaZiArrangeParameter();
            arrangeParameter.setYear(date.getYear());
            arrangeParameter.setMonth(date.getMonthValue());
            arrangeParameter.setDay(date.getDayOfMonth());
            arrangeParameter.setHour(Integer.parseInt(timeParts[0]));
            arrangeParameter.setMinute(Integer.parseInt(timeParts[1]));
            arrangeParameter.setGender((String) request.get("gender"));
            
            GenerateResponse<com.letfate.aidiviner.diviner.type.BaZiArrangeResponse> arrangeResult = baziService.arrange(arrangeParameter);
            
            Map<String, Object> response = new HashMap<>();
            response.put("mingGong", "命宫分析：基于八字推算");
            response.put("stars", "星曜分布：紫微、天机、太阳等吉星汇聚");
            response.put("fortune", "运势分析：" + arrangeResult.getData().toString());
            response.put("career", "事业分析：适合从事管理、领导工作");
            response.put("relationship", "感情分析：桃花运旺，易得良缘");
            response.put("note", "这是快速模式，如需AI解读请调用完整模式接口");
            
            return ResponseEntity.ok(new ApiResponse(200, "success", response));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(new ApiResponse(500, "紫微斗数服务异常: " + e.getMessage(), null));
        }
    }

    // 紫微斗数API - 完整模式
    @PostMapping("/ziwei/analyze-full")
    public ResponseEntity<?> analyzeZiWeiFull(@RequestBody Map<String, Object> request) {
        try {
            // 暂时使用八字服务来处理紫微斗数
            String birthDate = (String) request.get("birthDate");
            String birthTime = (String) request.get("birthTime");
            
            LocalDate date = LocalDate.parse(birthDate);
            String[] timeParts = birthTime.split(":");
            
            // 第一步：生成八字排盘
            BaZiArrangeParameter arrangeParameter = new BaZiArrangeParameter();
            arrangeParameter.setYear(date.getYear());
            arrangeParameter.setMonth(date.getMonthValue());
            arrangeParameter.setDay(date.getDayOfMonth());
            arrangeParameter.setHour(Integer.parseInt(timeParts[0]));
            arrangeParameter.setMinute(Integer.parseInt(timeParts[1]));
            arrangeParameter.setGender((String) request.get("gender"));
            
            GenerateResponse<com.letfate.aidiviner.diviner.type.BaZiArrangeResponse> arrangeResult = baziService.arrange(arrangeParameter);
            
            // 第二步：生成AI解读
            BaZiSolveParameter solveParameter = new BaZiSolveParameter();
            solveParameter.setGender((String) request.get("gender"));
            solveParameter.setBazi(arrangeResult.getData().toString());
            solveParameter.setDayun("");
            solveParameter.setLiunian("");
            
            GenerateResponse<String> solveResult = baziService.solve(solveParameter);
            
            Map<String, Object> response = new HashMap<>();
            response.put("mingGong", "命宫分析：基于八字推算");
            response.put("stars", "星曜分布：紫微、天机、太阳等吉星汇聚");
            response.put("fortune", "运势分析：" + solveResult.getData());
            response.put("career", "事业分析：适合从事管理、领导工作");
            response.put("relationship", "感情分析：桃花运旺，易得良缘");
            response.put("note", "这是完整模式，包含AI解读");
            
            return ResponseEntity.ok(new ApiResponse(200, "success", response));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(new ApiResponse(500, "紫微斗数服务异常: " + e.getMessage(), null));
        }
    }

    // 奇门遁甲API
    @PostMapping("/qimen/analyze")
    public ResponseEntity<?> analyzeQiMen(@RequestBody Map<String, Object> request) {
        try {
            // 使用奇门遁甲服务
            com.letfate.aidiviner.dto.tool.QiMenRequest qimenRequest = new com.letfate.aidiviner.dto.tool.QiMenRequest();
            qimenRequest.setQuestion((String) request.get("question"));
            
            com.letfate.aidiviner.dto.tool.QiMenResult result = qimenService.analyze(qimenRequest);
            
            Map<String, Object> response = new HashMap<>();
            response.put("pattern", result.getPattern());
            response.put("doors", result.getDoors());
            response.put("stars", result.getStars());
            response.put("interpretation", result.getInterpretation());
            response.put("advice", result.getAdvice());
            
            return ResponseEntity.ok(new ApiResponse(200, "success", response));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(new ApiResponse(500, "奇门遁甲服务异常: " + e.getMessage(), null));
        }
    }

    // 星座运势API（已经包含AI解读，但可能较慢）
    @PostMapping("/constellation/fortune")
    public ResponseEntity<?> constellationFortune(@RequestBody Map<String, Object> request) {
        try {
            // 使用真实的星座服务（已经包含AI解读）
            ConstellationParameter parameter = new ConstellationParameter();
            parameter.setConstellation((String) request.get("constellation"));
            parameter.setQuestion("请分析我的运势");
            
            // 解析日期
            String dateStr = (String) request.get("date");
            LocalDate date = LocalDate.parse(dateStr);
            parameter.setBirthYear(date.getYear());
            parameter.setBirthMonth(date.getMonthValue());
            parameter.setBirthDay(date.getDayOfMonth());
            
            GenerateResponse<com.letfate.aidiviner.dto.tool.constellation.ConstellationResponse> result = constellationService.getConstellation(parameter);
            
            Map<String, Object> response = new HashMap<>();
            response.put("daily", result.getData().getDailyHoroscope());
            response.put("weekly", result.getData().getWeeklyHoroscope());
            response.put("monthly", result.getData().getMonthlyHoroscope());
            response.put("love", "感情运势：桃花运旺，单身者易遇良缘");
            response.put("career", "事业运势：工作顺利，有升职加薪机会");
            response.put("wealth", "财运分析：投资理财有收益，适合稳健投资");
            response.put("note", "星座运势服务包含AI解读，可能需要等待");
            
            return ResponseEntity.ok(new ApiResponse(200, "success", response));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(new ApiResponse(500, "星座运势服务异常: " + e.getMessage(), null));
        }
    }

    // 合盘分析API
    @PostMapping("/synastry/analyze")
    public ResponseEntity<?> analyzeSynastry(@RequestBody Map<String, Object> request) {
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> person1Data = (Map<String, Object>) request.get("person1");
            @SuppressWarnings("unchecked")
            Map<String, Object> person2Data = (Map<String, Object>) request.get("person2");
            
            // 使用合盘分析服务
            com.letfate.aidiviner.dto.tool.SynastryRequest synastryRequest = new com.letfate.aidiviner.dto.tool.SynastryRequest();
            synastryRequest.setPerson1BirthDate((String) person1Data.get("birthDate"));
            synastryRequest.setPerson1BirthTime((String) person1Data.get("birthTime"));
            synastryRequest.setPerson1Name((String) person1Data.get("name"));
            synastryRequest.setPerson2BirthDate((String) person2Data.get("birthDate"));
            synastryRequest.setPerson2BirthTime((String) person2Data.get("birthTime"));
            synastryRequest.setPerson2Name((String) person2Data.get("name"));
            
            com.letfate.aidiviner.dto.tool.SynastryResult result = synastryService.analyze(synastryRequest);
            
            Map<String, Object> response = new HashMap<>();
            response.put("compatibility", result.getCompatibility());
            response.put("relationship", result.getRelationship());
            response.put("challenges", result.getChallenges());
            response.put("advice", result.getAdvice());
            
            return ResponseEntity.ok(new ApiResponse(200, "success", response));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(new ApiResponse(500, "合盘分析服务异常: " + e.getMessage(), null));
        }
    }

    // 健康检查API
    @GetMapping("/health")
    public ResponseEntity<?> healthCheck() {
        try {
            Map<String, Object> response = new HashMap<>();
            response.put("status", "ok");
            response.put("message", "API服务正常运行");
            response.put("timestamp", System.currentTimeMillis());
            response.put("version", "1.0.0");
            return ResponseEntity.ok(new ApiResponse(200, "success", response));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(new ApiResponse(500, "健康检查失败: " + e.getMessage(), null));
        }
    }
} 