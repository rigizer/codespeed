package com.d208.cs.app.api.service.member;

import com.d208.cs.app.api.dto.response.member.MemberInfoResponseDTO;
import com.d208.cs.app.api.dto.response.member.WithdrawalStatus;
import com.d208.cs.app.api.service.jwt.JwtService;
import com.d208.cs.app.api.dto.*;
import com.d208.cs.app.api.dto.auth.*;
import com.d208.cs.app.api.dto.request.login.LoginRequestDTO;
import com.d208.cs.app.api.dto.request.logout.LogoutRequestDTO;
import com.d208.cs.app.api.dto.request.member.ProfileRequestDTO;
import com.d208.cs.app.api.service.MemberService;
import com.d208.cs.app.api.service.aws.AWSService;
import com.d208.cs.common.entity.member.Member;
import com.d208.cs.common.exception.RejoinNotAllowedException;
import com.d208.cs.common.repository.member.MemberRepository;
import com.d208.cs.common.repository.redis.RedisDao;
import com.d208.cs.common.type.Provider;
import com.d208.cs.common.type.Role;
import com.d208.cs.common.util.TimeUtils;
import com.d208.cs.common.util.member.MemberUtils;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;

@RequiredArgsConstructor
@Service
@Slf4j
public class MemberServiceImpl implements MemberService {

    private final MemberRepository memberRepository;
    private final JwtService jwtService;
    private final RedisDao redisDao;
    private final AWSService awsService;
    @Value("${login.google.client-id}")
    private String GOOGLE_CLIENT_ID;

    public DataResponseDTO<?> kakaoLogin(LoginRequestDTO loginRequestDTO) throws JsonProcessingException, RejoinNotAllowedException {
        Member member = null;
        Boolean isExist;
        Boolean isLeft;

        // 1. 토큰으로 카카오 API 호출
        UserInfoDTO kakaoUserInfo = getKakaoUserInfo(loginRequestDTO);
        log.info("{} - kakaoUserInfo", kakaoUserInfo);
        // 2. 카카오ID로 회원가입 처리
        Map<String, Object> resMap = signUpMemberIfNeed(kakaoUserInfo, loginRequestDTO);

        member = (Member)resMap.get("member");
        isLeft = (Boolean)resMap.get("isLeft");

        if (isLeft && !TimeUtils.hasNHoursElapsed(member.getUpdatedAt(), 1)) {
            // 재가입이 불가한 경우 (이미 탈퇴한 회원입니다. 탈퇴 후 1시간이 아직 안지난 경우)
            LoginResponseDTO loginResponseDTO = LoginResponseDTO.builder()
                    .isLeft(true)
                    .isExist(false)
                    .build();
            return DataResponseDTO.builder()
                    .data(loginResponseDTO)
                    .message("탈퇴한 회원입니다. 재가입을 원하는 경우 탈퇴시점으로부터 1시간 후에 다시 시도해주세요.")
                    .statusName(HttpStatus.OK.name())
                    .status(HttpStatus.OK.value())
                    .build();
        }

        if (isLeft && TimeUtils.hasNHoursElapsed(member.getUpdatedAt(), 1)) {
            member.setEmail(member.getEmail() + TimeUtils.toUnixTime(LocalDateTime.now()));
            memberRepository.save(member);
            resMap = signUpMemberIfNeed(kakaoUserInfo, loginRequestDTO);
        }

        member = (Member)resMap.get("member");
        isExist = (Boolean)resMap.get("isExist");

        // 3. 강제 로그인 처리
        Authentication authentication = forceLogin(member);
        // 4. response Header에 JWT 토큰 추가
        LoginResponseDTO token = memberAuthenticationInput(authentication, isExist);
        return DataResponseDTO.builder()
                .data(token)
                .status(HttpStatus.OK.value())
                .message("카카오 로그인이 승인되었습니다.")
                .statusName(HttpStatus.OK.name())
                .build();
    }

