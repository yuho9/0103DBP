package com.campusmatching.model.dao;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.apache.ibatis.exceptions.PersistenceException;
import org.apache.ibatis.session.SqlSession;

import com.campusmatching.model.domain.Project;
import com.campusmatching.model.domain.ProjectSearchCondition;
import com.campusmatching.model.mapper.MyBatisUtil;
import com.campusmatching.model.mapper.ProjectMapper;

public class ProjectSearchDAO {

    public List<Project> search(ProjectSearchCondition cond) throws SQLException {
        List<String> tags = distinct(cond.getTags(), true);
        List<String> positions = distinct(cond.getPositions(), false);
        List<String> skills = distinct(cond.getSkills(), true);

        try (SqlSession session = MyBatisUtil.openSession()) {
            return session.getMapper(ProjectMapper.class).search(cond, tags, positions, skills);
        } catch (PersistenceException e) {
            throw new SQLException("프로젝트 검색(MyBatis) 중 오류: " + e.getMessage(), e);
        }
    }

    private List<String> distinct(List<String> input, boolean asTag) {
        List<String> result = new ArrayList<>();
        if (input == null) return result;
        for (String v : input) {
            if (v == null || v.trim().isEmpty()) continue;
            String n = asTag ? TagDAO.normalize(v) : v.trim();
            boolean dup = false;
            for (String r : result) if (r.equalsIgnoreCase(n)) dup = true;
            if (!dup) result.add(n);
        }
        List<String> upper = new ArrayList<>();
        for (String r : result) upper.add(r.toUpperCase());
        return upper;
    }
}
