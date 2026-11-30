package com.classvote.service;

import com.classvote.entity.Vote;
import com.classvote.entity.VoteItem;
import com.classvote.entity.VoteRecord;
import com.classvote.entity.User;
import com.classvote.mapper.UserMapper;
import com.classvote.mapper.VoteItemMapper;
import com.classvote.mapper.VoteRecordMapper;
import com.classvote.ws.LiveVoteAnomaly;
import com.classvote.ws.LiveVoteItemCount;
import com.classvote.ws.LiveVoteStats;
import com.classvote.ws.LiveVoteTrend;
import com.classvote.ws.LiveVoteTrendSeries;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

@Service
public class VoteAnalysisService {

    @Resource
    private VoteItemMapper voteItemMapper;

    @Resource
    private VoteRecordMapper voteRecordMapper;

    @Resource
    private UserMapper userMapper;

    /**
     * 统计内容与 WebSocket 推送一致
     */
    public LiveVoteStats buildLiveStats(Vote vote, Long voteId) {
        boolean includeItemCounts = Boolean.TRUE.equals(vote.getShowRealtime());

        // 进度：distinct user
        int votedCount = voteRecordMapper.countDistinctUserByVoteId(voteId);
        int totalCount = userMapper.countStudentsByClassId(vote.getClassId());

        // 票数明细：按 itemId 聚合
        List<LiveVoteItemCount> itemCounts = new ArrayList<>();
        LiveVoteTrend trend = null;
        List<LiveVoteAnomaly> anomalies = new ArrayList<>();

        if (includeItemCounts) {
            List<VoteItem> items = voteItemMapper.listByVoteId(voteId);
            List<VoteRecord> records = voteRecordMapper.listByVoteId(voteId);

            Map<Long, Long> countMap = new HashMap<>();
            for (VoteRecord r : records) {
                if (r.getItemId() == null) continue;
                countMap.put(r.getItemId(), countMap.getOrDefault(r.getItemId(), 0L) + 1L);
            }

            for (VoteItem it : items) {
                long cnt = countMap.getOrDefault(it.getId(), 0L);
                itemCounts.add(new LiveVoteItemCount(it.getId(), cnt));
            }

            // ===== 创新点3：趋势分析 + 异常检测 =====
            int bucketSeconds = 60;
            int bucketCount = 20;
            long bucketMs = bucketSeconds * 1000L;
            long nowMillis = System.currentTimeMillis();
            long voteStartMillis = vote.getStartTime() != null ? vote.getStartTime().getTime() : nowMillis;
            long windowStartMillis = Math.max(voteStartMillis, nowMillis - bucketMs * (bucketCount - 1));
            int actualBucketCount = (int) ((nowMillis - windowStartMillis) / bucketMs) + 1;
            if (actualBucketCount <= 0) actualBucketCount = 1;
            if (actualBucketCount > bucketCount) actualBucketCount = bucketCount;

            List<Long> bucketTimes = new ArrayList<>();
            List<Long> totalCountsByBucket = new ArrayList<>();
            for (int i = 0; i < actualBucketCount; i++) {
                bucketTimes.add(windowStartMillis + bucketMs * i);
                totalCountsByBucket.add(0L);
            }

            // 每个 itemId 在每个桶的票数
            Map<Long, long[]> itemBucketCounts = new HashMap<>();
            for (VoteRecord r : records) {
                if (r.getItemId() == null || r.getCreateTime() == null) continue;
                long t = r.getCreateTime().getTime();
                if (t < windowStartMillis || t > nowMillis) continue;
                int idx = (int) ((t - windowStartMillis) / bucketMs);
                if (idx < 0 || idx >= actualBucketCount) continue;

                totalCountsByBucket.set(idx, totalCountsByBucket.get(idx) + 1L);

                long[] arr = itemBucketCounts.get(r.getItemId());
                if (arr == null) {
                    arr = new long[actualBucketCount];
                    itemBucketCounts.put(r.getItemId(), arr);
                }
                arr[idx] = arr[idx] + 1L;
            }

            // TopN（当前票数最高的评比项）
            int topN = Math.min(3, items.size());
            List<VoteItem> sortedByTotal = new ArrayList<>(items);
            sortedByTotal.sort((a, b) -> Long.compare(
                    countMap.getOrDefault(b.getId(), 0L),
                    countMap.getOrDefault(a.getId(), 0L)
            ));
            List<VoteItem> topItems = sortedByTotal.subList(0, topN);

            List<LiveVoteTrendSeries> series = new ArrayList<>();
            for (VoteItem it : topItems) {
                long[] arr = itemBucketCounts.get(it.getId());
                if (arr == null) arr = new long[actualBucketCount];
                List<Long> values = new ArrayList<>();
                for (int i = 0; i < actualBucketCount; i++) {
                    values.add(arr[i]);
                }
                series.add(new LiveVoteTrendSeries(it.getId(), it.getTitle(), values));
            }

            trend = new LiveVoteTrend(bucketTimes, totalCountsByBucket, series);

            // 异常检测：对 TopN 的每个桶计算 z-score，识别突刺
            for (LiveVoteTrendSeries s : series) {
                List<Long> values = s.getValues();
                if (values == null || values.isEmpty()) continue;

                double mean = 0D;
                for (Long v : values) mean += v;
                mean = mean / values.size();

                double var = 0D;
                for (Long v : values) {
                    double diff = v - mean;
                    var += diff * diff;
                }
                var = var / values.size();
                double std = Math.sqrt(var);

                if (std <= 0.000001) continue;

                for (int i = 0; i < values.size(); i++) {
                    long v = values.get(i);
                    if (v < 2) continue; // 低票数桶不判断

                    double z = (v - mean) / std;
                    if (z >= 2.5) {
                        long bucketStart = bucketTimes.get(i);
                        long bucketEnd = bucketStart + bucketMs;
                        int score = (int) Math.round(z * 10);
                        String reason = "突刺检测：该评比项在时间桶内票数显著高于均值（z=" + String.format("%.2f", z) + "）";
                        anomalies.add(new LiveVoteAnomaly("spike", s.getItemId(), s.getTitle(), bucketStart, bucketEnd, score, reason));
                    }
                }
            }

            // 额外集中度检测：Top1 在某桶的占比出现大幅跃迁
            if (!series.isEmpty()) {
                LiveVoteTrendSeries top1 = series.get(0);
                List<Long> vals = top1.getValues();
                Long prevTotalShare = null;
                for (int i = 0; i < actualBucketCount; i++) {
                    long total = totalCountsByBucket.get(i);
                    long v = vals.get(i);
                    if (total <= 0) continue;

                    double share = (double) v / (double) total;
                    long shareInt = (long) Math.round(share * 100); // 0-100
                    if (prevTotalShare != null) {
                        long jump = shareInt - prevTotalShare;
                        if (shareInt >= 60 && jump >= 25) {
                            long bucketStart = bucketTimes.get(i);
                            long bucketEnd = bucketStart + bucketMs;
                            int score = (int) Math.min(100, Math.round(share * 100));
                            String reason = "集中度检测：该评比项在某时间桶占比跃升（占比=" + shareInt + "%，较前一桶+" + jump + "%）";
                            anomalies.add(new LiveVoteAnomaly("concentration", top1.getItemId(), top1.getTitle(), bucketStart, bucketEnd, score, reason));
                        }
                    }
                    prevTotalShare = shareInt;
                }
            }

            anomalies.sort((a, b) -> Integer.compare(b.getScore(), a.getScore()));
            if (anomalies.size() > 5) anomalies = anomalies.subList(0, 5);
        }

        return new LiveVoteStats(voteId, votedCount, totalCount, itemCounts, trend, anomalies);
    }
}

