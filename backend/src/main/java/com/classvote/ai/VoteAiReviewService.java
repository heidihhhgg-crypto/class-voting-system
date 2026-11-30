package com.classvote.ai;

import com.classvote.entity.Vote;
import com.classvote.entity.VoteAiReview;
import com.classvote.mapper.VoteAiReviewMapper;
import com.classvote.mapper.VoteItemMapper;
import com.classvote.mapper.VoteRecordMapper;
import com.classvote.service.VoteAnalysisService;
import com.classvote.service.VoteService;
import com.classvote.ws.LiveVoteStats;
import com.fasterxml.jackson.databind.ObjectMapper;
import cn.dev33.satoken.stp.StpUtil;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Service
public class VoteAiReviewService {

    @Resource
    private VoteService voteService;

    @Resource
    private VoteItemMapper voteItemMapper;

    @Resource
    private VoteRecordMapper voteRecordMapper;

    @Resource
    private VoteAnalysisService voteAnalysisService;

    @Resource
    private QwenClient qwenClient;

    @Resource
    private ObjectMapper objectMapper;

    @Resource
    private VoteAiReviewMapper voteAiReviewMapper;

    public String generateAiReview(Long voteId) {
        // 默认：优先复用缓存，避免重复调用大模型
        return generateAiReview(voteId, false);
    }

    public String generateAiReview(Long voteId, boolean force) {
        Vote vote = voteService.findById(voteId);
        if (vote == null) {
            throw new IllegalArgumentException("投票不存在");
        }
        Date now = new Date();
        boolean ended = vote.getEndTime() != null && now.after(vote.getEndTime());

        // 仅在投票已结束时复用缓存（避免进行中点评把最终结果覆盖掉）
        if (ended && !force) {
            String cached = getCachedAiReview(voteId);
            if (cached != null) return cached;
        }

        // 为了拿到 itemCounts / trend / anomalies，临时将 showRealtime 视为开启（不落库，仅用于生成文本）
        vote.setShowRealtime(true);

        LiveVoteStats stats = voteAnalysisService.buildLiveStats(vote, voteId);

        Map<String, Object> payload = new HashMap<>();
        payload.put("voteId", voteId);
        payload.put("title", vote.getTitle());
        payload.put("startTime", vote.getStartTime());
        payload.put("endTime", vote.getEndTime());
        payload.put("votedCount", stats.getVotedCount());
        payload.put("totalCount", stats.getTotalCount());
        payload.put("itemCounts", stats.getItemCounts());
        payload.put("trend", stats.getTrend());
        payload.put("anomalies", stats.getAnomalies());

        String payloadJson;
        try {
            payloadJson = objectMapper.writeValueAsString(payload);
        } catch (Exception e) {
            payloadJson = payload.toString();
        }

        String stageHint = ended ? "（投票已结束，结果稳定）" : "（投票进行中，结果可能会继续变化，请以当前为准）";
        String userPrompt = "请对下面的班级投票结果进行AI点评" + stageHint + "。要求：1）先给出总体评价（不超过2句），2）指出票数领先的评比项及其可能原因（结合趋势/异常提示），3）对异常投票检测给出解释与建议（如果无异常则说明未发现明显异常），4）最后给出一段适合老师在班级公示板使用的简短总结（3-5句）。\n\n" +
                "投票数据（JSON）如下：\n" +
                payloadJson +
                "\n\n请直接输出中文文本，不要输出多余解释。";

        String systemPrompt = "你是“班级投票评估助手”，擅长根据投票数据给出公正、可解释且对学生友好的点评。";

        String text = qwenClient.chatCompletion(systemPrompt, userPrompt);

        // 写入缓存（voteId 唯一）
        VoteAiReview exist = voteAiReviewMapper.findByVoteId(voteId);
        Long userId = 0L;
        try {
            userId = StpUtil.getLoginIdAsLong();
        } catch (Exception ignore) {
            // no-op
        }

        // 投票结束后才写入最终缓存
        if (ended) {
            Date now2 = new Date();
            if (exist == null) {
                VoteAiReview review = new VoteAiReview();
                review.setVoteId(voteId);
                review.setUserId(userId);
                review.setAiText(text);
                review.setModel("qwen");
                review.setCreateTime(now2);
                review.setUpdateTime(now2);
                voteAiReviewMapper.insert(review);
            } else {
                voteAiReviewMapper.updateAiText(exist.getId(), text, "qwen", now2);
            }
        }

        return text;
    }

    public String getCachedAiReview(Long voteId) {
        VoteAiReview cached = voteAiReviewMapper.findByVoteId(voteId);
        if (cached == null) return null;
        if (cached.getAiText() == null) return null;
        if (cached.getAiText().trim().isEmpty()) return null;
        return cached.getAiText();
    }
}

