package com.classvote.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.classvote.common.ApiResponse;
import com.classvote.entity.User;
import com.classvote.entity.Vote;
import com.classvote.entity.VoteItem;
import com.classvote.entity.VoteRecord;
import com.classvote.entity.VoteToken;
import com.classvote.entity.VoteRiskLog;
import com.classvote.mapper.VoteTokenMapper;
import com.classvote.mapper.VoteRiskLogMapper;
import com.classvote.mapper.VoteItemMapper;
import com.classvote.mapper.VoteRecordMapper;
import com.classvote.mapper.UserMapper;
import com.classvote.service.UserService;
import com.classvote.service.VoteAnalysisService;
import com.classvote.service.VoteService;
import com.classvote.ai.VoteAiReviewService;
import com.classvote.ws.LiveVoteItemCount;
import com.classvote.ws.LiveVoteAnomaly;
import com.classvote.ws.LiveVoteStats;
import com.classvote.ws.LiveVoteTrend;
import com.classvote.ws.LiveVoteTrendSeries;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.servlet.http.HttpServletResponse;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.security.MessageDigest;
import java.util.UUID;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

/**
 * 投票管理与参与接口
 */
@RestController
@RequestMapping("/api/vote")
@Validated
public class VoteController {

    @Resource
    private VoteService voteService;

    @Resource
    private SimpMessagingTemplate messagingTemplate;

    @Resource
    private VoteTokenMapper voteTokenMapper;

    @Resource
    private VoteRiskLogMapper voteRiskLogMapper;

    @Resource
    private VoteItemMapper voteItemMapper;

    @Resource
    private VoteRecordMapper voteRecordMapper;

    @Resource
    private UserService userService;

    @Resource
    private UserMapper userMapper;

    @Resource
    private VoteAnalysisService voteAnalysisService;

    @Resource
    private VoteAiReviewService voteAiReviewService;

    @PostMapping("/create")
    public ApiResponse<Void> create(@RequestBody @Valid VoteCreateRequest req) {
        Long userId = StpUtil.getLoginIdAsLong();
        User user = userService.findById(userId);
        if (user.getRole() != 2) {
            return ApiResponse.error(403, "仅班主任可创建投票");
        }
        Vote vote = req.getVote();
        vote.setCreateBy(userId);
        vote.setClassId(user.getClassId());
        vote.setStatus(0);
        voteService.createVoteWithItems(vote, req.getItems());
        return ApiResponse.success(null);
    }

    @GetMapping("/list")
    public ApiResponse<PageInfo<Vote>> listByClass(@RequestParam Long classId,
                                                   @RequestParam(defaultValue = "1") int pageNum,
                                                   @RequestParam(defaultValue = "10") int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Vote> list = voteService.listByClassId(classId);
        PageInfo<Vote> pageInfo = new PageInfo<>(list);
        return ApiResponse.success(pageInfo);
    }

    @GetMapping("/teacher/list")
    public ApiResponse<PageInfo<Vote>> teacherList(@RequestParam(defaultValue = "1") int pageNum,
                                                   @RequestParam(defaultValue = "10") int pageSize) {
        Long userId = StpUtil.getLoginIdAsLong();
        User user = userService.findById(userId);
        if (user.getRole() != 2) {
            return ApiResponse.error(403, "仅班主任可查看该列表");
        }
        PageHelper.startPage(pageNum, pageSize);
        List<Vote> list = voteService.listByClassId(user.getClassId());
        PageInfo<Vote> pageInfo = new PageInfo<>(list);
        return ApiResponse.success(pageInfo);
    }

    /**
     * 管理员投票广场：返回全校所有投票记录（不再依赖 classId）
     */
    @GetMapping("/admin/list")
    public ApiResponse<PageInfo<Vote>> adminList(@RequestParam(defaultValue = "1") int pageNum,
                                                   @RequestParam(defaultValue = "10") int pageSize) {
        Long userId = StpUtil.getLoginIdAsLong();
        User user = userMapper.findById(userId);
        if (user == null || user.getRole() != 3) {
            return ApiResponse.error(403, "仅管理员可查看全校投票列表");
        }
        PageHelper.startPage(pageNum, pageSize);
        List<Vote> list = voteService.listAll();
        PageInfo<Vote> pageInfo = new PageInfo<>(list);
        return ApiResponse.success(pageInfo);
    }

