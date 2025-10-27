package com.ureca.web.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Comment {
	private Long comment_id;
	private Long post_id;
	private String user_email;
	private String content;
	private String created_at;
}