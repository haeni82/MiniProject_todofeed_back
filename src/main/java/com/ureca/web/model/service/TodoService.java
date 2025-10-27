package com.ureca.web.model.service;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ureca.web.model.UplusException;
import com.ureca.web.model.dao.TodoDao;
import com.ureca.web.model.dto.Todo;

@Service
public class TodoService {
	
	@Autowired
	TodoDao todoDao;
	
	// 사용자의 모든 할일 조회
	public List<Todo> getAllTodosByEmail(String userEmail) {
		return todoDao.findAllByEmail(userEmail);
	}
	
	// 할일 추가
	@Transactional(rollbackFor = Exception.class)
	public void createTodo(Todo todo) throws UplusException {
		try {
			todoDao.insertTodo(todo);
		} catch (Exception e) {
			e.printStackTrace();
			throw new UplusException("할일 추가에 실패했습니다.");
		}
	}
	
	// 할일 수정
	@Transactional(rollbackFor = Exception.class)
	public void updateTodo(Long todoId, Map<String, Object> updates) throws UplusException {
		try {
			updates.put("todo_id", todoId);
			todoDao.updateTodo(updates);
		} catch (Exception e) {
			e.printStackTrace();
			throw new UplusException("할일 수정에 실패했습니다.");
		}
	}
	
	// 할일 삭제
	@Transactional(rollbackFor = Exception.class)
	public void deleteTodo(Long todoId) throws UplusException {
		try {
			todoDao.deleteTodo(todoId);
		} catch (Exception e) {
			e.printStackTrace();
			throw new UplusException("할일 삭제에 실패했습니다.");
		}
	}
}