    @Override
    public DataResponseDTO<?> googleLogin(LoginRequestDTO loginRequestDTO) throws IOException, GeneralSecurityException, RejoinNotAllowedException {
        Member member;
        Boolean isLeft, isExist;
        UserInfoDTO googleUserInfo = null;
        try {
            googleUserInfo = getGoogleUserInfo(loginRequestDTO.getAccessToken());
            if (googleUserInfo == null) {
                throw new IOException("구글 계정 정보를 불러올 수 없습니다.");
            }
        } catch (GeneralSecurityException e) {
            log.error("{} - googleUserInfo : {}", e.getMessage(), googleUserInfo);
        } catch (IOException e) {
            log.error("{} - googleUserInfo : {}", e.getMessage(), googleUserInfo);
        }

        Map<String, Object> resMap = signUpMemberIfNeed(googleUserInfo, loginRequestDTO);

        member = (Member)resMap.get("member");
        isLeft = (Boolean)resMap.get("isLeft");

        if (isLeft && !TimeUtils.hasNHoursElapsed(member.getUpdatedAt(), 1)) {
            // 재가입이 불가한 경우 (이미 탈퇴한 회원입니다. 탈퇴 후 1시간이 아직 안지난 경우)
            LoginResponseDTO loginResponseDTO = LoginResponseDTO.builder()
                    .isLeft(true)
                    .isExist(false)
                    .build();
            return DataResponseDTO.builder()
                    .data(loginResponseDTO)
                    .message("탈퇴한 회원입니다. 재가입을 원하는 경우 탈퇴시점으로부터 1시간 후에 다시 시도해주세요.")
                    .statusName(HttpStatus.OK.name())
                    .status(HttpStatus.OK.value())
                    .build();
        }

        if (isLeft && TimeUtils.hasNHoursElapsed(member.getUpdatedAt(), 1)) {
            member.setEmail(member.getEmail() + TimeUtils.toUnixTime(LocalDateTime.now()));
            memberRepository.save(member);
            resMap = signUpMemberIfNeed(googleUserInfo, loginRequestDTO);
        }

        member = (Member)resMap.get("member");
        isExist = (Boolean)resMap.get("isExist");

        Authentication authentication = forceLogin(member);
        // 5. response Header에 JWT 토큰 추가
        LoginResponseDTO token = memberAuthenticationInput(authentication, isExist);
        return DataResponseDTO.builder()
                .data(token)
                .status(HttpStatus.OK.value())
                .message("구글 로그인이 승인되었습니다.")
                .statusName(HttpStatus.OK.name())
                .build();
    }

    /**
     * 클라이언트로부터 accessToken(idToken)을 받아서 Google에 User정보를 요청하고 받아온다.
     * @param accessToken
     * @return
     */
    private UserInfoDTO getGoogleUserInfo(String accessToken) throws GeneralSecurityException, IOException {

        GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(new NetHttpTransport(), new GsonFactory())
                // Specify the CLIENT_ID of the app that accesses the backend:
                .setAudience(Collections.singletonList(GOOGLE_CLIENT_ID))
                .build();

        GoogleIdToken idToken = verifier.verify(accessToken);

        if (idToken != null) {
            GoogleIdToken.Payload payload = idToken.getPayload();
            return UserInfoDTO.builder()
                    .email(payload.getEmail())
                    .profileImg((String) payload.get("picture"))
                    .nickname((String) payload.get("family_name") + payload.get("given_name"))
                    .provider(Provider.GOOGLE)
                    .build();
        } else {
            return null;
        }
    }


    @Override
    public UserDetails loadUserByUsername(String email, Provider provider) throws UsernameNotFoundException
    {
        Member member = memberRepository.findByEmailAndProvider(email, provider).orElseThrow
                (() -> new UsernameNotFoundException("사용자를 찾을 수 없습니다."));
        return new MemberDetails(member);
    }

    @Override
    public DataResponseDTO<?> signup(ProfileRequestDTO profileReqDto, Member member) {
//        ImageResponseDTO imageResponseDTO = awsService.imageUpload(profileReqDto.getProfileImg());
//        Member newMember = Member.builder()
//                .profileImg(imageResponseDTO.getImageUrl())
//                .nickname(profileReqDto.getNickname())
//                .email(member.getEmail())
//                .provider(Provider.KAKAO)
//                .role(Role.ROLE_USER)
//                .build();
//
//        Member savedMember = memberRepository.save(newMember);
        return DataResponseDTO.builder().
                data("")
                .status(HttpStatus.OK.value())
                .statusName(HttpStatus.OK.name())
                .message("회원 가입이 정상적으로 완료됐습니다.")
                .build();
    }

