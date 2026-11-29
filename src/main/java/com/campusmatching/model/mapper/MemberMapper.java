package com.campusmatching.model.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.campusmatching.model.domain.MemberSummary;

/** 팀원 탐색(목록·검색) SQL 은 MemberMapper.xml 에 있다 */
public interface MemberMapper {

    /**
     * 팀원 찾기 (검색어 + 희망 포지션 + 희망 프로젝트 + 기술 태그 + 내 스크랩만).
     * 값이 없는(null) 조건은 XML 의 if 로 빠진다.
     *
     * @param kw         닉네임/희망 포지션/희망 프로젝트/기술 검색어 (없으면 null)
     * @param position   희망 포지션 (없으면 null)
     * @param project    희망 프로젝트 (없으면 null)
     * @param tags       선택한 기술 태그 (대문자, 모두 가진 회원)
     * @param scrappedBy "내가 스크랩한 팀원만 보기"일 때 로그인한 회원 번호 (없으면 null)
     */
    List<MemberSummary> search(@Param("kw") String kw,
                               @Param("position") String position,
                               @Param("project") String project,
                               @Param("tags") List<String> tags,
                               @Param("scrappedBy") Long scrappedBy);
}
