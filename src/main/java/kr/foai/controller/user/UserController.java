package kr.foai.controller.user;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import kr.foai.domain.user.User;
import kr.foai.dto.security.Oauth2DTO;
import kr.foai.dto.user.UserDTO;
import kr.foai.dto.user.response.LoginSuccessResponse;
import kr.foai.service.oauth2.Oauth2TokenVerifierService;
import kr.foai.service.user.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@Slf4j
@RequestMapping("/api/v1/users")
public class UserController {
    private final UserService userService;
    private final Oauth2TokenVerifierService oauth2TokenVerifierService;


    @Value("${spring.auth.session.header-key}")
    private String headerKey;

    @PostMapping("oauth2/login")
    public ResponseEntity<LoginSuccessResponse>
    oauth2Login(
            @RequestBody Oauth2DTO.Oauth2ProviderTokenRequest request,
            HttpServletRequest httpServletRequest
    ) {
        User user = oauth2TokenVerifierService.getOrRegisterUser(
                request.provider(),
                request.idToken()
        );

        HttpSession session = userService.createSession(httpServletRequest, user);

        return ResponseEntity.ok(
                new LoginSuccessResponse(headerKey, session.getId())
        );
    }

    @GetMapping("/profile")
    public ResponseEntity<UserDTO.UserProfileResponse> getUserProfile() {
        User user = userService.getUser();
        var response = UserDTO.UserProfileResponse.of(user);
        return ResponseEntity.ok(response);
    }
}