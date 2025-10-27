package com.ureca.web.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FeedPost {
	private Long post_id;
	private String user_email;
	private String title;
	private String content;
	private String created_at;
	private Integer commentCount; // 댓글 수
}