    @PostMapping("/teacher/update")
    public ApiResponse<Void> update(@RequestBody @Valid VoteCreateRequest req) {
        Long userId = StpUtil.getLoginIdAsLong();
        User user = userService.findById(userId);
        if (user.getRole() != 2) {
            return ApiResponse.error(403, "仅班主任可编辑投票");
        }
        Vote vote = req.getVote();
        Vote db = voteService.findById(vote.getId());
        if (db == null || !db.getCreateBy().equals(userId)) {
            return ApiResponse.error(403, "无权编辑该投票");
        }
        vote.setClassId(user.getClassId());
        // 如果已经有学生投过票，不允许再修改评比项，避免 itemId 变化导致历史数据错乱
        int recordCount = voteRecordMapper.countByVoteId(vote.getId());
        if (recordCount > 0) {
            // 只更新投票基础信息
            voteService.updateVoteWithItems(vote, null);
        } else {
            // 未产生记录时可以安全重置评比项
            voteService.updateVoteWithItems(vote, req.getItems());
        }
        return ApiResponse.success(null);
    }

    @PostMapping("/teacher/changeStatus")
    public ApiResponse<Void> changeStatus(@RequestParam Long voteId, @RequestParam Integer status) {
        Long userId = StpUtil.getLoginIdAsLong();
        User user = userService.findById(userId);
        if (user.getRole() != 2) {
            return ApiResponse.error(403, "仅班主任可操作");
        }
        Vote vote = voteService.findById(voteId);
        if (vote == null || !vote.getCreateBy().equals(userId)) {
            return ApiResponse.error(403, "无权操作该投票");
        }
        vote.setStatus(status);
        voteService.updateVoteWithItems(vote, null);
        return ApiResponse.success(null);
    }

    @PostMapping("/teacher/delete")
    public ApiResponse<Void> delete(@RequestParam Long voteId) {
        Long userId = StpUtil.getLoginIdAsLong();
        User user = userService.findById(userId);
        if (user.getRole() != 2) {
            return ApiResponse.error(403, "仅班主任可操作");
        }
        Vote vote = voteService.findById(voteId);
        if (vote == null || !vote.getCreateBy().equals(userId)) {
            return ApiResponse.error(403, "无权操作该投票");
        }
        if (vote.getStatus() != 0) {
            return ApiResponse.error(400, "仅未开始的投票可以删除");
        }
        voteService.deleteVote(voteId);
        return ApiResponse.success(null);
    }

    @GetMapping("/detail/{id}")
    public ApiResponse<VoteDetailResponse> detail(@PathVariable Long id) {
        Vote vote = voteService.findById(id);
        List<VoteItem> items = voteItemMapper.listByVoteId(id);
        VoteDetailResponse resp = new VoteDetailResponse();
        resp.setVote(vote);
        resp.setItems(items);
        return ApiResponse.success(resp);
    }

    /**
     * 发放匿名令牌（单次使用）：用于客户端提交时携带，防刷票重放/批量提交。
     * 返回的 token 为明文；后端只保存 token 的 SHA-256 哈希。
     */
    @GetMapping("/token/{voteId}")
    public ApiResponse<Map<String, Object>> issueToken(@PathVariable Long voteId) {
        Long userId = StpUtil.getLoginIdAsLong();
        Vote vote = voteService.findById(voteId);
        if (vote == null) {
            return ApiResponse.error(404, "投票不存在");
        }
        Date now = new Date();
        if (now.before(vote.getStartTime()) || now.after(vote.getEndTime())) {
            return ApiResponse.error(400, "投票不在进行中，无法发放令牌");
        }

        String token = UUID.randomUUID().toString().replace("-", "");
        String tokenHash = sha256Hex(token);
        Date expiresAt = new Date(now.getTime() + 5 * 60_000L); // 5 分钟

        VoteToken row = new VoteToken();
        row.setVoteId(voteId);
        row.setUserId(userId);
        row.setTokenHash(tokenHash);
        row.setExpiresAt(expiresAt);
        row.setUsedAt(null);
        row.setCreateTime(now);
        voteTokenMapper.insert(row);

        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("expiresAt", expiresAt);
        return ApiResponse.success(data);
    }

