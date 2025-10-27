package com.ureca.web.model.service;

import java.util.Date;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ureca.web.model.UplusException;
import com.ureca.web.model.dao.LoginHistoryDao;
import com.ureca.web.model.dao.MemberDao;
import com.ureca.web.model.dao.SaltDao;
import com.ureca.web.model.dto.LoginHistory;
import com.ureca.web.model.dto.Member;
import com.ureca.web.model.dto.SaltInfo;
import com.ureca.web.util.OpenCrypt;

@Service
public class MemberService {
	
	@Autowired
	MemberDao memberDao;
	
	@Autowired
	SaltDao saltDao;
	
	@Autowired
	LoginHistoryDao loginHistoryDao;

	// 회원가입
	@Transactional(rollbackFor = Exception.class)
	public void registerMember(Member member) throws UplusException {
	    try {
	        // 1. Email 중복 체크 (DB에 저장하기 전에 명시적으로 체크)
	        if (memberDao.findByEmail(member.getEmail()) != null) {
	            throw new UplusException("이미 등록된 이메일입니다.");
	        }
	        
	        // 2. Salt 생성 (먼저 생성만 함)
	        String salt = UUID.randomUUID().toString();
	        
	        // 3. 비밀번호 암호화 및 DTO 업데이트
	        String pwdHash = OpenCrypt.byteArrayToHex(OpenCrypt.getSHA256(member.getPw(), salt));
	        member.setPw(pwdHash);
	        
	        // 4. DB에 회원 등록 (먼저 member 테이블에 insert)
	        memberDao.registerMember(member);
	        
	        // 5. Salt 저장 (member가 먼저 저장된 후에 saltInfo insert)
	        SaltInfo saltInfo = new SaltInfo(member.getEmail(), salt); 
	        saltDao.insertSalt(saltInfo);
	        
	    } catch(DuplicateKeyException e) {
	        throw new UplusException("id나 email이 이미 사용중입니다");
	    } catch(Exception e) {
	        e.printStackTrace();
	        throw new UplusException("잠시 후 다시 시도해 주세요");
	    }
	}
	
	//유플러스 id로 로그인
		public Member upidLogin(Member m) throws UplusException {	
			String userEmail = m.getEmail();
			
			try {
				// 1. 로그인 이력 확인 및 락아웃 여부 검증
				LoginHistory loginHistory = loginHistoryDao.checkSecurity(userEmail);
				System.out.println(loginHistory);
				
				// 현재 시간을 기록하여 락아웃 시간과 비교합니다.
				long currentTimeMillis = System.currentTimeMillis();
				Date currentDate = new Date(currentTimeMillis);
				
				if (loginHistory != null) {
					// 실패 횟수가 3회 이상이고, 마지막 실패로부터 30초가 지나지 않았다면 락아웃
					if (loginHistory.getRetry() >= 3) {
						// Date 객체를 long으로 변환하여 시간 비교 (밀리초 단위)
						long lastFailedTimeMillis = loginHistory.getLastFailedLogin().getTime(); 
						if ((currentTimeMillis - lastFailedTimeMillis) < 30 * 1000) { // 30초 = 30 * 1000 밀리초
							throw new UplusException("로그인 3회 실패로 인해 30초간 계정이 잠금되었습니다. 잠시 후 다시 시도해주세요.");
						} else {
							// 30초 락아웃 시간이 지났으므로 실패 횟수 초기화 후 로그인 재시도 허용
							loginHistory.setRetry(0);
							loginHistory.setLastFailedLogin(null); // 락아웃 해제 후 실패 시간 초기화
							loginHistoryDao.updateSecurity(loginHistory); // DB 업데이트
						}
					}
				} else {
					// 처음 시도하는 userId이거나 기록이 없는 경우 새로운 로그인 이력 객체 생성
					loginHistory = new LoginHistory();
					loginHistory.setEmail(userEmail);
					loginHistory.setRetry(0);
					// IP 주소는 로그인 시도 시점의 정보를 받아와 설정해야 합니다. (여기서는 예시로 "127.0.0.1" 사용)
					// 실제 구현에서는 HttpServletRequest 등으로부터 클라이언트 IP를 받아와야 합니다.
					//loginHistory.setClientIp("127.0.0.1"); 
				}

				// 2. Salt를 이용하여 비밀번호 해시 생성 및 로그인 시도
				SaltInfo saltInfo = saltDao.selectSalt(userEmail);
				if (saltInfo == null) {
					// Salt 정보가 없으면 등록되지 않은 사용자이거나 문제가 있는 경우
					throw new UplusException("아이디 또는 비밀번호가 일치하지 않습니다.");
				}
				
				byte[] pwdHash = OpenCrypt.getSHA256(m.getPw(), saltInfo.getSalt());
				String pwdHashHex = OpenCrypt.byteArrayToHex(pwdHash);
				m.setPw(pwdHashHex);
				
				Member loggedInMember = memberDao.login(m); // 실제 로그인 시도
				
				// 3. 로그인 결과에 따른 이력 업데이트
				if (loggedInMember != null) { // 로그인 성공
					loginHistory.setLastSuccessedLogin(currentDate);
					loginHistory.setLastFailedLogin(null); // 성공했으므로 실패 이력 초기화
					loginHistory.setRetry(0); // 성공했으므로 실패 횟수 초기화
					
					if (loginHistoryDao.checkSecurity(userEmail) != null) {
						loginHistoryDao.updateSecurity(loginHistory);
					} else {
						loginHistoryDao.insertSecurity(loginHistory);
					}
					
					return loggedInMember;
				} else { // 로그인 실패
					loginHistory.setLastFailedLogin(currentDate); // 현재 시간을 마지막 실패 시간으로 기록
					loginHistory.setRetry(loginHistory.getRetry() + 1); // 실패 횟수 증가
					loginHistory.setLastSuccessedLogin(null); // 실패했으므로 성공 이력 초기화
					
					if (loginHistoryDao.checkSecurity(userEmail) != null) {
						loginHistoryDao.updateSecurity(loginHistory);
					} else {
						loginHistoryDao.insertSecurity(loginHistory);
					}
					throw new UplusException("아이디 또는 비밀번호가 일치하지 않습니다.");
				}
			} catch (UplusException e) {
				throw e; // 이미 발생한 UplusException은 그대로 전달
			} catch (Exception e) {
				e.printStackTrace();
				throw new UplusException("로그인 중 오류가 발생했습니다. 잠시 후 다시 시도해 주세요.");
			}
		}
		
	}
















