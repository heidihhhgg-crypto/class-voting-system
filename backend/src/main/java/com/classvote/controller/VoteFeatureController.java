package com.classvote.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.classvote.common.ApiResponse;
import com.classvote.dto.ArchiveVoteVO;
import com.classvote.dto.ClassScreenVO;
import com.classvote.dto.FeedbackSubmitRequest;
import com.classvote.dto.HonorRankVO;
import com.classvote.dto.VoteFeedbackVO;
import com.classvote.dto.WordCloudItem;
import com.classvote.entity.User;
import com.classvote.service.UserService;
import com.classvote.service.VoteFeatureService;
import com.github.pagehelper.PageInfo;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.net.URLEncoder;
import java.util.List;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

/**
 * 学生反馈、历史归档汇总、荣誉排名、班级大屏汇总
 */
@RestController
@RequestMapping("/api/vote")
@Validated
public class VoteFeatureController {

    @Resource
    private UserService userService;

    @Resource
    private VoteFeatureService voteFeatureService;

    @PostMapping("/feedback")
    public ApiResponse<Void> submitFeedback(@RequestBody @Valid FeedbackSubmitRequest req) {
        Long userId = StpUtil.getLoginIdAsLong();
        try {
            voteFeatureService.submitFeedback(userId, req);
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(404, e.getMessage());
        } catch (IllegalStateException e) {
            return ApiResponse.error(403, e.getMessage());
        }
        return ApiResponse.success(null);
    }

    @GetMapping("/feedback/list")
    public ApiResponse<PageInfo<VoteFeedbackVO>> feedbackList(@RequestParam(defaultValue = "1") int pageNum,
                                                   @RequestParam(defaultValue = "20") int pageSize,
                                                   @RequestParam(required = false) Long voteId) {
        Long userId = StpUtil.getLoginIdAsLong();
        User user = userService.findById(userId);
        return ApiResponse.success(voteFeatureService.pageFeedback(user, pageNum, pageSize, voteId));
    }

    @GetMapping("/feedback/wordcloud")
    public ApiResponse<List<WordCloudItem>> feedbackWordCloud() {
        Long userId = StpUtil.getLoginIdAsLong();
        User user = userService.findById(userId);
        return ApiResponse.success(voteFeatureService.wordCloud(user));
    }

    @PostMapping("/feedback/delete/{id}")
    public ApiResponse<Void> deleteFeedback(@PathVariable Long id) {
        Long userId = StpUtil.getLoginIdAsLong();
        User user = userService.findById(userId);
        try {
            voteFeatureService.deleteFeedback(user, id);
            return ApiResponse.success(null);
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(404, e.getMessage());
        } catch (IllegalStateException e) {
            return ApiResponse.error(403, e.getMessage());
        }
    }

    @GetMapping("/feedback/export")
    public void exportFeedback(HttpServletResponse response) {
        Long userId = StpUtil.getLoginIdAsLong();
        User user = userService.findById(userId);
        List<VoteFeedbackVO> list = voteFeatureService.feedbackForExport(user);
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("反馈记录");
            int rowIdx = 0;
            Row head = sheet.createRow(rowIdx++);
            head.createCell(0).setCellValue("关联投票");
            head.createCell(1).setCellValue("反馈内容");
            head.createCell(2).setCellValue("提交人");
            head.createCell(3).setCellValue("提交时间");
            for (VoteFeedbackVO v : list) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(v.getVoteTitle() == null ? "" : v.getVoteTitle());
                row.createCell(1).setCellValue(v.getContent() == null ? "" : v.getContent());
                row.createCell(2).setCellValue(v.getUserName() == null ? "" : v.getUserName());
                row.createCell(3).setCellValue(v.getCreateTime() == null ? "" :
                        new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(v.getCreateTime()));
            }
            String fileName = URLEncoder.encode("vote_feedback.xlsx", "UTF-8");
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment;filename=" + fileName);
            workbook.write(response.getOutputStream());
        } catch (Exception e) {
            throw new RuntimeException("导出反馈失败", e);
        }
    }

    @GetMapping("/summary/archive")
    public ApiResponse<List<ArchiveVoteVO>> summaryArchive() {
        Long userId = StpUtil.getLoginIdAsLong();
        User user = userService.findById(userId);
        return ApiResponse.success(voteFeatureService.archive(user));
    }

    @GetMapping("/summary/honor-rank")
    public ApiResponse<List<HonorRankVO>> summaryHonorRank() {
        Long userId = StpUtil.getLoginIdAsLong();
        User user = userService.findById(userId);
        return ApiResponse.success(voteFeatureService.honorRank(user));
    }

    @GetMapping("/summary/class-screen")
    public ApiResponse<ClassScreenVO> summaryClassScreen() {
        Long userId = StpUtil.getLoginIdAsLong();
        User user = userService.findById(userId);
        return ApiResponse.success(voteFeatureService.classScreen(user));
    }
}
