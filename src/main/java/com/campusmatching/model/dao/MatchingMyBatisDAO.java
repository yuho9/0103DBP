package com.campusmatching.model.dao;

import java.io.IOException;
import java.io.Reader;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import org.apache.ibatis.exceptions.PersistenceException;
import org.apache.ibatis.io.Resources;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.session.SqlSessionFactoryBuilder;

import com.campusmatching.model.dao.mapper.MatchingMapper;
import com.campusmatching.model.domain.MatchingSummary;
import com.campusmatching.model.service.ConnectionManager;

public class MatchingMyBatisDAO {
    private final ConnectionManager connectionManager = new ConnectionManager();
    private static SqlSessionFactory sqlSessionFactory;

    // 기존 ConnectionManager의 DB 접속을 재사용하므로 XML에 비밀번호를 적지 않는다.
    private static synchronized SqlSessionFactory getSqlSessionFactory() throws SQLException {
        if (sqlSessionFactory == null) {
            try (Reader reader = Resources.getResourceAsReader("matching-mybatis-config.xml")) {
                sqlSessionFactory = new SqlSessionFactoryBuilder().build(reader);
            } catch (IOException | PersistenceException e) {
                throw new SQLException("MyBatis 설정을 읽을 수 없습니다.", e);
            }
        }
        return sqlSessionFactory;
    }

    public List<MatchingSummary> findApplicants(long userId) throws SQLException {
        SqlSessionFactory factory = getSqlSessionFactory();
        try (Connection conn = connectionManager.getConnection();
             SqlSession session = factory.openSession(conn)) {
            MatchingMapper mapper = session.getMapper(MatchingMapper.class);
            return mapper.findApplicants(userId);
        } catch (PersistenceException e) {
            throw new SQLException("지원자 목록 조회 실패", e);
        }
    }

    public List<MatchingSummary> findAppliedProjects(long userId) throws SQLException {
        SqlSessionFactory factory = getSqlSessionFactory();
        try (Connection conn = connectionManager.getConnection();
             SqlSession session = factory.openSession(conn)) {
            MatchingMapper mapper = session.getMapper(MatchingMapper.class);
            return mapper.findAppliedProjects(userId);
        } catch (PersistenceException e) {
            throw new SQLException("지원한 프로젝트 조회 실패", e);
        }
    }
}
