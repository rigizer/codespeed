package com.d208.cs.app.api.controller.member;

import com.d208.cs.app.api.config.openapi.OpenApiConfig;
import com.d208.cs.app.api.dto.DataResponseDTO;
import com.d208.cs.app.api.dto.auth.LoginResponseDTO;
import com.d208.cs.app.api.dto.auth.MemberDetails;
import com.d208.cs.app.api.dto.request.login.LoginRequestDTO;
import com.d208.cs.app.api.dto.request.logout.LogoutRequestDTO;
import com.d208.cs.app.api.dto.request.member.ProfileRequestDTO;
import com.d208.cs.app.api.dto.response.member.MemberInfoResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Encoding;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.MediaType;
import org.springframework.web.multipart.MultipartFile;

/** {@link MemberController}의 API 문서 */
@Tag(name = "회원", description = "로그인, 토큰, 프로필")
public interface MemberApi {

    @Operation(operationId = "loginWithKakao", summary = "카카오 로그인", description = "앱이 카카오에서 받은 access token으로 로그인합니다. 처음이면 가입합니다.")
    @ApiResponse(responseCode = "200", description = "로그인 성공. 처음 로그인하면 가입되고 isExist는 false입니다. 탈퇴한 지 1시간이 지나지 않은 회원은 토큰 없이 isLeft가 true로 옵니다.", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "로그인 정보가 없습니다 / 알림 토큰이 없습니다 / 카카오 계정의 이메일 제공에 동의해야 로그인할 수 있습니다 / 카카오 계정의 이메일을 인증한 뒤 다시 로그인해 주세요")
    @ApiResponse(responseCode = "401", description = "카카오 로그인 정보가 유효하지 않습니다")
    @ApiResponse(responseCode = "503", description = "카카오 로그인을 사용할 수 없습니다 / 카카오 서버에 연결할 수 없습니다. 잠시 후 다시 시도해 주세요")
    DataResponseDTO<LoginResponseDTO> kakaoLogin(LoginRequestDTO loginRequestDTO);

    @Operation(operationId = "loginWithGoogle", summary = "구글 로그인", description = "앱이 구글에서 받은 ID 토큰으로 로그인합니다. 처음이면 가입합니다. ID 토큰은 accessToken에 넣습니다.")
    @ApiResponse(responseCode = "200", description = "로그인 성공. 처음 로그인하면 가입되고 isExist는 false입니다. 탈퇴한 지 1시간이 지나지 않은 회원은 토큰 없이 isLeft가 true로 옵니다.", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "로그인 정보가 없습니다 / 알림 토큰이 없습니다")
    @ApiResponse(responseCode = "401", description = "구글 로그인 정보가 유효하지 않습니다")
    @ApiResponse(responseCode = "503", description = "구글 서버에 연결할 수 없습니다. 잠시 후 다시 시도해 주세요")
    DataResponseDTO<LoginResponseDTO> googleLogin(LoginRequestDTO loginRequestDTO);

    @Operation(operationId = "isNicknameTaken", summary = "닉네임 중복 확인", description = "이미 쓰는 닉네임인지 확인합니다. 닉네임 규칙은 확인하지 않습니다.")
    @ApiResponse(responseCode = "200", description = "확인 성공. data가 true면 이미 사용 중", useReturnTypeSchema = true)
    DataResponseDTO<Boolean> checkNickname(
            @Parameter(description = "확인할 닉네임", example = "코드스피드") String nickname);