    @Override
    public DataResponseDTO<?> checkNicknameDuplicate(String nickname) {
        Boolean isDuplicate = memberRepository.findByNickname(nickname).isPresent();
        return DataResponseDTO.builder()
                .data(isDuplicate)
                .status(HttpStatus.OK.value())
                .statusName(HttpStatus.OK.name())
                .message("닉네임 중복검사가 성공적으로 완료됐습니다.")
                .build();
    }

    @Override
    @Transactional
    public DataResponseDTO<?> changeProfile(Member member, MultipartFile profileImg, ProfileRequestDTO profileRequestDTO) {
        String nickname = profileRequestDTO.getNickname();
        Boolean isBasicProfile = profileRequestDTO.getIsBasicProfile();

        // 프로필을 등록해서 file이 null이 아닌경우 -> 기본 프로필 이미지 설정x
        if (!isBasicProfile && !Objects.isNull(profileImg)) {
            member.setProfileImg(awsService.imageUpload(profileImg).getImageUrl());
        }

        // 기본 프로필 이미지 설정된 경우
        if (isBasicProfile) {
            member.setProfileImg(null);
        }

        // 닉네임이 변경된 경우에만 수정한다.
        if (!Objects.isNull(nickname)) {
            member.setNickname(nickname);
        }

        memberRepository.save(member);

        return DataResponseDTO.builder()
                .data(true)
                .status(HttpStatus.OK.value())
                .statusName(HttpStatus.OK.name())
                .message("프로필 수정이 정상적으로 완료됐습니다.")
                .build();
    }

    /**
     *
     * @param member
     * @return 멤버 정보를 조회해서 DTO로 변환후 리턴해준다. 추후 level 계산 로직이 추가될 예정.
     * @throws
     */
    @Override
    public DataResponseDTO<?> getMemberInfo(Member member) {
        Member foundMember = memberRepository.findById(member.getId()).orElseThrow(() -> new NoSuchElementException("회원정보를 찾을 수 없습니다."));
        MemberInfoResponseDTO memberInfoResponseDTO = new MemberInfoResponseDTO(foundMember);
        return DataResponseDTO.builder()
                .data(memberInfoResponseDTO)
                .status(HttpStatus.OK.value())
                .statusName(HttpStatus.OK.name())
                .message("회원정보가 정상 조회됐습니다.")
                .build();
    }

    @Override
    public DataResponseDTO<?> withdrawal(Member member, String accessToken) {
        WithdrawalStatus withdrawalStatus = WithdrawalStatus.FAIL;

        if (member.isLeave()) {
            return DataResponseDTO.builder()
                    .data(withdrawalStatus.ordinal())
                    .message("이미 탈퇴한 회원입니다.")
                    .statusName(HttpStatus.OK.name())
                    .status(HttpStatus.OK.value())
                    .build();
        }

        if (member.getProvider() == Provider.KAKAO)
            withdrawalStatus = WithdrawalStatus.KAKAO;
        if (member.getProvider() == Provider.GOOGLE)
            withdrawalStatus = WithdrawalStatus.GOOGLE;

        setBlackList(member, accessToken);
        member.setLeave(true);
        memberRepository.save(member);

        return DataResponseDTO.builder()
                .data(withdrawalStatus.ordinal())
                .message("정상적으로 탈퇴되었습니다.")
                .statusName(HttpStatus.OK.name())
                .status(HttpStatus.OK.value())
                .build();
    }

    @Override
    public DataResponseDTO<?> logout(Member member, LogoutRequestDTO logoutReqDto) {
        // refresh token 삭제
        if(redisDao.getValues(MemberUtils.getRedisKeyForMember(member)) != null) {
            redisDao.deleteValues(MemberUtils.getRedisKeyForMember(member));
        }

        setBlackList(member, logoutReqDto.getAccessToken());
        return DataResponseDTO.builder()
                .message("로그아웃되었습니다.")
                .data(true)
                .statusName(HttpStatus.OK.name())
                .status(HttpStatus.OK.value())
                .build();
    }

