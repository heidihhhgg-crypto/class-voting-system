package com.classvote.service;

import com.classvote.dto.ArchiveVoteVO;
import com.classvote.dto.ClassScreenVO;
import com.classvote.dto.FeedbackSubmitRequest;
import com.classvote.dto.HonorRankVO;
import com.classvote.dto.VoteFeedbackVO;
import com.classvote.dto.WordCloudItem;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.classvote.entity.User;
import com.classvote.entity.Vote;
import com.classvote.entity.VoteFeedback;
import com.classvote.entity.VoteItem;
import com.classvote.entity.VoteRecord;
import com.classvote.mapper.UserMapper;
import com.classvote.mapper.VoteFeedbackMapper;
import com.classvote.mapper.VoteItemMapper;
import com.classvote.mapper.VoteMapper;
import com.classvote.mapper.VoteRecordMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.stream.Collectors;
import java.text.SimpleDateFormat;
import java.util.TimeZone;

@Service
public class VoteFeatureService {

    private static final Set<String> STOP_WORDS = new HashSet<>();

    static {
        String[] arr = new String[]{
                "的", "了", "和", "是", "就", "都", "很", "也", "有", "我", "你", "他", "她", "它",
                "我们", "你们", "他们", "这个", "那个", "可以", "希望", "建议", "觉得", "一个", "没有",
                "以及", "还是", "因为", "所以", "但是", "如果", "什么", "怎么", "如何", "这样", "那样"
        };
        Collections.addAll(STOP_WORDS, arr);
    }

    @Resource
    private VoteMapper voteMapper;

    @Resource
    private VoteItemMapper voteItemMapper;

    @Resource
    private VoteRecordMapper voteRecordMapper;

    @Resource
    private UserMapper userMapper;

    @Resource
    private VoteFeedbackMapper voteFeedbackMapper;

    public boolean canAccessVote(User user, Vote vote) {
        if (user == null || vote == null) {
            return false;
        }
        Integer role = user.getRole();
        if (role != null && role == 3) {
            return true;
        }
        if (user.getClassId() != null && vote.getClassId() != null && user.getClassId().equals(vote.getClassId())) {
            return role != null && (role == 1 || role == 2);
        }
        return false;
    }

    /**
     * 管理员 null；否则为当前用户班级
     */
    public Long scopeClassId(User user) {
        if (user == null || user.getRole() != null && user.getRole() == 3) {
            return null;
        }
        return user.getClassId();
    }

    public List<Vote> votesInScope(User user) {
        if (user == null) {
            return Collections.emptyList();
        }
        if (user.getRole() != null && user.getRole() == 3) {
            return voteMapper.findAll();
        }
        if (user.getClassId() != null) {
            return voteMapper.listByClassId(user.getClassId());
        }
        return Collections.emptyList();
    }

    public PageInfo<VoteFeedbackVO> pageFeedback(User user, int pageNum, int pageSize, Long voteId) {
        if (user == null || (user.getRole() != null && user.getRole() != 3 && user.getClassId() == null)) {
            PageInfo<VoteFeedbackVO> empty = new PageInfo<>(Collections.emptyList());
            empty.setPageNum(pageNum);
            empty.setPageSize(pageSize);
            empty.setTotal(0);
            return empty;
        }
        Long classId = scopeClassId(user);
        PageHelper.startPage(pageNum, pageSize);
        List<VoteFeedbackVO> list = voteFeedbackMapper.listWithVoteAndUser(classId, voteId);
        return new PageInfo<>(list);
    }

