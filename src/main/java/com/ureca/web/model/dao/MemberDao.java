package com.ureca.web.model.dao;

import org.apache.ibatis.annotations.Mapper;

import com.ureca.web.model.dto.Member;

@Mapper
public interface MemberDao {

	// 회원가입: Member 객체를 받아 DB에 저장 (Email이 PK)
	public void registerMember(Member member);

	// 로그인: Email과 암호화된 PW가 일치하는 회원을 조회
	public Member login(Member m);

	// Email 중복 체크 및 정보 조회를 위한 메서드
	public Member findByEmail(String email);

}
