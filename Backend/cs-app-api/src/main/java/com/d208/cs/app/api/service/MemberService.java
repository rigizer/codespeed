package com.d208.cs.app.api.service;

import com.d208.cs.app.api.dto.DataResponseDTO;
import com.d208.cs.app.api.dto.request.logout.LogoutRequestDTO;
import com.d208.cs.app.api.dto.request.login.LoginRequestDTO;
import com.d208.cs.app.api.dto.request.member.ProfileRequestDTO;
import com.d208.cs.common.entity.member.Member;
import com.d208.cs.common.type.Provider;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.multipart.MultipartFile;

public interface MemberService {

    DataResponseDTO<?> kakaoLogin(LoginRequestDTO loginRequestDTO);
    DataResponseDTO<?> googleLogin(LoginRequestDTO loginRequestDTO);
    DataResponseDTO<?> logout(Member member, String accessToken, LogoutRequestDTO logoutReqDto);
    UserDetails loadUserByUsername(String email, Provider provider) throws UsernameNotFoundException;
    DataResponseDTO<?> checkNicknameDuplicate(String nickname);
    DataResponseDTO<?> changeProfile(Member member, MultipartFile profileImg, ProfileRequestDTO profileRequestDTO);
    DataResponseDTO<?> getMemberInfo(Member member);
    DataResponseDTO<?> withdrawal(Member member, String accessToken);
}
