package com.d208.cs.app.api.service.member;

import com.d208.cs.app.api.dto.DataResponseDTO;
import com.d208.cs.app.api.dto.auth.LoginResponseDTO;
import com.d208.cs.app.api.dto.auth.MemberDetails;
import com.d208.cs.app.api.dto.auth.UserInfoDTO;
import com.d208.cs.app.api.dto.request.login.LoginRequestDTO;
import com.d208.cs.app.api.dto.request.logout.LogoutRequestDTO;
import com.d208.cs.app.api.dto.request.member.ProfileRequestDTO;
import com.d208.cs.app.api.dto.response.member.MemberInfoResponseDTO;
import com.d208.cs.app.api.dto.response.member.WithdrawalStatus;
import com.d208.cs.app.api.service.MemberService;
import com.d208.cs.app.api.service.aws.AWSService;
import com.d208.cs.app.api.service.jwt.JwtService;
import com.d208.cs.common.entity.member.Member;
import com.d208.cs.common.exception.ServiceException;
import com.d208.cs.common.repository.member.MemberRepository;
import com.d208.cs.common.type.Provider;
import com.d208.cs.common.type.Role;
import com.d208.cs.common.util.TimeUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Pattern;

@RequiredArgsConstructor
@Service
public class MemberServiceImpl implements MemberService {
    private static final int EMAIL_LENGTH = 50; // MEMBER.EMAIL 컬럼 길이
    private static final Pattern NICKNAME = Pattern.compile("[ㄱ-ㅣ가-힣a-zA-Z0-9]{1,8}"); // 앱의 입력 제한과 같음

    private final MemberRepository memberRepository;
    private final JwtService jwtService;
    private final AWSService awsService;
    private final KakaoLoginClient kakaoLoginClient;
    private final GoogleLoginClient googleLoginClient;
    private final TransactionTemplate transactionTemplate;

    @Value("${member.basic-profile-url}")
    private String BASIC_PROFILE_URL;

    @Override
    public DataResponseDTO<LoginResponseDTO> kakaoLogin(LoginRequestDTO loginRequestDTO) {
        return login(kakaoLoginClient.getUserInfo(loginRequestDTO.getAccessToken()), loginRequestDTO.getFcmToken(), "카카오 로그인이 승인되었습니다.");
    }

    @Override
    public DataResponseDTO<LoginResponseDTO> googleLogin(LoginRequestDTO loginRequestDTO) {
        return login(googleLoginClient.getUserInfo(loginRequestDTO.getAccessToken()), loginRequestDTO.getFcmToken(), "구글 로그인이 승인되었습니다.");
    }

    private DataResponseDTO<LoginResponseDTO> login(UserInfoDTO userInfo, String fcmToken, String message) {
        Optional<Member> found = memberRepository.findFirstByEmailAndProviderOrderById(userInfo.getEmail(), userInfo.getProvider());

        if (found.isPresent() && found.get().isLeave()) {
            // 탈퇴한 회원은 수정하지 않아야 updatedAt(탈퇴 시점)이 유지된다
            if (!TimeUtils.hasNHoursElapsed(found.get().getUpdatedAt(), 1)) {
                return response(LoginResponseDTO.builder().isLeft(true).isExist(false).build(),
                        "탈퇴한 회원입니다. 재가입을 원하는 경우 탈퇴시점으로부터 1시간 후에 다시 시도해주세요.");
            }
            releaseEmail(found.get().getId());
            found = Optional.empty();
        }

        boolean isExist = found.isPresent();
        Member member = isExist ? updateFcmToken(found.get().getId(), fcmToken) : signUp(userInfo, fcmToken);
        return response(jwtService.createTokenByLogin(member, isExist), message);
    }

    /** 탈퇴한 회원의 이메일을 바꿔 같은 이메일로 다시 가입할 수 있게 한다. */
    private void releaseEmail(int memberId) {
        transactionTemplate.executeWithoutResult(status -> {
            Member member = memberRepository.findByIdForUpdate(memberId).orElseThrow();
            String suffix = String.valueOf(Instant.now().getEpochSecond());
            String email = member.getEmail();
            member.setEmail(email.substring(0, Math.min(email.length(), EMAIL_LENGTH - suffix.length())) + suffix);
        });
    }

    private Member updateFcmToken(int memberId, String fcmToken) {
        return transactionTemplate.execute(status -> {
            Member member = memberRepository.findByIdForUpdate(memberId).orElseThrow();
            member.setFcmToken(fcmToken);
            return member;
        });
    }

    private Member signUp(UserInfoDTO userInfo, String fcmToken) {
        try {
            return memberRepository.save(Member.builder()
                    .email(userInfo.getEmail())
                    .role(Role.ROLE_USER)
                    .fcmToken(fcmToken)
                    .profileImg(userInfo.getProfileImg())
                    .nickname(getRandomNickName(userInfo.getNickname()))
                    .provider(userInfo.getProvider())
                    .build());
        } catch (DataIntegrityViolationException e) {
            // 동시에 들어온 첫 로그인이 먼저 가입을 마친 경우
            return memberRepository.findFirstByEmailAndProviderOrderById(userInfo.getEmail(), userInfo.getProvider()).orElseThrow(() -> e);
        }
    }

