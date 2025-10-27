package com.ureca.web.model.dao;

import org.apache.ibatis.annotations.Mapper;

import com.ureca.web.model.dto.LoginHistory;

@Mapper
public interface LoginHistoryDao {

	int insertSecurity(LoginHistory loginHistory);

	int updateSecurity(LoginHistory loginHistory);

	// Email로 보안 이력을 조회
	LoginHistory checkSecurity(String email);

}