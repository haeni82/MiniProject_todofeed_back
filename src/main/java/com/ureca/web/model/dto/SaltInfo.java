package com.ureca.web.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SaltInfo {

	// SaltInfo의 PK이자 FK (Email 사용)
	private String email, salt;
}
