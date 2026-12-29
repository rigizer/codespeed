package com.d208.cs.app.api.controller.member;

import com.d208.cs.app.api.dto.request.logout.LogoutRequestDTO;
import com.d208.cs.app.api.service.jwt.JwtService;
import com.d208.cs.app.api.config.jwt.BearerToken;
import com.d208.cs.app.api.dto.DataResponseDTO;
import com.d208.cs.app.api.dto.auth.LoginResponseDTO;
import com.d208.cs.app.api.dto.auth.MemberDetails;
import com.d208.cs.app.api.dto.request.login.LoginRequestDTO;
import com.d208.cs.app.api.dto.request.member.ProfileRequestDTO;
import com.d208.cs.app.api.dto.response.member.MemberInfoResponseDTO;
import com.d208.cs.app.api.service.MemberService;
import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;


@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/members")
public class MemberController implements MemberApi {

    private final MemberService memberService;
    private final JwtService jwtService;

    @Override
    @PostMapping("/kakao-login")
    public DataResponseDTO<LoginResponseDTO> kakaoLogin(@Valid @RequestBody LoginRequestDTO loginRequestDTO) {
        return memberService.kakaoLogin(loginRequestDTO);
    }

    @Override
    @PostMapping("/google-login")
    public DataResponseDTO<LoginResponseDTO> googleLogin(@Valid @RequestBody LoginRequestDTO loginRequestDTO) {
        return memberService.googleLogin(loginRequestDTO);
    }

    @Override
    @GetMapping("/nickname/{nickname}/exists")
    public DataResponseDTO<Boolean> checkNickname(@PathVariable String nickname) {
        return memberService.checkNicknameDuplicate(nickname);
    }

    @Override
    @PutMapping(value = "/profile", consumes = {MediaType.MULTIPART_FORM_DATA_VALUE, MediaType.APPLICATION_JSON_VALUE}, produces = MediaType.APPLICATION_JSON_VALUE)
    public DataResponseDTO<Boolean> changeProfile
            (@AuthenticationPrincipal MemberDetails memberDetails,
             @RequestPart(value = "profileImg", required = false) MultipartFile profileImg,
             @RequestPart(value = "profileRequestDTO") ProfileRequestDTO profileRequestDTO) {
        return memberService.changeProfile(memberDetails.getMember(), profileImg, profileRequestDTO);
    }

    @Override
    @GetMapping("/reissue")
    public DataResponseDTO<LoginResponseDTO> reissue(
            HttpServletRequest request,
            @AuthenticationPrincipal MemberDetails memberDetails
    ) {
        return jwtService.reissueAtk(memberDetails.getMember(), BearerToken.from(request));
    }

    @Override
    @PostMapping("/logout")
    public DataResponseDTO<Boolean> logout(
            HttpServletRequest request,
            @AuthenticationPrincipal MemberDetails memberDetails,
            @RequestBody LogoutRequestDTO logoutRequestDTO
            )  {
        return memberService.logout(memberDetails.getMember(), BearerToken.from(request), logoutRequestDTO);
    }

    @Override
    @GetMapping("/info")
    public DataResponseDTO<MemberInfoResponseDTO> getMemberInfo(@AuthenticationPrincipal MemberDetails memberDetails) {
        return memberService.getMemberInfo(memberDetails.getMember());
    }

    @Override
    @DeleteMapping("/withdrawal")
    public DataResponseDTO<Integer> withdrawal(HttpServletRequest httpServletRequest, @AuthenticationPrincipal MemberDetails memberDetails) {
        return memberService.withdrawal(memberDetails.getMember(), BearerToken.from(httpServletRequest));
    }
}