    @Operation(operationId = "updateProfile", summary = "프로필 수정",
            description = "multipart/form-data로 보냅니다. profileRequestDTO 파트의 Content-Type은 application/json이어야 합니다. isBasicProfile이 true면 보낸 이미지는 무시하고 기본 이미지로 바꿉니다.",
            requestBody = @RequestBody(required = true, content = @Content(mediaType = MediaType.MULTIPART_FORM_DATA_VALUE,
                    encoding = @Encoding(name = "profileRequestDTO", contentType = MediaType.APPLICATION_JSON_VALUE))))
    @ApiResponse(responseCode = "200", description = "수정 성공. data는 항상 true", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "닉네임은 한글, 영문, 숫자로 8자까지 쓸 수 있습니다 / 지원하지 않는 이미지 형식입니다")
    @ApiResponse(responseCode = "404", description = "회원정보를 찾을 수 없습니다.")
    @ApiResponse(responseCode = "409", description = "이미 사용 중인 닉네임입니다")
    @ApiResponse(responseCode = "415", description = "지원하지 않는 요청 형식입니다")
    @ApiResponse(responseCode = "500", description = "파일 업로드에 실패했습니다 / 파일을 처리할 수 없습니다. 파일 크기를 확인해 주세요")
    DataResponseDTO<Boolean> changeProfile(
            @Parameter(hidden = true) MemberDetails memberDetails,
            @Parameter(description = "새 프로필 이미지 (JPEG, PNG, GIF, WebP, HEIC, AVIF). 10MB 이하") MultipartFile profileImg,
            @Parameter(description = "바꿀 프로필 정보") ProfileRequestDTO profileRequestDTO);

    @Operation(operationId = "reissueAccessToken", summary = "access token 재발급",
            description = "Authorization 헤더에 access token 대신 refresh token을 넣어 호출합니다. refresh token은 바뀌지 않습니다.",
            security = @SecurityRequirement(name = OpenApiConfig.REFRESH_TOKEN))
    @ApiResponse(responseCode = "200", description = "재발급 성공. 저장된 refresh token과 다르면 HTTP 상태는 200이지만 본문의 status가 401이고 accessToken이 null입니다. 본문의 status를 꼭 확인하세요.",
            useReturnTypeSchema = true, content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = {
                    @ExampleObject(name = "재발급 성공", value = """
                            {"status": 200, "statusName": "OK", "message": "access token이 재발급 되었습니다.", "timestamp": 1767000000000,
                             "data": {"accessToken": "새 access token", "refreshToken": null, "tokenType": "Bearer", "isExist": true, "isLeft": null}}"""),
                    @ExampleObject(name = "refresh token 불일치", value = """
                            {"status": 401, "statusName": "UNAUTHORIZED", "message": "refresh token이 만료되었습니다.", "timestamp": 1767000000000,
                             "data": {"accessToken": null, "refreshToken": null, "tokenType": "Bearer", "isExist": true, "isLeft": null}}""")
            }))
    DataResponseDTO<LoginResponseDTO> reissue(
            HttpServletRequest request,
            @Parameter(hidden = true) MemberDetails memberDetails);

    @Operation(operationId = "logout", summary = "로그아웃", description = "요청에 쓴 access token과 본문의 access token을 차단하고 저장된 refresh token을 지웁니다.")
    @ApiResponse(responseCode = "200", description = "로그아웃 성공. data는 항상 true", useReturnTypeSchema = true)
    DataResponseDTO<Boolean> logout(
            HttpServletRequest request,
            @Parameter(hidden = true) MemberDetails memberDetails,
            LogoutRequestDTO logoutRequestDTO);

    @Operation(operationId = "getMyInfo", summary = "내 정보 조회", description = "로그인한 회원의 프로필, 레벨, 경험치를 조회합니다.")
    @ApiResponse(responseCode = "200", description = "조회 성공", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "404", description = "회원정보를 찾을 수 없습니다.")
    DataResponseDTO<MemberInfoResponseDTO> getMemberInfo(
            @Parameter(hidden = true) MemberDetails memberDetails);

    @Operation(operationId = "withdraw", summary = "회원 탈퇴", description = "탈퇴 처리하고 토큰을 차단합니다. 1시간이 지나면 같은 계정으로 다시 가입할 수 있습니다.")
    @ApiResponse(responseCode = "200", description = "탈퇴 성공. data는 연결을 끊을 소셜 계정 (1: 카카오, 2: 구글)", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "404", description = "회원정보를 찾을 수 없습니다.")
    DataResponseDTO<Integer> withdrawal(
            HttpServletRequest httpServletRequest,
            @Parameter(hidden = true) MemberDetails memberDetails);
}
