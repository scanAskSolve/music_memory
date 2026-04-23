package com.musicmemory.config;

import com.musicmemory.filter.DeviceIdFilter;
import com.musicmemory.filter.FirebaseTokenFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Spring Security 配置，整合 Firebase Token 驗證 + 匿名 device id 兜底。
 *
 * <p>F0（會員登入）暫緩期間，前端統一帶 {@code X-Device-Id} header；P0 endpoints
 * 一律 permitAll，但 {@link DeviceIdFilter} 仍會在 SecurityContext 注入
 * {@code anon:<uuid>} 或 {@code anon:guest} principal，讓 service 端可以做行為記錄。</p>
 */
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final FirebaseTokenFilter firebaseTokenFilter;
    private final DeviceIdFilter deviceIdFilter;
    private final RestAuthenticationEntryPoint restAuthenticationEntryPoint;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .cors(Customizer.withDefaults())
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(e -> e.authenticationEntryPoint(restAuthenticationEntryPoint))
                .authorizeHttpRequests(auth -> auth
                        // 基礎設施 / 靜態資源
                        .requestMatchers("/actuator/**", "/error").permitAll()
                        .requestMatchers(HttpMethod.GET, "/", "/index.html").permitAll()
                        .requestMatchers(HttpMethod.GET, "/css/**", "/js/**", "/assets/**").permitAll()

                        // P0：F1 解析 + F2 推薦 + 行為記錄（F0 暫緩，permitAll；
                        //     由 DeviceIdFilter 在 SecurityContext 內放 anon principal）
                        .requestMatchers(HttpMethod.POST, "/api/v1/music/parse").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/music/save").permitAll()
                        .requestMatchers(HttpMethod.GET,  "/api/v1/music/list").permitAll()
                        .requestMatchers(HttpMethod.GET,  "/api/v1/music/{id:\\d+}").permitAll()
                        .requestMatchers(HttpMethod.GET,  "/api/v1/recommend/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/recommend/swipe").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/play-history/record").permitAll()
                        .requestMatchers(HttpMethod.GET,  "/api/v1/play-history/stats").permitAll()

                        // 其餘（F0 /auth、/user，F3 進階寫入、/lyric、/download 等）需認證 (目前先全開，會員交由 AOP 處理)
                        .anyRequest().permitAll()
                )
                .addFilterBefore(firebaseTokenFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterAfter(deviceIdFilter, FirebaseTokenFilter.class);

        return http.build();
    }
}
