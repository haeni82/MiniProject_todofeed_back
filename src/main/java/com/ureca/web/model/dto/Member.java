package com.ureca.web.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Member {

	// DB PK이자 로그인 식별자 (Email이 곧 ID 역할)
	private String email;

	// 비밀번호 (해시값 저장)
	private String pw;

	// 사용자 이름 (Username)
	private String name;
}