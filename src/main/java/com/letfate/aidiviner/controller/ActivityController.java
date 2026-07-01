package com.letfate.aidiviner.controller;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.letfate.aidiviner.service.ActivityService;
import com.letfate.aidiviner.util.response.GenerateResponse;
import com.letfate.aidiviner.dto.clan.CreateActivityParameter;
import com.letfate.aidiviner.dto.clan.ParticipateActivityParameter;
import com.letfate.aidiviner.entity.database.ClanActivity;
import java.util.Map;
import java.util.List;

@RestController
@RequestMapping("/activity")
public class ActivityController {
    @Autowired
    private ActivityService activityService;

    @PostMapping("/create")
    public GenerateResponse<Integer> createActivity(@RequestBody @Validated CreateActivityParameter parameter) {
        System.out.println("=== ActivityController.createActivity 被调用 ===");
        return activityService.createActivity(parameter);
    }

    @GetMapping("/list")
    public GenerateResponse<Page<ClanActivity>> getActivityList(
            @RequestParam int pageSize,
            @RequestParam int pageNumber,
            @RequestParam(required = false) String status) {
        System.out.println("=== ActivityController.getActivityList 被调用 ===");
        return activityService.getActivityList(pageSize, pageNumber, status);
    }

    @PostMapping("/participate")
    public GenerateResponse<String> participateActivity(@RequestBody @Validated ParticipateActivityParameter parameter) {
        System.out.println("=== ActivityController.participateActivity 被调用 ===");
        return activityService.participateActivity(parameter);
    }

    @GetMapping("/{id}")
    public GenerateResponse<Map<String, Object>> getActivityDetail(@PathVariable int id) {
        System.out.println("=== ActivityController.getActivityDetail 被调用 ===");
        return activityService.getActivityDetail(id);
    }

    @GetMapping("/my-activities")
    public GenerateResponse<Page<ClanActivity>> getMyActivities(
            @RequestParam int pageSize,
            @RequestParam int pageNumber) {
        System.out.println("=== ActivityController.getMyActivities 被调用 ===");
        return activityService.getMyActivities(pageSize, pageNumber);
    }

    @PutMapping("/{id}")
    public GenerateResponse<String> updateActivity(@PathVariable int id, @RequestBody @Validated CreateActivityParameter parameter) {
        System.out.println("=== ActivityController.updateActivity 被调用 ===");
        return activityService.updateActivity(id, parameter);
    }

    @GetMapping("/{id}/participants")
    public GenerateResponse<List<Map<String, Object>>> getActivityParticipants(@PathVariable int id) {
        System.out.println("=== ActivityController.getActivityParticipants 被调用 ===");
        return activityService.getActivityParticipants(id);
    }
}
