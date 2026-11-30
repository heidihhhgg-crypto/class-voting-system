package com.classvote.mapper;

import com.classvote.entity.Notice;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface NoticeMapper {

    int insert(Notice notice);

    List<Notice> listLatest();

    int deleteById(Long id);
}

