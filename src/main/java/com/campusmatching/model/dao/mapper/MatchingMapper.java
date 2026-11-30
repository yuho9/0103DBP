package com.campusmatching.model.dao.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.campusmatching.model.domain.MatchingSummary;

public interface MatchingMapper {
    List<MatchingSummary> findApplicants(@Param("userId") long userId);
    List<MatchingSummary> findAppliedProjects(@Param("userId") long userId);
}
