package com.campusmatching.model.dao;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.apache.ibatis.exceptions.PersistenceException;
import org.apache.ibatis.session.SqlSession;

import com.campusmatching.model.domain.MemberSearchCondition;
import com.campusmatching.model.domain.MemberSummary;
import com.campusmatching.model.mapper.MemberMapper;
import com.campusmatching.model.mapper.MyBatisUtil;

public class MemberSearchMyBatisDAO {

    public List<MemberSummary> search(MemberSearchCondition cond) throws SQLException {
        List<String> tags = distinctTags(cond.getTags());

        try (SqlSession session = MyBatisUtil.openSession()) {
            return session.getMapper(MemberMapper.class).search(
                    blankToNull(cond.getKeyword()),
                    blankToNull(cond.getPosition()),
                    blankToNull(cond.getProject()),
                    tags,
                    cond.getScrappedByUserId());
        } catch (PersistenceException e) {
            throw new SQLException("팀원 검색(MyBatis) 중 오류: " + e.getMessage(), e);
        }
    }

    private String blankToNull(String s) {
        return (s == null || s.trim().isEmpty()) ? null : s.trim();
    }

    private List<String> distinctTags(List<String> input) {
        List<String> result = new ArrayList<>();
        if (input == null) return result;
        for (String t : input) {
            String n = TagDAO.normalize(t);
            boolean dup = false;
            for (String r : result) if (r.equalsIgnoreCase(n)) dup = true;
            if (!dup) result.add(n);
        }
        List<String> upper = new ArrayList<>();
        for (String r : result) upper.add(r.toUpperCase());
        return upper;
    }
}
