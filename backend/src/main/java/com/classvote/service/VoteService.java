package com.classvote.service;

import com.classvote.entity.Vote;
import com.classvote.entity.VoteItem;

import java.util.List;

public interface VoteService {

    void createVoteWithItems(Vote vote, List<VoteItem> items);

    void updateVoteWithItems(Vote vote, List<VoteItem> items);

    Vote findById(Long id);

    List<Vote> listByClassId(Long classId);

    List<Vote> listAll();

    void deleteVote(Long id);
}