    @PostMapping("/submit/{voteId}")
    @Transactional(rollbackFor = Exception.class)
    public ApiResponse<Object> submit(@PathVariable Long voteId,
                                    @RequestBody @NotEmpty List<Long> itemIds,
                                    @RequestHeader(value = "X-Vote-Token", required = false) String voteToken,
                                    @RequestHeader(value = "X-Fingerprint-Hash", required = false) String fingerprintHash,
                                    @RequestHeader(value = "X-Captcha-Answer", required = false) String captchaAnswer) {
        Long userId = StpUtil.getLoginIdAsLong();
        Vote vote = voteService.findById(voteId);
        if (vote == null) {
            return ApiResponse.error(404, "投票不存在");
        }
        Date now = new Date();
        if (now.before(vote.getStartTime())) {
            return ApiResponse.error(400, "投票尚未开始");
        }
        if (now.after(vote.getEndTime())) {
            return ApiResponse.error(400, "投票已结束");
        }

        if (voteToken == null || voteToken.trim().isEmpty()) {
            return ApiResponse.error(400, "缺少匿名令牌（X-Vote-Token）");
        }
        if (fingerprintHash == null || fingerprintHash.trim().isEmpty()) {
            return ApiResponse.error(400, "缺少行为指纹（X-Fingerprint-Hash）");
        }

        String tokenHash = sha256Hex(voteToken.trim());
        VoteToken token = voteTokenMapper.findValidToken(voteId, userId, tokenHash, now);
        if (token == null) {
            return ApiResponse.error(400, "令牌无效或已过期/已使用");
        }

        // 防重复投票（业务规则）
        int already = voteRecordMapper.countByVoteIdAndUserId(voteId, userId);
        if (already > 0 && !Boolean.TRUE.equals(vote.getAllowRepeat())) {
            return ApiResponse.error(400, "您已参与本次投票");
        }

        // 单选限制
        if (vote.getType() == 1 && itemIds.size() > 1) {
            return ApiResponse.error(400, "该投票为单选，只能选择一个选项");
        }

        // 风险评分：指纹变化 + 短时间内同指纹的多次令牌使用
        int riskScore = 0;
        boolean fingerprintChanged = false;
        if (token.getFingerprintHash() != null && !token.getFingerprintHash().trim().isEmpty()) {
            if (!token.getFingerprintHash().equalsIgnoreCase(fingerprintHash.trim())) {
                fingerprintChanged = true;
                riskScore += 50;
            }
        }

        Date since = new Date(now.getTime() - 60_000L); // 过去 60 秒
        int usedTokenCount = voteTokenMapper.countUsedByFingerprintSince(voteId, fingerprintHash.trim(), since);
        if (usedTokenCount >= 2) {
            riskScore += 30;
        }

        // 更新指纹（至少保证 token 中有 fingerprint_hash）
        if (token.getFingerprintHash() == null || token.getFingerprintHash().trim().isEmpty() || fingerprintChanged) {
            voteTokenMapper.updateFingerprint(token.getId(), fingerprintHash.trim());
        }

        boolean captchaActive = token.getCaptchaAnswerHash() != null
                && token.getCaptchaExpiresAt() != null
                && token.getCaptchaExpiresAt().after(now);

        // 1) 若存在激活验证码，则必须通过验证码才能继续
        if (captchaActive) {
            if (captchaAnswer == null || captchaAnswer.trim().isEmpty()) {
                Map<String, Object> data = new HashMap<>();
                data.put("captchaQuestion", token.getCaptchaQuestion());
                recordRisk(voteId, userId, tokenHash, fingerprintHash.trim(), riskScore, "captcha_required", false);
                return ApiResponse.error(423, "CAPTCHA_REQUIRED", data);
            }
            String answerHash = sha256Hex(captchaAnswer.trim());
            if (!answerHash.equalsIgnoreCase(token.getCaptchaAnswerHash())) {
                Map<String, Object> data = new HashMap<>();
                data.put("captchaQuestion", token.getCaptchaQuestion());
                recordRisk(voteId, userId, tokenHash, fingerprintHash.trim(), riskScore + 10, "captcha_wrong", false);
                return ApiResponse.error(424, "验证码错误", data);
            }
            voteTokenMapper.clearCaptcha(token.getId());
        } else {
            // 2) 动态验证码：按风险触发
            if (riskScore >= 70) {
                Captcha captcha = generateCaptcha();
                Date captchaExpiresAt = new Date(now.getTime() + captcha.getExpiresMillis());
                voteTokenMapper.setCaptcha(token.getId(), captcha.getQuestion(), sha256Hex(captcha.getAnswer()), captchaExpiresAt);
                recordRisk(voteId, userId, tokenHash, fingerprintHash.trim(), riskScore, "risk_captcha", false);

                Map<String, Object> data = new HashMap<>();
                data.put("captchaQuestion", captcha.getQuestion());
                return ApiResponse.error(423, "CAPTCHA_REQUIRED", data);
            }
        }

        // 防重复投票
        List<VoteRecord> records = new ArrayList<>();
        for (Long itemId : itemIds) {
            VoteRecord r = new VoteRecord();
            r.setVoteId(voteId);
            r.setItemId(itemId);
            r.setUserId(userId);
            r.setCreateTime(now);
            records.add(r);
        }
        try {
            voteRecordMapper.insertBatch(records);

            // 标记令牌已使用（单次有效）
            voteTokenMapper.markUsed(token.getId(), now);
            recordRisk(voteId, userId, tokenHash, fingerprintHash.trim(), riskScore, "submit_ok", true);

            // WebSocket 实时推送：进度实时；票数明细取决于 showRealtime
            LiveVoteStats liveStats = buildLiveStats(vote, voteId);
            messagingTemplate.convertAndSend("/topic/vote-live/" + voteId, liveStats);
            return ApiResponse.success(null);
        } catch (DuplicateKeyException e) {
            // 兼容：如果数据库还存在唯一约束(uk_vote_user)，允许重复投票时会触发 DuplicateKey
            return ApiResponse.error(400, "重复投票被数据库约束拦截，请更新数据库索引后重试");
        }
    }

