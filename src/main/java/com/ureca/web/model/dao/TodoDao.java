package com.ureca.web.model.dao;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;

import com.ureca.web.model.dto.Todo;

@Mapper
public interface TodoDao {
	List<Todo> findAllByEmail(String userEmail);
	void insertTodo(Todo todo);
	void updateTodo(Map<String, Object> updates);
	void deleteTodo(Long todoId);
}