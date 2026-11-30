package com.classvote.service.impl;

import com.classvote.entity.Vote;
import com.classvote.entity.VoteItem;
import com.classvote.mapper.VoteItemMapper;
import com.classvote.mapper.VoteMapper;
import com.classvote.service.VoteService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

@Service
public class VoteServiceImpl implements VoteService {

    @Resource
    private VoteMapper voteMapper;

    @Resource
    private VoteItemMapper voteItemMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createVoteWithItems(Vote vote, List<VoteItem> items) {
        // 防止 NOT NULL 字段传 null，使用后端默认值
        if (vote.getIsAnonymous() == null) vote.setIsAnonymous(Boolean.TRUE);
        if (vote.getAllowRepeat() == null) vote.setAllowRepeat(Boolean.FALSE);
        if (vote.getShowRealtime() == null) vote.setShowRealtime(Boolean.TRUE);
        if (vote.getNeedItemAudit() == null) vote.setNeedItemAudit(Boolean.FALSE);
        if (vote.getStatus() == null) vote.setStatus(0); // 0 未开始
        // is_top 数据库为 NOT NULL，若前端未传则默认不置顶
        if (vote.getIsTop() == null) vote.setIsTop(Boolean.FALSE);
        voteMapper.insert(vote);
        if (items != null) {
            int order = 1;
            for (VoteItem item : items) {
                item.setVoteId(vote.getId());
                if (item.getOrderNo() == null) {
                    item.setOrderNo(order++);
                }
                if (item.getStatus() == null) {
                    item.setStatus(1);
                }
                voteItemMapper.insert(item);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateVoteWithItems(Vote vote, List<VoteItem> items) {
        // 先读取数据库中的原始记录，用于填充不能为空但前端未传的字段
        Vote db = voteMapper.findById(vote.getId());
        if (db != null) {
            if (vote.getCreateBy() == null) {
                vote.setCreateBy(db.getCreateBy());
            }
            if (vote.getClassId() == null) {
                vote.setClassId(db.getClassId());
            }
            if (vote.getIsTop() == null) {
                vote.setIsTop(db.getIsTop());
            }
            if (vote.getStatus() == null) {
                vote.setStatus(db.getStatus());
            }
        }
        if (vote.getIsAnonymous() == null) vote.setIsAnonymous(Boolean.TRUE);
        if (vote.getAllowRepeat() == null) vote.setAllowRepeat(Boolean.FALSE);
        if (vote.getShowRealtime() == null) vote.setShowRealtime(Boolean.TRUE);
        if (vote.getNeedItemAudit() == null) vote.setNeedItemAudit(Boolean.FALSE);
        // 先更新投票本身的信息
        voteMapper.update(vote);
        // 如果前端没有传评比项列表，说明本次编辑只修改投票基础信息，保留原有评比项
        if (items != null && !items.isEmpty()) {
            // 仅在明确传入评比项列表时，才整体重置评比项
            voteItemMapper.deleteByVoteId(vote.getId());
            int order = 1;
            for (VoteItem item : items) {
                item.setVoteId(vote.getId());
                if (item.getOrderNo() == null) {
                    item.setOrderNo(order++);
                }
                if (item.getStatus() == null) {
                    item.setStatus(1);
                }
                voteItemMapper.insert(item);
            }
        }
    }

    @Override
    public Vote findById(Long id) {
        return voteMapper.findById(id);
    }

    @Override
    public List<Vote> listByClassId(Long classId) {
        return voteMapper.listByClassId(classId);
    }

    @Override
    public List<Vote> listAll() {
        return voteMapper.findAll();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteVote(Long id) {
        voteItemMapper.deleteByVoteId(id);
        voteMapper.deleteById(id);
    }
}

