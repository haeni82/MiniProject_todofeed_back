package com.ureca.web.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.ureca.web.model.UplusException;
import com.ureca.web.model.dto.Member;
import com.ureca.web.model.service.MemberService;
import com.ureca.web.util.JwtTokenProvider;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@RestController
public class LoginController {
	
	@Autowired
	MemberService memberService;
	
	@PostMapping("/login")
	public Map<String, Object> upidTokenLogin(@RequestBody Member m, HttpServletRequest request) {
		System.out.println(m);
		
		Map<String ,Object> response =new HashMap();
		try {
			Member mem=memberService.upidLogin(m);
			
			if(mem!=null) {
				//jwt 발급
				String jwt=JwtTokenProvider.createToken("email", m.getEmail());
				response.put("msg", "success");
				response.put("jwt", jwt);
			}else {//login fail
				response.put("msg", "id와 pw를 확인해주세요");
			}
		}catch(UplusException e) {
			response.put("msg", e.getMessage());
		}
		
		return response;
		
	}
	
	@GetMapping("/verify-token")
	public Map<String, Object> verifyToken(HttpServletRequest request) {
	    Map<String, Object> response = new HashMap<>();
	    
	    // JwtAuthFilter에서 이미 검증하고 userEmail을 설정했으므로
	    // 여기 도달했다면 토큰이 유효하다는 의미입니다.
	    String userEmail = (String) request.getAttribute("userEmail");
	    
	    if (userEmail != null) {
	        response.put("msg", "success");
	        response.put("email", userEmail);
	    } else {
	        response.put("msg", "invalid token");
	    }
	    
	    return response;
	}
	

}