    public void submitFeedback(Long userId, FeedbackSubmitRequest req) {
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new IllegalStateException("用户不存在");
        }
        Vote vote = voteMapper.findById(req.getVoteId());
        if (vote == null) {
            throw new IllegalArgumentException("投票不存在");
        }
        if (!canAccessVote(user, vote)) {
            throw new IllegalStateException("无权对该投票提交反馈");
        }
        VoteFeedback row = new VoteFeedback();
        row.setVoteId(req.getVoteId());
        row.setUserId(userId);
        row.setContent(req.getContent().trim());
        voteFeedbackMapper.insert(row);
    }

    public List<WordCloudItem> wordCloud(User user) {
        if (user == null || (user.getRole() != null && user.getRole() != 3 && user.getClassId() == null)) {
            return Collections.emptyList();
        }
        Long classId = scopeClassId(user);
        List<String> contents = voteFeedbackMapper.listContentByScope(classId, 2000);
        Map<String, Integer> freq = new HashMap<>();
        for (String raw : contents) {
            if (raw == null || raw.trim().isEmpty()) {
                continue;
            }
            String[] parts = raw.split("[^\\u4e00-\\u9fa5A-Za-z0-9]+");
            for (String p : parts) {
                if (p == null) {
                    continue;
                }
                String w = p.trim().toLowerCase();
                if (w.length() < 2 || STOP_WORDS.contains(w)) {
                    continue;
                }
                freq.merge(w, 1, Integer::sum);
            }
        }
        return freq.entrySet().stream()
                .sorted((a, b) -> b.getValue() - a.getValue())
                .limit(80)
                .map(e -> new WordCloudItem(e.getKey(), e.getValue()))
                .collect(Collectors.toList());
    }

    public List<VoteFeedbackVO> feedbackForExport(User user) {
        if (user == null || (user.getRole() != null && user.getRole() != 3 && user.getClassId() == null)) {
            return Collections.emptyList();
        }
        Long classId = scopeClassId(user);
        return voteFeedbackMapper.listWithVoteAndUser(classId, null);
    }

    public void deleteFeedback(User user, Long feedbackId) {
        if (user == null || user.getRole() == null || user.getRole() != 3) {
            throw new IllegalStateException("仅管理员可删除反馈");
        }
        int rows = voteFeedbackMapper.deleteById(feedbackId);
        if (rows <= 0) {
            throw new IllegalArgumentException("反馈不存在或已被删除");
        }
    }

    public List<ArchiveVoteVO> archive(User user) {
        Date now = new Date();
        List<Vote> votes = votesInScope(user);
        List<Vote> ended = votes.stream()
                .filter(v -> v.getEndTime() != null && v.getEndTime().before(now))
                .sorted(Comparator.comparing(Vote::getEndTime).reversed())
                .collect(Collectors.toList());
        List<ArchiveVoteVO> out = new ArrayList<>();
        for (Vote v : ended) {
            ArchiveVoteVO vo = new ArchiveVoteVO();
            vo.setId(v.getId());
            vo.setTitle(v.getTitle());
            vo.setEndTime(v.getEndTime());
            vo.setStatus(v.getStatus());
            vo.setPublicText("已公示");
            TopItem top = topItem(v.getId());
            vo.setTopItemTitle(top.title);
            vo.setTopItemCount(top.count);
            out.add(vo);
        }
        return out;
    }

    public List<HonorRankVO> honorRank(User user) {
        Date now = new Date();
        List<Vote> votes = votesInScope(user);
        List<Vote> ended = votes.stream()
                .filter(v -> v.getEndTime() != null && v.getEndTime().before(now))
                .collect(Collectors.toList());
        Map<String, HonorAgg> map = new HashMap<>();
        for (Vote v : ended) {
            List<VoteItem> items = voteItemMapper.listByVoteId(v.getId());
            List<VoteRecord> records = voteRecordMapper.listByVoteId(v.getId());
            Map<Long, Long> countMap = new HashMap<>();
            for (VoteRecord r : records) {
                countMap.merge(r.getItemId(), 1L, Long::sum);
            }
            for (VoteItem it : items) {
                long c = countMap.getOrDefault(it.getId(), 0L);
                HonorAgg agg = map.computeIfAbsent(it.getTitle(), k -> new HonorAgg(it.getTitle()));
                agg.voteCount += c;
            }
            List<VoteItem> sorted = new ArrayList<>(items);
            sorted.sort((a, b) -> Long.compare(
                    countMap.getOrDefault(b.getId(), 0L),
                    countMap.getOrDefault(a.getId(), 0L)
            ));
            if (!sorted.isEmpty()) {
                VoteItem winner = sorted.get(0);
                HonorAgg agg = map.get(winner.getTitle());
                if (agg != null) {
                    agg.winCount += 1;
                }
            }
        }
        return map.values().stream()
                .sorted((a, b) -> {
                    if (b.voteCount != a.voteCount) {
                        return Long.compare(b.voteCount, a.voteCount);
                    }
                    return Integer.compare(b.winCount, a.winCount);
                })
                .map(a -> {
                    HonorRankVO vo = new HonorRankVO();
                    vo.setTitle(a.title);
                    vo.setVoteCount(a.voteCount);
                    vo.setWinCount(a.winCount);
                    return vo;
                })
                .collect(Collectors.toList());
    }

    public ClassScreenVO classScreen(User user) {
        Date now = new Date();
        long minMs = now.getTime() - 30L * 24 * 60 * 60 * 1000;
        Date minDate = new Date(minMs);
        List<Vote> votes = votesInScope(user);
        List<Vote> inRange = votes.stream()
                .filter(v -> v.getEndTime() != null && v.getEndTime().after(minDate))
                .collect(Collectors.toList());

        ClassScreenVO vo = new ClassScreenVO();
        List<ClassScreenVO.ClassScreenRowVO> rows = new ArrayList<>();
        for (Vote v : inRange) {
            ClassScreenVO.ClassScreenRowVO row = new ClassScreenVO.ClassScreenRowVO();
            row.setVoteId(v.getId());
            row.setTitle(v.getTitle());
            int voted = voteRecordMapper.countDistinctUserByVoteId(v.getId());
            int total = userMapper.countStudentsByClassId(v.getClassId());
            double rate = total > 0 ? Math.round((voted * 10000.0) / total) / 100.0 : 0;
            row.setRate(rate);
            rows.add(row);
        }
        rows.sort(Comparator.comparingDouble(ClassScreenVO.ClassScreenRowVO::getRate).reversed());

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        sdf.setTimeZone(TimeZone.getTimeZone("GMT+8"));
        Map<String, Integer> trendMap = new LinkedHashMap<>();
        for (Vote v : inRange) {
            if (v.getEndTime() == null) {
                continue;
            }
            String d = sdf.format(v.getEndTime());
            trendMap.merge(d, 1, Integer::sum);
        }
        List<String> dates = new ArrayList<>(trendMap.keySet());
        Collections.sort(dates);
        List<Integer> counts = dates.stream().map(trendMap::get).collect(Collectors.toList());

        vo.setTotalVotes(inRange.size());
        if (!rows.isEmpty()) {
            double sum = rows.stream().mapToDouble(ClassScreenVO.ClassScreenRowVO::getRate).sum();
            vo.setAvgRate(Math.round((sum * 100.0) / rows.size()) / 100.0);
            vo.setMaxRate(rows.get(0).getRate());
        } else {
            vo.setAvgRate(0);
            vo.setMaxRate(0);
        }
        vo.setTrendDates(dates);
        vo.setTrendCounts(counts);
        vo.setParticipationRows(rows);
        return vo;
    }

    private static class HonorAgg {
        private final String title;
        private long voteCount;
        private int winCount;

        HonorAgg(String title) {
            this.title = title;
        }
    }

    private static class TopItem {
        private String title = "";
        private long count = 0L;
    }

    private TopItem topItem(Long voteId) {
        TopItem top = new TopItem();
        List<VoteItem> items = voteItemMapper.listByVoteId(voteId);
        List<VoteRecord> records = voteRecordMapper.listByVoteId(voteId);
        Map<Long, Long> countMap = new HashMap<>();
        for (VoteRecord r : records) {
            countMap.merge(r.getItemId(), 1L, Long::sum);
        }
        for (VoteItem it : items) {
            long c = countMap.getOrDefault(it.getId(), 0L);
            if (c > top.count) {
                top.count = c;
                top.title = it.getTitle();
            }
        }
        return top;
    }
}
