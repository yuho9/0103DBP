package com.campusmatching.model.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.campusmatching.model.domain.Project;
import com.campusmatching.model.domain.ProjectDetail;
import com.campusmatching.model.domain.ProjectSearchCondition;

public interface ProjectMapper {

    List<Project> search(
        @Param("c") ProjectSearchCondition c,
        @Param("tags") List<String> tags,
        @Param("positions") List<String> positions,
        @Param("skills") List<String> skills
    );

    ProjectDetail findDetail(
        @Param("projectId") long projectId,
        @Param("userId") Long userId
    );
}