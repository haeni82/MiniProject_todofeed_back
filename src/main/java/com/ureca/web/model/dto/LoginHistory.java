package com.ureca.web.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginHistory {
	// 식별자로 Email 사용
	private String email;
	private Date lastFailedLogin;
	private Date lastSuccessedLogin;
	private int retry;
	private String clientIp;
}