    private String getRandomNickName(String name) {
        String base = name == null || name.isBlank() ? "회원" : name.substring(0, Math.min(name.length(), 40));
        String nickname;
        do {
            nickname = base + ThreadLocalRandom.current().nextInt(1_000_000);
        } while (memberRepository.existsByNickname(nickname));
        return nickname;
    }

    @Override
    public UserDetails loadUserByUsername(String email, Provider provider) throws UsernameNotFoundException {
        return memberRepository.findFirstByEmailAndProviderOrderById(email, provider)
                .filter(member -> !member.isLeave())
                .map(MemberDetails::new)
                .orElseThrow(() -> new UsernameNotFoundException("사용자를 찾을 수 없습니다."));
    }

    @Override
    public DataResponseDTO<Boolean> checkNicknameDuplicate(String nickname) {
        return response(memberRepository.existsByNickname(nickname), "닉네임 중복검사가 성공적으로 완료됐습니다.");
    }

    @Override
    public DataResponseDTO<Boolean> changeProfile(Member member, MultipartFile profileImg, ProfileRequestDTO profileRequestDTO) {
        // 앱은 사진만 바꿀 때도 기존 닉네임을 보내고, 가입할 때 서버가 만든 닉네임은 규칙과 다를 수 있다
        String nickname = profileRequestDTO.getNickname();
        boolean isNicknameChanged = nickname != null && !nickname.equals(member.getNickname());
        if (isNicknameChanged) {
            validateNickname(nickname);
        }

        String profileUrl = null;
        if (Boolean.TRUE.equals(profileRequestDTO.getIsBasicProfile())) {
            profileUrl = BASIC_PROFILE_URL;
        } else if (profileImg != null && !profileImg.isEmpty()) {
            profileUrl = awsService.imageUpload(profileImg).getImageUrl();
        }

        // 업로드하는 동안 바뀐 경험치 등을 덮어쓰지 않도록 다시 읽어 필요한 값만 바꾼다
        String newProfileUrl = profileUrl;
        transactionTemplate.executeWithoutResult(status -> {
            Member current = getMember(member.getId());
            if (isNicknameChanged) {
                current.setNickname(nickname);
            }
            if (newProfileUrl != null) {
                current.setProfileImg(newProfileUrl);
            }
        });

        return response(true, "프로필 수정이 정상적으로 완료됐습니다.");
    }

    private void validateNickname(String nickname) {
        if (!NICKNAME.matcher(nickname).matches()) {
            throw new ServiceException(HttpStatus.BAD_REQUEST, "닉네임은 한글, 영문, 숫자로 8자까지 쓸 수 있습니다");
        }
        if (memberRepository.existsByNickname(nickname)) {
            throw new ServiceException(HttpStatus.CONFLICT, "이미 사용 중인 닉네임입니다");
        }
    }

    /**
     *
     * @param member
     * @return 멤버 정보를 조회해서 DTO로 변환후 리턴해준다. 추후 level 계산 로직이 추가될 예정.
     */
    @Override
    public DataResponseDTO<MemberInfoResponseDTO> getMemberInfo(Member member) {
        return response(new MemberInfoResponseDTO(getMember(member.getId())), "회원정보가 정상 조회됐습니다.");
    }

    private Member getMember(int id) {
        return memberRepository.findById(id).orElseThrow(() -> new ServiceException(HttpStatus.NOT_FOUND, "회원정보를 찾을 수 없습니다."));
    }

    @Override
    public DataResponseDTO<Integer> withdrawal(Member member, String accessToken) {
        transactionTemplate.executeWithoutResult(status -> {
            Member current = getMember(member.getId());
            current.setLeave(true);
            current.setFcmToken(null);
        });
        blockTokens(member, accessToken);

        WithdrawalStatus withdrawalStatus = switch (member.getProvider()) {
            case KAKAO -> WithdrawalStatus.KAKAO;
            case GOOGLE -> WithdrawalStatus.GOOGLE;
        };
        return response(withdrawalStatus.ordinal(), "정상적으로 탈퇴되었습니다.");
    }

    @Override
    public DataResponseDTO<Boolean> logout(Member member, String accessToken, LogoutRequestDTO logoutReqDto) {
        blockTokens(member, accessToken);
        // 요청 직전에 재발급되었으면 본문에는 이전 토큰이 들어 있다
        jwtService.block(logoutReqDto.getAccessToken());
        return response(true, "로그아웃되었습니다.");
    }

    private void blockTokens(Member member, String accessToken) {
        jwtService.deleteRefreshToken(member);
        jwtService.block(accessToken);
    }

    private static <T> DataResponseDTO<T> response(T data, String message) {
        return DataResponseDTO.<T>builder()
                .data(data)
                .message(message)
                .statusName(HttpStatus.OK.name())
                .status(HttpStatus.OK.value())
                .build();
    }
}
