package com.letfate.aidiviner.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.Instant;
import java.util.Map;
import java.util.HashMap;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import cn.hutool.core.util.RandomUtil;

import com.letfate.aidiviner.mapper.ClanActivityMapper;
import com.letfate.aidiviner.mapper.ActivityParticipationMapper;
import com.letfate.aidiviner.mapper.UserMapper;
import com.letfate.aidiviner.mapper.ClanRevenueRecordMapper;
import com.letfate.aidiviner.util.response.GenerateResponse;
import com.letfate.aidiviner.util.response.ExceptionResponse;
import com.letfate.aidiviner.util.response.ExceptionResponseCode;
import com.letfate.aidiviner.dto.clan.CreateActivityParameter;
import com.letfate.aidiviner.dto.clan.ParticipateActivityParameter;
import com.letfate.aidiviner.entity.database.ClanActivity;
import com.letfate.aidiviner.entity.database.ActivityParticipation;
import com.letfate.aidiviner.entity.database.User;
import com.letfate.aidiviner.entity.database.ClanRevenueRecord;

@Service
@Transactional
public class ActivityService {
    @Autowired
    private ClanActivityMapper clanActivityMapper;
    @Autowired
    private ActivityParticipationMapper participationMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private ClanRevenueRecordMapper clanRevenueRecordMapper;
    @Autowired
    private UtilService utilService;
    @Autowired
    private AlipayService alipayService;

