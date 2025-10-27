package com.ureca.web.model.dao;

import org.apache.ibatis.annotations.Mapper;

import com.ureca.web.model.dto.SaltInfo;

@Mapper
public interface SaltDao {

	// 회원가입 시 Email과 Salt를 저장
	public void insertSalt(SaltInfo saltInfo);

	// 로그인 시 Email로 Salt를 조회
	public SaltInfo selectSalt(String email);
}