    private UserInfoDTO getKakaoUserInfo(LoginRequestDTO loginRequestDTO) throws JsonProcessingException
    {
        // HTTP Header 생성
        HttpHeaders headers = new HttpHeaders();
        headers.add("Authorization", "Bearer " + loginRequestDTO.getAccessToken());
        headers.add("Content-type", "application/x-www-form-urlencoded;charset=utf-8");

        // HTTP 요청
        HttpEntity<MultiValueMap<String, String>> kakaoUserInfoRequest = new HttpEntity<>(headers);
        RestTemplate rt = new RestTemplate();
        ResponseEntity<String> response = rt.exchange(
                "https://kapi.kakao.com/v2/user/me",
                HttpMethod.POST,
                kakaoUserInfoRequest,
                String.class
        );

        // responseBody에 있는 정보를 꺼냄
        String responseBody = response.getBody();
        ObjectMapper objectMapper = new ObjectMapper();
        JsonNode jsonNode = objectMapper.readTree(responseBody);

        String email = jsonNode.get("kakao_account").get("email").asText();
        String profileImg = jsonNode.get("kakao_account").get("profile").get("profile_image_url").asText();
        String nickname = jsonNode.get("kakao_account").get("profile").get("nickname").asText();
        return UserInfoDTO.builder()
                .email(email)
                .nickname(nickname)
                .profileImg(profileImg)
                .provider(Provider.KAKAO)
                .build();
    }

    /** 3. 카카오, google 계정 email 및 Provider로 회원가입 처리
     *     탈퇴한 유저라면 적절한 응답을 이곳에서 만들어서 반환한다.
     * @param memberInfo : 카카오로부터 받은 user info
     * @return Map<String, Object> : member 정보와 기존에 존재하던 사용자인지 아닌지 여부 정보
     */
    private Map<String, Object> signUpMemberIfNeed(UserInfoDTO memberInfo, LoginRequestDTO loginRequestDTO)
    {
        Map<String, Object> resMap = new HashMap<>();
        boolean isExist = true;
        Member member = memberRepository.findByEmailAndProvider(memberInfo.getEmail(), memberInfo.getProvider())
                .orElse(null);

        // DB에 중복된 User 있는지 확인
        if (Objects.equals(member, null)){
            isExist = false;
            String nickname = getRandomNickName(memberInfo.getNickname());

            member = Member.builder()
                    .email(memberInfo.getEmail())
                    .role(Role.ROLE_USER)
                    .fcmToken(loginRequestDTO.getFcmToken())
                    .profileImg(memberInfo.getProfileImg())
                    .nickname(nickname)
                    .provider(memberInfo.getProvider())
                    .build();
        }

        member.setFcmToken(loginRequestDTO.getFcmToken());
        memberRepository.save(member);


        resMap.put("member", member);
        resMap.put("isExist", isExist);
        resMap.put("isLeft", member.isLeave());

        return resMap;
    }

    /** 4. 강제 로그인 처리
     * @param member : 회원가입처리가 된 사용자 정보
     * @return authentication : 로그인 인증서
     */
    private Authentication forceLogin(Member member)
    {
        UserDetails userDetails = new UserDetailsImpl(member);
        Authentication authentication = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authentication);
        return authentication;
    }

    /** 5. response Header에 JWT 토큰 추가
     * @param authentication : 발급된 인증서
     * @param isExist : 기존 사용자 or 신규 사용자 구분 여부
     * @return TokenResDto :
     */
    private LoginResponseDTO memberAuthenticationInput(Authentication authentication, Boolean isExist) throws JsonProcessingException
    {
        // response header token 추가
        UserDetailsImpl userDetailsImpl = ((UserDetailsImpl) authentication.getPrincipal());
        String email = userDetailsImpl.getEmail();
        Provider provider = userDetailsImpl.getProvider();
        return jwtService.createTokenByLogin(memberRepository.findByEmailAndProvider(email, provider).get(), isExist);
    }

    private String getRandomNickName(String nickname) {
        Random random = new Random();

        do {
            nickname = nickname + random.nextInt(9999);
        } while(memberRepository.findByNickname(nickname).isPresent());

        return nickname;
    }

    private void setBlackList(Member member, String accessToken) {
        // refresh token 삭제
        if(redisDao.getValues(MemberUtils.getRedisKeyForMember(member)) != null) {
            redisDao.deleteValues(MemberUtils.getRedisKeyForMember(member));
        }

        // 해당 Access Token 유효시간 가지고 와서 BlackList 로 저장하기
        Long expiration = jwtService.getExpiration(accessToken);

        // 이미 accessToken은 만료된 상태이기 때문에 별도 블랙리스트 처리 x
        if (expiration == null)
            return;

        redisDao.setValues(accessToken, "logout", expiration, TimeUnit.MILLISECONDS);
    }
}