    public GenerateResponse<Integer> createActivity(CreateActivityParameter parameter) {
        System.out.println("=== 开始创建活动 ===");
        int userId = utilService.getUserId();
        User user = userMapper.selectById(userId);

        if (!"CLAN_LEADER".equals(user.getUserType())) {
            throw new ExceptionResponse(ExceptionResponseCode.USER_ERROR, "只有族长才能创建活动");
        }

        ClanActivity activity = new ClanActivity();
        activity.setClanLeaderId(userId);
        activity.setTitle(parameter.getTitle());
        activity.setDescription(parameter.getDescription());
        activity.setActivityType(parameter.getActivityType());
        activity.setPrice(parameter.getPrice());
        activity.setPointPrice(parameter.getPrice().multiply(new BigDecimal(10)).intValue()); // 1元=10点数
        activity.setMaxParticipants(parameter.getMaxParticipants());
        activity.setStartTime(parameter.getStartTime());
        activity.setEndTime(parameter.getEndTime());
        activity.setStatus("ACTIVE");

        // 新增：初始化收入相关字段，防止空指针
        activity.setClanRevenueRate(new BigDecimal("80")); // 默认族长分成80%
        activity.setPlatformFeeRate(new BigDecimal("20")); // 默认平台抽成20%
        activity.setTotalRevenue(BigDecimal.ZERO);
        activity.setClanRevenue(BigDecimal.ZERO);
        activity.setPlatformFee(BigDecimal.ZERO);

        try {
            clanActivityMapper.insert(activity);
            System.out.println("活动创建成功，ID: " + activity.getId());
            return new GenerateResponse<>(activity.getId());
        } catch (Exception e) {
            System.err.println("创建活动时发生异常: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    public GenerateResponse<Page<ClanActivity>> getActivityList(int pageSize, int pageNumber, String status) {
        System.out.println("=== 获取活动列表 ===");
        Integer userId = null;
        try {
            userId = utilService.getUserId();
            System.out.println("用户已登录，ID: " + userId);
        } catch (Exception e) {
            System.out.println("用户未登录或获取ID失败，按匿名用户处理。");
        }

        Page<ClanActivity> page = new Page<>(pageNumber, pageSize);
        LambdaQueryWrapper<ClanActivity> wrapper = new LambdaQueryWrapper<>();
        
        if (status != null && !status.isEmpty()) {
            wrapper.eq(ClanActivity::getStatus, status);
        }
        
        wrapper.orderByDesc(ClanActivity::getId);

        Page<ClanActivity> result = clanActivityMapper.selectPage(page, wrapper);
        
        // 为每个活动添加用户参与状态和族长信息
        for (ClanActivity activity : result.getRecords()) {
            boolean hasParticipated = false;
            boolean isOwner = false;

            if (userId != null) {
                // 用户已登录，检查参与状态和所有权
                LambdaQueryWrapper<ActivityParticipation> participationWrapper = new LambdaQueryWrapper<>();
                participationWrapper.eq(ActivityParticipation::getActivityId, activity.getId())
                                   .eq(ActivityParticipation::getUserId, userId);
                hasParticipated = participationMapper.exists(participationWrapper);
                isOwner = (activity.getClanLeaderId() == userId);
            }
            
            activity.setHasParticipated(hasParticipated);
            activity.setIsOwner(isOwner);

            // 添加族长信息
            User clanLeader = userMapper.selectById(activity.getClanLeaderId());
            if (clanLeader != null && clanLeader.getClanName() != null) {
                activity.setClanLeaderName(clanLeader.getClanName());
            } else {
                activity.setClanLeaderName("未知族长");
            }
            
        }
        
        return new GenerateResponse<>(result);
    }

    public GenerateResponse<String> participateActivity(ParticipateActivityParameter parameter) {
        // ================== 终极诊断性 Try-Catch 块 ==================
        try {
            System.out.println("=== 开始参与活动 ===");
            int userId = utilService.getUserId();
            int activityId = parameter.getActivityId();
            String paymentMethod = parameter.getPaymentMethod();
            String blessingContent = parameter.getBlessingContent();

            // 检查活动是否存在和有效
            ClanActivity activity = clanActivityMapper.selectById(activityId);
            if (activity == null) {
                throw new ExceptionResponse(ExceptionResponseCode.PARAMETER_ERROR, "活动不存在");
            }

            if (!"ACTIVE".equals(activity.getStatus())) {
                throw new ExceptionResponse(ExceptionResponseCode.USER_ERROR, "活动已结束或暂停");
            }

            if (LocalDateTime.now().isAfter(activity.getEndTime())) {
                throw new ExceptionResponse(ExceptionResponseCode.USER_ERROR, "活动已结束");
            }

            // 检查是否已参与
            LambdaQueryWrapper<ActivityParticipation> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(ActivityParticipation::getActivityId, activityId)
                   .eq(ActivityParticipation::getUserId, userId);
            if (participationMapper.exists(wrapper)) {
                throw new ExceptionResponse(ExceptionResponseCode.USER_ERROR, "您已经参与过此活动");
            }

            // 检查人数限制
            if (activity.getMaxParticipants() != null && 
                activity.getCurrentParticipants() >= activity.getMaxParticipants()) {
                throw new ExceptionResponse(ExceptionResponseCode.USER_ERROR, "活动参与人数已满");
            }

            // 生成订单号
            String orderId = "ACT" + userId + RandomUtil.randomString(4) + Instant.now().getEpochSecond();

            if ("alipay".equals(paymentMethod)) {
                // 支付宝支付
                try {
                    String orderString = alipayService.createActivityOrder(orderId, activity.getPrice(), activity.getTitle());

                    // 创建参与记录
                    ActivityParticipation participation = new ActivityParticipation();
                    participation.setActivityId(activityId);
                    participation.setUserId(userId);
                    participation.setOrderId(orderId);
                    participation.setPaymentAmount(activity.getPrice());
                    participation.setPaymentMethod(paymentMethod);
                    participation.setPaymentStatus("pending");
                    participation.setBlessingContent(blessingContent);
                    participationMapper.insert(participation);
                    
                    // 注意：对于支付宝支付，收入分配将在支付成功的回调中处理
                    // 此处不需要调用 processRevenueDistribution

                    return new GenerateResponse<>(orderString);
                } catch (Exception e) {
                    throw new ExceptionResponse(ExceptionResponseCode.RUN_ERROR, "创建支付订单失败");
                }
            } else if ("balance".equals(paymentMethod)) {
                // 余额支付 - 只能使用真金虚拟币
                User user = userMapper.selectById(userId);
                if (user == null) {
                    System.err.println("[participateActivity] Error: Cannot find user with ID: " + userId);
                    throw new ExceptionResponse(ExceptionResponseCode.USER_ERROR, "无法找到当前用户信息，请重新登录");
                }
                int requiredPoints = activity.getPointPrice();
                int rechargeBalance = user.getRechargeBalance();

                if (rechargeBalance < requiredPoints) {
                    throw new ExceptionResponse(ExceptionResponseCode.USER_ERROR, "真金虚拟币余额不足，需要 " + requiredPoints + " 虚拟币，当前余额 " + rechargeBalance + " 虚拟币");
                }

                // 扣减真金虚拟币余额
                user.setRechargeBalance(rechargeBalance - requiredPoints);
                userMapper.updateById(user);

                // 创建参与记录
                ActivityParticipation participation = new ActivityParticipation();
                participation.setActivityId(activityId);
                participation.setUserId(userId);
                participation.setOrderId(orderId);
                participation.setPaymentAmount(activity.getPrice());
                participation.setPaymentMethod(paymentMethod);
                participation.setPaymentStatus("paid");
                participation.setPaymentTime(LocalDateTime.now());
                participation.setBlessingContent(blessingContent);
                participationMapper.insert(participation);

                // 关键修复：重新查询以获取包含数据库生成ID的完整参与记录
                LambdaQueryWrapper<ActivityParticipation> insertedParticipationWrapper = new LambdaQueryWrapper<>();
                insertedParticipationWrapper.eq(ActivityParticipation::getOrderId, orderId);
                ActivityParticipation completeParticipation = participationMapper.selectOne(insertedParticipationWrapper);

                if (completeParticipation == null) {
                    System.err.println("[participateActivity] CRITICAL ERROR: Failed to retrieve participation record after insert. Order ID: " + orderId);
                    // 抛出异常以回滚事务
                    throw new ExceptionResponse(ExceptionResponseCode.RUN_ERROR, "参与活动失败，系统内部错误");
                }

                // 更新活动参与人数
                activity.setCurrentParticipants(activity.getCurrentParticipants() + 1);
                clanActivityMapper.updateById(activity);

                // 处理收入分配
                processRevenueDistribution(activity, completeParticipation);

                return new GenerateResponse<>("参与成功！");
            }

            throw new ExceptionResponse(ExceptionResponseCode.PARAMETER_ERROR, "不支持的支付方式");
        
        } catch (ExceptionResponse e) {
            // 这是我们主动抛出的、已知的业务异常，直接向上抛出
            throw e;
        } catch (Exception e) {
            // 这是所有未预料到的、隐藏的运行时异常
            System.err.println("!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!");
            System.err.println("!!! [ActivityService] CRITICAL UNHANDLED EXCEPTION CAUGHT !!!");
            System.err.println("!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!");
            e.printStackTrace(); // 将完整的错误堆栈打印到标准错误流
            System.err.println("!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!");
            
            // 向上抛出一个包装后的、对前端友好的异常
            throw new ExceptionResponse(ExceptionResponseCode.RUN_ERROR, "参与活动时发生内部错误，详情请查看后端日志: " + e.getMessage());
        }
    }

    public GenerateResponse<Map<String, Object>> getActivityDetail(int id) {
        System.out.println("=== 获取活动详情 ===");
        ClanActivity activity = clanActivityMapper.selectById(id);
        if (activity == null) {
            throw new ExceptionResponse(ExceptionResponseCode.PARAMETER_ERROR, "活动不存在");
        }

        // 获取族长信息并设置到活动对象中
        User clanLeader = userMapper.selectById(activity.getClanLeaderId());
        if (clanLeader != null && clanLeader.getClanName() != null) {
            activity.setClanLeaderName(clanLeader.getClanName());
        } else {
            activity.setClanLeaderName("未知族长");
        }

        // --- 新增：为活动详情页添加用户特定状态 ---
        Integer userId = null;
        try {
            userId = utilService.getUserId();
        } catch (Exception e) {
            // 用户未登录，忽略错误
        }

        if (userId != null) {
            // 用户已登录，检查参与状态和所有权
            LambdaQueryWrapper<ActivityParticipation> participationWrapper = new LambdaQueryWrapper<>();
            participationWrapper.eq(ActivityParticipation::getActivityId, activity.getId())
                               .eq(ActivityParticipation::getUserId, userId);
            activity.setHasParticipated(participationMapper.exists(participationWrapper));
            activity.setIsOwner(activity.getClanLeaderId() == userId);
        } else {
            // 用户未登录，设置默认状态
            activity.setHasParticipated(false);
            activity.setIsOwner(false);
        }
        // --- 状态添加结束 ---

        Map<String, Object> detail = new HashMap<>();
        detail.put("activity", activity);

        return new GenerateResponse<>(detail);
    }

    public GenerateResponse<Page<ClanActivity>> getMyActivities(int pageSize, int pageNumber) {
        System.out.println("=== 获取我的活动 ===");
        int userId = utilService.getUserId();
        User user = userMapper.selectById(userId);

        if (!"CLAN_LEADER".equals(user.getUserType())) {
            throw new ExceptionResponse(ExceptionResponseCode.USER_ERROR, "只有族长才能查看此信息");
        }

        Page<ClanActivity> page = new Page<>(pageNumber, pageSize);
        LambdaQueryWrapper<ClanActivity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ClanActivity::getClanLeaderId, userId)
               .orderByDesc(ClanActivity::getId);

        Page<ClanActivity> result = clanActivityMapper.selectPage(page, wrapper);
        return new GenerateResponse<>(result);
    }

    public GenerateResponse<String> updateActivity(int activityId, CreateActivityParameter parameter) {
        System.out.println("=== 开始更新活动 ===");
        int userId = utilService.getUserId();
        User user = userMapper.selectById(userId);

        if (!"CLAN_LEADER".equals(user.getUserType())) {
            throw new ExceptionResponse(ExceptionResponseCode.USER_ERROR, "只有族长才能编辑活动");
        }

        // 检查活动是否存在
        ClanActivity activity = clanActivityMapper.selectById(activityId);
        if (activity == null) {
            throw new ExceptionResponse(ExceptionResponseCode.PARAMETER_ERROR, "活动不存在");
        }

        // 检查是否是活动创建者
        if (activity.getClanLeaderId() != userId) {
            throw new ExceptionResponse(ExceptionResponseCode.USER_ERROR, "只能编辑自己创建的活动");
        }

        // 检查活动状态，已开始的活动不能编辑
        if (LocalDateTime.now().isAfter(activity.getStartTime())) {
            throw new ExceptionResponse(ExceptionResponseCode.USER_ERROR, "活动已开始，无法编辑");
        }

        // 更新活动信息
        activity.setTitle(parameter.getTitle());
        activity.setDescription(parameter.getDescription());
        activity.setPrice(parameter.getPrice());
        activity.setPointPrice(parameter.getPrice().multiply(new BigDecimal(10)).intValue());
        activity.setMaxParticipants(parameter.getMaxParticipants());
        activity.setStartTime(parameter.getStartTime());
        activity.setEndTime(parameter.getEndTime());

        try {
            clanActivityMapper.updateById(activity);
            System.out.println("活动更新成功，ID: " + activityId);
            return new GenerateResponse<>("活动更新成功");
        } catch (Exception e) {
            System.err.println("更新活动时发生异常: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    public void processRevenueDistribution(ClanActivity activity, ActivityParticipation participation) {
        System.out.println("=== 处理收入分配 ===");
        BigDecimal totalAmount = participation.getPaymentAmount();
        
        // 安全获取分成比例，提供默认值
        BigDecimal clanRate = activity.getClanRevenueRate() != null ? activity.getClanRevenueRate() : new BigDecimal("80");
        BigDecimal clanRevenue = totalAmount.multiply(clanRate).divide(new BigDecimal(100));
        BigDecimal platformFee = totalAmount.subtract(clanRevenue);

        // 安全更新收入统计，防止空指针
        activity.setTotalRevenue( (activity.getTotalRevenue() != null ? activity.getTotalRevenue() : BigDecimal.ZERO).add(totalAmount) );
        activity.setClanRevenue( (activity.getClanRevenue() != null ? activity.getClanRevenue() : BigDecimal.ZERO).add(clanRevenue) );
        activity.setPlatformFee( (activity.getPlatformFee() != null ? activity.getPlatformFee() : BigDecimal.ZERO).add(platformFee) );
        clanActivityMapper.updateById(activity);

        // 更新族长收入余额
        User clanLeader = userMapper.selectById(activity.getClanLeaderId());
        if (clanLeader == null) {
            System.err.println("[processRevenueDistribution] CRITICAL ERROR: Clan Leader with ID " + activity.getClanLeaderId() + " not found for activity " + activity.getId());
            // 即使族长不存在，也应该让参与成功，只是收入分配失败。可以后续手动处理。
            // 暂时不抛出异常，以保证用户体验。
            return; 
        }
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

        System.out.println("收入分配完成，族长收入: " + clanRevenue + ", 平台抽成: " + platformFee);
    }

    public GenerateResponse<List<Map<String, Object>>> getActivityParticipants(int activityId) {
        System.out.println("=== 获取活动参与成员列表 ===");
        int userId = utilService.getUserId();
        User user = userMapper.selectById(userId);

        // 检查活动是否存在
        ClanActivity activity = clanActivityMapper.selectById(activityId);
        if (activity == null) {
            throw new ExceptionResponse(ExceptionResponseCode.PARAMETER_ERROR, "活动不存在");
        }

        // 检查权限：只有活动创建者才能查看参与成员列表
        if (activity.getClanLeaderId() != userId) {
            throw new ExceptionResponse(ExceptionResponseCode.USER_ERROR, "只有活动创建者才能查看参与成员列表");
        }

        // 查询参与记录
        LambdaQueryWrapper<ActivityParticipation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ActivityParticipation::getActivityId, activityId)
               .orderByDesc(ActivityParticipation::getPaymentTime);

        List<ActivityParticipation> participations = participationMapper.selectList(wrapper);
        List<Map<String, Object>> participants = new java.util.ArrayList<>();

        for (ActivityParticipation participation : participations) {
            User participant = userMapper.selectById(participation.getUserId());
            Map<String, Object> participantInfo = new HashMap<>();
            participantInfo.put("userId", participation.getUserId());
            participantInfo.put("phone", participant != null ? participant.getPhoneNumber() : "");
            participantInfo.put("paymentAmount", participation.getPaymentAmount());
            participantInfo.put("paymentMethod", participation.getPaymentMethod());
            participantInfo.put("paymentStatus", participation.getPaymentStatus());
            participantInfo.put("paymentTime", participation.getPaymentTime());
            participantInfo.put("blessingContent", participation.getBlessingContent());
            participants.add(participantInfo);
        }

        return new GenerateResponse<>(participants);
    }
}
