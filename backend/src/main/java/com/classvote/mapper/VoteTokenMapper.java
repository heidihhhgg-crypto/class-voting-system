package com.classvote.mapper;

import com.classvote.entity.VoteToken;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;

@Mapper
public interface VoteTokenMapper {
    int insert(VoteToken token);

    VoteToken findValidToken(@Param("voteId") Long voteId,
                               @Param("userId") Long userId,
                               @Param("tokenHash") String tokenHash,
                               @Param("now") Date now);

    int updateFingerprint(@Param("id") Long id, @Param("fingerprintHash") String fingerprintHash);

    int setCaptcha(@Param("id") Long id,
                    @Param("captchaQuestion") String captchaQuestion,
                    @Param("captchaAnswerHash") String captchaAnswerHash,
                    @Param("captchaExpiresAt") Date captchaExpiresAt);

    VoteToken findActiveCaptcha(@Param("id") Long id, @Param("now") Date now);

    int markUsed(@Param("id") Long id, @Param("usedAt") Date usedAt);

    int clearCaptcha(@Param("id") Long id);

    int countUsedByFingerprintSince(@Param("voteId") Long voteId,
                                      @Param("fingerprintHash") String fingerprintHash,
                                      @Param("since") Date since);
}

