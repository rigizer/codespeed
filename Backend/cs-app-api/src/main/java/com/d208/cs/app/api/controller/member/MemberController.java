package com.d208.cs.app.api.controller.member;

import com.d208.cs.app.api.dto.request.logout.LogoutRequestDTO;
import com.d208.cs.app.api.service.jwt.JwtService;
import com.d208.cs.app.api.dto.DataResponseDTO;
import com.d208.cs.app.api.dto.auth.MemberDetails;
import com.d208.cs.app.api.dto.request.login.LoginRequestDTO;
import com.d208.cs.app.api.dto.request.member.ProfileRequestDTO;
import com.d208.cs.app.api.service.MemberService;
import com.d208.cs.app.api.service.test.TestService;
import com.fasterxml.jackson.core.JsonProcessingException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.security.GeneralSecurityException;

@Slf4j
@Tag(name = "Member", description = "멤버")
@RestController
@RequiredArgsConstructor
@RequestMapping("/members")
@ControllerAdvice
public class MemberController {

    private final MemberService memberService;
    private final TestService testService;
    private final JwtService jwtService;

    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "정상적으로 로그인 됐을 경우"),
            @ApiResponse(responseCode = "400", description = "유효하지 않은 access token 값 입력시 오류"),
            @ApiResponse(responseCode = "401", description = "유효하지 않은 토큰으로 요청할 경우(responseBody에서 분기 처리되지 않습니다.)"),
    })
    @Operation(summary = "카카오 소셜 로그인", description = "카카오 계정을 이용하여 소셜 로그인을 진행합니다")
    @PostMapping("/kakao-login")
    public DataResponseDTO<?> kakaoLogin(@RequestBody LoginRequestDTO loginRequestDTO) throws JsonProcessingException {
        log.debug("## DEBUG : accessToken={}, fcmToken={}", loginRequestDTO.getAccessToken(), loginRequestDTO.getFcmToken());

        return memberService.kakaoLogin(loginRequestDTO);
    }

    @Operation(summary = "구글 소셜 로그인", description = "구글 계정을 이용하여 소셜 로그인을 진행합니다")
    @PostMapping("/google-login")
    public DataResponseDTO<?> googleLogin(@RequestBody LoginRequestDTO loginRequestDTO) throws IOException, GeneralSecurityException {
        return memberService.googleLogin(loginRequestDTO);
    }

    @Operation(summary = "테스트 로그인", description = "테스트 로그인")
    @GetMapping("/test-login/{nickname}")
    @Parameters({
        @Parameter(name = "nickname", description = "닉네임")
    })
    public DataResponseDTO<?> testLogin(@PathVariable String nickname) {
        String accessToken = testService.testLogin(nickname);

        return DataResponseDTO.builder()
                .status(HttpStatus.OK.value())
                .statusName(HttpStatus.OK.name())
                .message("테스트 로그인 성공")
                .data(accessToken)
                .build();
    }

    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "정상적으로 회원가입 됐을 경우"),
            @ApiResponse(responseCode = "400", description = "파일 타입이 옳지 않거나, 요청 값이 올바르지 않을 경우 응답 메세지"),
            @ApiResponse(responseCode = "401", description = "유효하지 않은 토큰으로 요청할 경우(responseBody에서 분기 처리되지 않습니다.)"),
            @ApiResponse(responseCode = "500", description = "이미지 업로드 간 발생한 서버 에러")
    })
    @Operation(summary = "회원가입", description = "소셜 공급자로부터 토큰을 요청받으면, 사이트 회원가입을 진행합니다")
    @PostMapping(value = "/sign-up", consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.MULTIPART_FORM_DATA_VALUE}, produces = MediaType.APPLICATION_JSON_VALUE)
    public DataResponseDTO<?> signUp(
            @AuthenticationPrincipal MemberDetails memberDetails,
            @RequestPart MultipartFile profileImage,
            @RequestPart String nickname) throws Exception {
        ProfileRequestDTO profileRequestDTO = ProfileRequestDTO.builder()
                .nickname(nickname)
                .build();

        return memberService.signup(profileRequestDTO, memberDetails.getMember());
    }

