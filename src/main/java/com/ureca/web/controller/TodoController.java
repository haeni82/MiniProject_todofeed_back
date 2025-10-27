package com.ureca.web.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ureca.web.model.UplusException;
import com.ureca.web.model.dto.Todo;
import com.ureca.web.model.service.TodoService;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/todos")
@CrossOrigin(origins = "http://localhost:5173")
public class TodoController {
	
	@Autowired
	TodoService todoService;
	
	// 모든 할일 조회 (JWT에서 사용자 이메일 추출)
	@GetMapping
	public List<Todo> getAllTodos(HttpServletRequest request) {
		String userEmail = (String) request.getAttribute("userEmail");
		return todoService.getAllTodosByEmail(userEmail);
	}
	
	// 할일 추가
	@PostMapping
	public Map<String, Object> createTodo(@RequestBody Todo todo, HttpServletRequest request) {
		Map<String, Object> response = new HashMap<>();
		try {
			String userEmail = (String) request.getAttribute("userEmail");
			todo.setUser_email(userEmail);
			todoService.createTodo(todo);
			response.put("msg", "success");
		} catch (UplusException e) {
			response.put("msg", e.getMessage());
		}
		return response;
	}
	
	// 할일 수정 (완료 상태 또는 내용 수정)
	@PatchMapping("/{todoId}")
	public Map<String, Object> updateTodo(@PathVariable Long todoId, @RequestBody Map<String, Object> updates) {
		Map<String, Object> response = new HashMap<>();
		try {
			todoService.updateTodo(todoId, updates);
			response.put("msg", "success");
		} catch (UplusException e) {
			response.put("msg", e.getMessage());
		}
		return response;
	}
	
	// 할일 삭제
	@DeleteMapping("/{todoId}")
	public Map<String, Object> deleteTodo(@PathVariable Long todoId) {
		Map<String, Object> response = new HashMap<>();
		try {
			todoService.deleteTodo(todoId);
			response.put("msg", "success");
		} catch (UplusException e) {
			response.put("msg", e.getMessage());
		}
		return response;
	}
}