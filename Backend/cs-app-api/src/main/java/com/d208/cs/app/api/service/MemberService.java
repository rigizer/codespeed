package com.d208.cs.app.api.service;

import com.d208.cs.app.api.dto.DataResponseDTO;
import com.d208.cs.app.api.dto.auth.LoginResponseDTO;
import com.d208.cs.app.api.dto.request.logout.LogoutRequestDTO;
import com.d208.cs.app.api.dto.request.login.LoginRequestDTO;
import com.d208.cs.app.api.dto.request.member.ProfileRequestDTO;
import com.d208.cs.app.api.dto.response.member.MemberInfoResponseDTO;
import com.d208.cs.common.entity.member.Member;
import com.d208.cs.common.type.Provider;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.multipart.MultipartFile;

public interface MemberService {

    DataResponseDTO<LoginResponseDTO> kakaoLogin(LoginRequestDTO loginRequestDTO);
    DataResponseDTO<LoginResponseDTO> googleLogin(LoginRequestDTO loginRequestDTO);
    DataResponseDTO<Boolean> logout(Member member, String accessToken, LogoutRequestDTO logoutReqDto);
    UserDetails loadUserByUsername(String email, Provider provider) throws UsernameNotFoundException;
    DataResponseDTO<Boolean> checkNicknameDuplicate(String nickname);
    DataResponseDTO<Boolean> changeProfile(Member member, MultipartFile profileImg, ProfileRequestDTO profileRequestDTO);
    DataResponseDTO<MemberInfoResponseDTO> getMemberInfo(Member member);
    DataResponseDTO<Integer> withdrawal(Member member, String accessToken);
}
