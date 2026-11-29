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

/**
 * 팀원 탐색(목록·검색)을 MyBatis 로 처리하는 DAO.
 * 팀원 상세 조회·스크랩 등은 기존 JDBC DAO(MemberSearchDAO, MemberScrapDAO)가 그대로 맡는다 (JDBC + MyBatis 병행).
 * 검색 결과는 MemberSearchDAO.search 와 같다.
 */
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

    /** 기술 태그 정리 (TagDAO.normalize 규칙, 대소문자 무시 중복 제거) 후 대문자로 변환 */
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
