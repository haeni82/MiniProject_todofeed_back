package com.ureca.web.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ureca.web.model.UplusException;
import com.ureca.web.model.dto.Comment;
import com.ureca.web.model.dto.FeedPost;
import com.ureca.web.model.service.PostService;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/posts")
@CrossOrigin(origins = "http://localhost:5173")
public class PostController {
	
	@Autowired
	PostService postService;
	
	// 모든 게시글 조회 (댓글 수 포함)
	@GetMapping
	public List<FeedPost> getAllPosts() {
		return postService.getAllPosts();
	}
	
	// 게시글 상세 조회
	@GetMapping("/{postId}")
	public FeedPost getPost(@PathVariable Long postId) {
		return postService.getPostById(postId);
	}
	
	// 게시글 작성
	@PostMapping
	public Map<String, Object> createPost(@RequestBody FeedPost post, HttpServletRequest request) {
		Map<String, Object> response = new HashMap<>();
		try {
			String userEmail = (String) request.getAttribute("userEmail");
			post.setUser_email(userEmail);
			postService.createPost(post);
			response.put("msg", "success");
		} catch (UplusException e) {
			response.put("msg", e.getMessage());
		}
		return response;
	}
	
	// 특정 게시글의 댓글 조회
	@GetMapping("/{postId}/comments")
	public List<Comment> getComments(@PathVariable Long postId) {
		return postService.getCommentsByPostId(postId);
	}
	
	// 댓글 작성
	@PostMapping("/{postId}/comments")
	public Map<String, Object> createComment(@PathVariable Long postId, @RequestBody Comment comment, HttpServletRequest request) {
		Map<String, Object> response = new HashMap<>();
		try {
			String userEmail = (String) request.getAttribute("userEmail");
			comment.setPost_id(postId);
			comment.setUser_email(userEmail);
			postService.createComment(comment);
			response.put("msg", "success");
		} catch (UplusException e) {
			response.put("msg", e.getMessage());
		}
		return response;
	}
}