    /**
     * 为投票实时大屏/实时结果推送生成统计数据
     */
    private LiveVoteStats buildLiveStats(Vote vote, Long voteId) {
        return voteAnalysisService.buildLiveStats(vote, voteId);
    }

    private void recordRisk(Long voteId,
                              Long userId,
                              String tokenHash,
                              String fingerprintHash,
                              int riskScore,
                              String reason,
                              boolean passed) {
        try {
            VoteRiskLog log = new VoteRiskLog();
            log.setVoteId(voteId);
            log.setUserId(userId);
            log.setTokenHash(tokenHash);
            log.setFingerprintHash(fingerprintHash);
            log.setRiskScore(riskScore);
            log.setReason(reason);
            log.setPassed(passed);
            log.setCreateTime(new Date());
            voteRiskLogMapper.insert(log);
        } catch (Exception ignore) {
            // 风控日志失败不影响主流程
        }
    }

    private static class Captcha {
        private final String question;
        private final String answer;
        private final long expiresMillis;

        public Captcha(String question, String answer, long expiresMillis) {
            this.question = question;
            this.answer = answer;
            this.expiresMillis = expiresMillis;
        }

        public String getQuestion() {
            return question;
        }

        public String getAnswer() {
            return answer;
        }

        public long getExpiresMillis() {
            return expiresMillis;
        }
    }

    private Captcha generateCaptcha() {
        int a = (int) (Math.random() * 40) + 20; // 20 - 59
        int b = (int) (Math.random() * 40) + 20; // 20 - 59
        String question = a + " + " + b + " = ?";
        String answer = String.valueOf(a + b);
        return new Captcha(question, answer, 2 * 60_000L); // 2 分钟
    }

    private String sha256Hex(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(input.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException("sha256失败", e);
        }
    }

    @GetMapping("/result/{voteId}")
    public ApiResponse<List<VoteResultItem>> result(@PathVariable Long voteId) {
        List<VoteItem> items = voteItemMapper.listByVoteId(voteId);
        List<VoteRecord> records = voteRecordMapper.listByVoteId(voteId);
        List<VoteResultItem> res = new ArrayList<>();
        for (VoteItem item : items) {
            long count = records.stream().filter(r -> r.getItemId().equals(item.getId())).count();
            VoteResultItem ri = new VoteResultItem();
            ri.setItemId(item.getId());
            ri.setTitle(item.getTitle());
            ri.setCount(count);
            res.add(ri);
        }
        return ApiResponse.success(res);
    }

    @GetMapping("/progress/{voteId}")
    public ApiResponse<Object> progress(@PathVariable Long voteId) {
        Vote vote = voteService.findById(voteId);
        if (vote == null) {
            return ApiResponse.error(404, "投票不存在");
        }
        int voted = voteRecordMapper.countDistinctUserByVoteId(voteId);
        int total = userMapper.countStudentsByClassId(vote.getClassId());
        return ApiResponse.success(new Object() {
            public final int votedCount = voted;
            public final int totalCount = total;
        });
    }

    /**
     * 创新点3：智能结果分析（趋势分析 + 异常投票检测）
     * 返回结构与 WebSocket 推送一致，但用于首屏初始化或投票结束后补全。
     */
    @GetMapping("/analysis/{voteId}")
    public ApiResponse<LiveVoteStats> analysis(@PathVariable Long voteId) {
        Vote vote = voteService.findById(voteId);
        if (vote == null) {
            return ApiResponse.error(404, "投票不存在");
        }
        Date now = new Date();
        boolean canSee = Boolean.TRUE.equals(vote.getShowRealtime()) || now.after(vote.getEndTime());
        if (!canSee) {
            return ApiResponse.error(403, "实时分析未开启");
        }

        // 为了复用 buildLiveStats 逻辑：投票结束后也应允许趋势/异常/票数明细展示
        if (!Boolean.TRUE.equals(vote.getShowRealtime()) && now.after(vote.getEndTime())) {
            vote.setShowRealtime(Boolean.TRUE);
        }

        LiveVoteStats stats = buildLiveStats(vote, voteId);
        return ApiResponse.success(stats);
    }

