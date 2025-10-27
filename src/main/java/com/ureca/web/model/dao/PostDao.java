package com.ureca.web.model.dao;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import com.ureca.web.model.dto.Comment;
import com.ureca.web.model.dto.FeedPost;

@Mapper
public interface PostDao {
	List<FeedPost> findAllPosts();
	FeedPost findPostById(Long postId);
	void insertPost(FeedPost post);
	List<Comment> findCommentsByPostId(Long postId);
	void insertComment(Comment comment);
}