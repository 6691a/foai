package kr.foai.config;

import kr.foai.domain.user.Role;
import kr.foai.security.handler.*;
import kr.foai.service.oauth2.Oauth2UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.access.hierarchicalroles.RoleHierarchy;
import org.springframework.security.access.hierarchicalroles.RoleHierarchyImpl;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.core.GrantedAuthorityDefaults;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final Oauth2UserService oauth2UserService;

    private final Oauth2SuccessHandler oauth2SuccessHandler;

    private final Oauth2FailureHandler oauth2FailureHandler;

    private final Oauth2EntryPoint oauth2EntryPoint;

    private final Oauth2AccessDeniedHandler oauth2AccessDeniedHandler;

    private final Oauth2LogoutHandler oauth2LogoutHandler;


    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .cors((Customizer.withDefaults()))
                .csrf(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .oauth2Login(oauth2 -> oauth2
                        .userInfoEndpoint(userInfo -> userInfo
                                .userService(oauth2UserService)
                        )
                        .successHandler(oauth2SuccessHandler)
                        .failureHandler(oauth2FailureHandler)
                )
                .logout(logout -> logout
                        .addLogoutHandler(oauth2LogoutHandler)
                )
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/oauth2/authorization/**",
                                "/login/oauth2/code/**",
                                "/api/v1/users/oauth2/login"
                        )
                        .permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/users/profile")
                        .hasAuthority(Role.GUEST.name())
                        .requestMatchers(HttpMethod.PUT, "/api/v1/users/profile")
                        .hasAuthority(Role.GUEST.name())
                        .anyRequest()
                        .hasAuthority(Role.USER.name())
                )
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                        .maximumSessions(1)
                        .maxSessionsPreventsLogin(false)
                )
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint(oauth2EntryPoint)
                        .accessDeniedHandler(oauth2AccessDeniedHandler)
                );


        return http.build();
    }

    @Bean
    public RoleHierarchy roleHierarchy() {
        return RoleHierarchyImpl.withRolePrefix("")
                .role(Role.ADMIN.name()).implies(Role.USER.name())
                .role(Role.USER.name()).implies(Role.GUEST.name())
                .build();
    }

    @Bean
    public GrantedAuthorityDefaults grantedAuthorityDefaults() {
        return new GrantedAuthorityDefaults("");
    }
}