    /**
     * AI点评投票结果（Qwen）
     * 投票结束后生成，避免中途结果波动造成点评失真。
     */
    @PostMapping("/ai-review/{voteId}")
    public ApiResponse<String> aiReview(@PathVariable Long voteId) {
        try {
            String text = voteAiReviewService.generateAiReview(voteId);
            return ApiResponse.success(text);
        } catch (IllegalStateException e) {
            return ApiResponse.error(400, e.getMessage());
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(404, e.getMessage());
        } catch (Exception e) {
            return ApiResponse.error(500, "AI点评生成失败：" + e.getMessage());
        }
    }

    /**
     * 读取缓存的 AI 点评（若尚未生成则返回空）
     */
    @GetMapping("/ai-review/{voteId}")
    public ApiResponse<String> getAiReview(@PathVariable Long voteId) {
        try {
            String text = voteAiReviewService.getCachedAiReview(voteId);
            return ApiResponse.success(text);
        } catch (Exception e) {
            return ApiResponse.error(500, "读取AI点评失败：" + e.getMessage());
        }
    }

    @GetMapping("/export/{voteId}")
    public void export(@PathVariable Long voteId, HttpServletResponse response) {
        Vote vote = voteService.findById(voteId);
        if (vote == null) {
            throw new RuntimeException("投票不存在");
        }
        List<VoteItem> items = voteItemMapper.listByVoteId(voteId);
        Map<Long, String> itemNameMap = items.stream()
                .collect(Collectors.toMap(VoteItem::getId, VoteItem::getTitle));
        List<VoteRecord> records = voteRecordMapper.listByVoteId(voteId);

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("投票结果");
            int rowIdx = 0;
            // 表头
            Row head = sheet.createRow(rowIdx++);
            head.createCell(0).setCellValue("投票标题");
            head.createCell(1).setCellValue("投票人姓名");
            head.createCell(2).setCellValue("学号");
            head.createCell(3).setCellValue("班级ID");
            head.createCell(4).setCellValue("选择的评比项");
            head.createCell(5).setCellValue("投票时间");

            for (VoteRecord r : records) {
                User u = userService.findById(r.getUserId());
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(vote.getTitle());
                row.createCell(1).setCellValue(u != null ? u.getName() : "");
                row.createCell(2).setCellValue(u != null && u.getStudentId() != null ? u.getStudentId() : "");
                row.createCell(3).setCellValue(u != null && u.getClassId() != null ? u.getClassId() : 0);
                row.createCell(4).setCellValue(itemNameMap.getOrDefault(r.getItemId(), ""));
                row.createCell(5).setCellValue(
                        r.getCreateTime() != null
                                ? new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(r.getCreateTime())
                                : ""
                );
            }

            String fileName = URLEncoder.encode(vote.getTitle() + "_结果.xlsx", "UTF-8");
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment;filename=" + fileName);
            workbook.write(response.getOutputStream());
        } catch (Exception e) {
            throw new RuntimeException("导出失败", e);
        }
    }

    /**
     * 创建投票请求体
     */
    public static class VoteCreateRequest {
        @Valid
        private Vote vote;
        @Valid
        private List<VoteItem> items;

        public Vote getVote() {
            return vote;
        }

        public void setVote(Vote vote) {
            this.vote = vote;
        }

        public List<VoteItem> getItems() {
            return items;
        }
        public void setItems(List<VoteItem> items) {
            this.items = items;
        }
    }

    /**
     * 投票详情响应
     */
    public static class VoteDetailResponse {
        private Vote vote;
        private List<VoteItem> items;

        public Vote getVote() {
            return vote;
        }

        public void setVote(Vote vote) {
            this.vote = vote;
        }

        public List<VoteItem> getItems() {
            return items;
        }

        public void setItems(List<VoteItem> items) {
            this.items = items;
        }
    }

    /**
     * 投票结果每项数据
     */
    public static class VoteResultItem {
        private Long itemId;
        private String title;
        private Long count;

        public Long getItemId() {
            return itemId;
        }

        public void setItemId(Long itemId) {
            this.itemId = itemId;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public Long getCount() {
            return count;
        }

        public void setCount(Long count) {
            this.count = count;
        }
    }
}

