package com.campusmatching.model.dao;

import java.sql.SQLException;

import org.apache.ibatis.exceptions.PersistenceException;
import org.apache.ibatis.session.SqlSession;

import com.campusmatching.model.domain.ProjectDetail;
import com.campusmatching.model.mapper.MyBatisUtil;
import com.campusmatching.model.mapper.ProjectMapper;

public class ProjectDetailMyBatisDAO {

    public ProjectDetail findDetail(
            long projectId, Long userId) throws SQLException {

        try (SqlSession session = MyBatisUtil.openSession()) {

            ProjectMapper mapper =
                    session.getMapper(ProjectMapper.class);

            return mapper.findDetail(projectId, userId);

        } catch (PersistenceException e) {

            throw new SQLException(
                    "프로젝트 상세 조회(MyBatis) 중 오류", e);
        }
    }
}