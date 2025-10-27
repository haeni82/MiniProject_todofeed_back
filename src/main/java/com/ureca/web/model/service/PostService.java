package com.ureca.web.model.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ureca.web.model.UplusException;
import com.ureca.web.model.dao.PostDao;
import com.ureca.web.model.dto.Comment;
import com.ureca.web.model.dto.FeedPost;

@Service
public class PostService {
	
	@Autowired
	PostDao postDao;
	
	// 모든 게시글 조회 (댓글 수 포함)
	public List<FeedPost> getAllPosts() {
		return postDao.findAllPosts();
	}
	
	// 게시글 상세 조회
	public FeedPost getPostById(Long postId) {
		return postDao.findPostById(postId);
	}
	
	// 게시글 작성
	@Transactional(rollbackFor = Exception.class)
	public void createPost(FeedPost post) throws UplusException {
		try {
			postDao.insertPost(post);
		} catch (Exception e) {
			e.printStackTrace();
			throw new UplusException("게시글 작성에 실패했습니다.");
		}
	}
	
	// 특정 게시글의 댓글 조회
	public List<Comment> getCommentsByPostId(Long postId) {
		return postDao.findCommentsByPostId(postId);
	}
	
	// 댓글 작성
	@Transactional(rollbackFor = Exception.class)
	public void createComment(Comment comment) throws UplusException {
		try {
			postDao.insertComment(comment);
		} catch (Exception e) {
			e.printStackTrace();
			throw new UplusException("댓글 작성에 실패했습니다.");
		}
	}
}