//    @ApiResponses({
//            @ApiResponse(responseCode = "200", description = "정상적으로 회원가입 됐을 경우"),
//            @ApiResponse(responseCode = "400", description = "파일 타입이 옳지 않거나, 요청 값이 올바르지 않을 경우 응답 메세지"),
//            @ApiResponse(responseCode = "401", description = "유효하지 않은 토큰으로 요청할 경우(responseBody에서 분기 처리되지 않습니다.)"),
//            @ApiResponse(responseCode = "500", description = "이미지 업로드 간 발생한 서버 에러")
//    })
//    @Operation(summary = "회원가입", description = "소셜 공급자로부터 토큰을 요청받으면, 사이트 회원가입을 진행합니다")
//    @PostMapping(value = "/sign-up", consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.MULTIPART_FORM_DATA_VALUE}, produces = MediaType.APPLICATION_JSON_VALUE)
//    public DataResponseDTO<?> signUp(
//            @AuthenticationPrincipal MemberDetails memberDetails,
//            @RequestPart MultipartFile profileImage,
//            @RequestPart String nickname) throws Exception {
//        ProfileRequestDTO profileRequestDTO = ProfileRequestDTO.builder()
//                .nickname(nickname)
//                .build();
//        return memberService.signup(profileRequestDTO, memberDetails.getMember());
//    }

    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "요청이 정상적으로 처리됐을 경우"),
            @ApiResponse(responseCode = "401", description = "유효하지 않은 토큰으로 요청할 경우(responseBody에서 분기 처리되지 않습니다.)")
    })
    @Operation(summary = "닉네임 중복체크", description = "사이트 내 중복된 닉네임이 존재하는지 확인합니다")
    @GetMapping("/nickname/{nickname}/exists")
    public DataResponseDTO<?> checkNickname(@PathVariable String nickname) {
        return memberService.checkNicknameDuplicate(nickname);
    }

    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "요청이 정상적으로 처리됐을 경우"),
            @ApiResponse(responseCode = "401", description = "유효하지 않은 토큰으로 요청할 경우")
    })
    @Operation(summary = "프로필 정보 변경", description = "마이페이지에서 멤버의 프로필 정보를 변경합니다")
    @PutMapping(value = "/profile", consumes = {MediaType.MULTIPART_FORM_DATA_VALUE, MediaType.APPLICATION_JSON_VALUE}, produces = MediaType.APPLICATION_JSON_VALUE)
    public DataResponseDTO<?> changeProfile
            (@AuthenticationPrincipal MemberDetails memberDetails,
             @RequestPart(value = "profileImg", required = false) MultipartFile profileImg,
             @RequestPart(value = "profileRequestDTO") ProfileRequestDTO profileRequestDTO) {
        return memberService.changeProfile(memberDetails.getMember(), profileImg, profileRequestDTO);
    }

    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "정상적으로 Access Token을 재발급했을 경우"),
            @ApiResponse(responseCode = "401", description = "Refresh Token이 만료됐을 경우"),
            @ApiResponse(responseCode = "401", description = "유효하지 않은 토큰으로 요청할 경우 (responseBody에서 분기 처리되지 않습니다)")
    })
    @Operation(summary = "Access Token 재발급", description = "멤버의 액세스 토큰을 재발급합니다")
    @GetMapping("/reissue")
    public DataResponseDTO<?> reissue(
            @AuthenticationPrincipal MemberDetails memberDetails
    ) throws JsonProcessingException {
        return jwtService.reissueAtk(memberDetails.getMember());
    }

    @Operation(summary = "로그아웃", description = "로그아웃")
    @PostMapping("/logout")
    public DataResponseDTO<?> logout(
            @AuthenticationPrincipal MemberDetails memberDetails,
            @RequestBody LogoutRequestDTO logoutRequestDTO
            )  {
        return memberService.logout(memberDetails.getMember(), logoutRequestDTO);
    }

    @Operation(description = "회원정보 조회 API")
    @GetMapping("/info")
    public DataResponseDTO<?> getMemberInfo(@AuthenticationPrincipal MemberDetails memberDetails) {
        return memberService.getMemberInfo(memberDetails.getMember());
    }

    @Operation(description = "회원 탈퇴")
    @DeleteMapping("/withdrawal")
    public DataResponseDTO<?> withdrawal(@AuthenticationPrincipal MemberDetails memberDetails) {
        return memberService.withdrawal(memberDetails.getMember());
    }
}
