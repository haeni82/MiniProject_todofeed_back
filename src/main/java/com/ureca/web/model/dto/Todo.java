package com.ureca.web.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Todo {
	private Long todo_id;
	private String user_email;
	private String content;
	private Boolean is_done;
	private String todo_date; // "YYYY-MM-DD" 형식
}