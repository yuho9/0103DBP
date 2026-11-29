package com.campusmatching.model.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.campusmatching.model.domain.MemberSummary;

public interface MemberMapper {

    List<MemberSummary> search(@Param("kw") String kw,
                               @Param("position") String position,
                               @Param("project") String project,
                               @Param("tags") List<String> tags,
                               @Param("scrappedBy") Long scrappedBy);
}
