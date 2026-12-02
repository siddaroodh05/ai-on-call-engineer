package com.siddu.agent.AgentController;

import com.siddu.agent.AgentService.AuthService;
import com.siddu.agent.Dto.Requestdto.Login;
import com.siddu.agent.Dto.Requestdto.Register;
import com.siddu.agent.Dto.Responsedto.AuthResponse;
import com.siddu.agent.Dto.Responsedto.DeveloperResponse;
import com.siddu.agent.Dto.Responsedto.Response;
import com.siddu.agent.Dto.Responsedto.TokenResponse;
import com.siddu.agent.security.CookieService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/ai-moniter/auth")
public class AuthController {
    private final AuthService authService;
    private final CookieService cookieService;

    public AuthController(AuthService authService,
                          CookieService cookieService) {
        this.authService = authService;
        this.cookieService = cookieService;
    }

    @PostMapping("/register")
    public ResponseEntity<Response> register(@Valid @RequestBody Register register) {
        return ResponseEntity.ok().body(authService.Registeruser(register));
    }

    @PostMapping("/login")
    public ResponseEntity<DeveloperResponse> login(@Valid @RequestBody Login login, HttpServletResponse response) {
        AuthResponse result=authService.Loginuser(login);
        cookieService.setTokenCookies(response,result.accesstoken(),result.refreshtoken());
        return ResponseEntity.ok().body(result.developerResponse());
    }

    @PostMapping("/refresh")
    public ResponseEntity<Response> refresh(@CookieValue(name = "REFRESH_TOKEN",required = false) String refreshToken,
                                          HttpServletResponse response) {
        TokenResponse res=authService.rotateRefreshToken(refreshToken);
        cookieService.setTokenCookies(response,res.accessToken(),res.refreshToken());
        return ResponseEntity.ok().body(new Response("token rotated successfully"));
    }
    @PostMapping("/logout")
    public ResponseEntity<Response> logout(HttpServletResponse response) {
         cookieService.clearTokenCookies(response);
        return ResponseEntity.ok().body(new Response("logged out successfully"));
    }


}
