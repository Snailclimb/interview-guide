package interview.guide.common.config;

import interview.guide.common.exception.ErrorCode;
import interview.guide.common.result.Result;
import interview.guide.modules.auth.model.AccountPrincipal;
import interview.guide.modules.auth.service.AccountService;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.security.web.authentication.AnonymousAuthenticationFilter;
import org.springframework.security.web.authentication.session.ChangeSessionIdAuthenticationStrategy;
import org.springframework.security.web.authentication.session.CompositeSessionAuthenticationStrategy;
import org.springframework.security.web.authentication.session.SessionAuthenticationStrategy;
import org.springframework.security.web.context.DelegatingSecurityContextRepository;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.RequestAttributeSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfAuthenticationStrategy;
import org.springframework.security.web.csrf.CsrfException;
import org.springframework.security.web.csrf.HttpSessionCsrfTokenRepository;
import org.springframework.web.filter.OncePerRequestFilter;
import tools.jackson.databind.ObjectMapper;

@Configuration(proxyBeanMethods = false)
@EnableWebSecurity
@EnableConfigurationProperties(AuthProperties.class)
public class SecurityConfig {
  @Bean
  PasswordEncoder passwordEncoder() {
    return Pbkdf2PasswordEncoder.defaultsForSpringSecurity_v5_8();
  }

  @Bean
  AuthenticationManager authenticationManager(
      AccountService accounts, AuthProperties properties, PasswordEncoder encoder) {
    accounts.configureAdmin(properties);
    var provider = new DaoAuthenticationProvider(accounts);
    provider.setPasswordEncoder(encoder);
    return new ProviderManager(provider);
  }

  @Bean
  SecurityContextRepository securityContextRepository() {
    return new DelegatingSecurityContextRepository(
        new RequestAttributeSecurityContextRepository(), new HttpSessionSecurityContextRepository());
  }

  @Bean
  HttpSessionCsrfTokenRepository csrfTokenRepository() {
    return new HttpSessionCsrfTokenRepository();
  }

  @Bean
  SessionAuthenticationStrategy sessionAuthenticationStrategy(
      HttpSessionCsrfTokenRepository csrfTokens) {
    return new CompositeSessionAuthenticationStrategy(List.of(
        new ChangeSessionIdAuthenticationStrategy(), new CsrfAuthenticationStrategy(csrfTokens)));
  }

  @Bean
  SecurityFilterChain securityFilterChain(
      HttpSecurity http,
      AuthProperties properties,
      AccountService accounts,
      SecurityContextRepository contexts,
      HttpSessionCsrfTokenRepository csrfTokens,
      ObjectMapper mapper) throws Exception {
    if (!properties.isEnabled()) {
      return http
          .cors(Customizer.withDefaults())
          .csrf(AbstractHttpConfigurer::disable)
          .requestCache(AbstractHttpConfigurer::disable)
          .addFilterBefore(
              singleUserAuthenticationFilter(accounts), AnonymousAuthenticationFilter.class)
          .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
          .build();
    }

    return http
        .cors(Customizer.withDefaults())
        .csrf(csrf -> csrf.csrfTokenRepository(csrfTokens))
        .securityContext(config -> config.securityContextRepository(contexts))
        .requestCache(AbstractHttpConfigurer::disable)
        .addFilterBefore(
            activeAccountCheckFilter(accounts, mapper), AuthorizationFilter.class)
        .authorizeHttpRequests(auth -> auth
            .dispatcherTypeMatchers(DispatcherType.ERROR, DispatcherType.ASYNC).permitAll()
            .requestMatchers(HttpMethod.GET, "/api/auth/csrf", "/api/auth/config", "/actuator/health")
            .permitAll()
            .requestMatchers(HttpMethod.POST, "/api/auth/login", "/api/auth/register").permitAll()
            .requestMatchers(HttpMethod.GET, "/api/auth/session").authenticated()
            .requestMatchers(HttpMethod.PUT, "/api/auth/password").authenticated()
            .requestMatchers(HttpMethod.POST, "/api/auth/logout").authenticated()
            .requestMatchers("/api/auth/users", "/api/auth/users/**").hasRole("ADMIN")
            .requestMatchers("/api/resumes", "/api/resumes/**").authenticated()
            // 尚未完成数据隔离的业务接口暂仅管理员可访问，随后续 PR 逐模块开放。
            .anyRequest().hasRole("ADMIN"))
        .exceptionHandling(errors -> errors
            .authenticationEntryPoint((request, response, error) ->
                writeLoginRequired(response, mapper))
            .accessDeniedHandler((request, response, error) -> {
              String requestUri = request.getRequestURI();
              boolean isPublicAuthPost =
                  (request.getContextPath() + "/api/auth/login").equals(requestUri)
                      || (request.getContextPath() + "/api/auth/register").equals(requestUri);
              if (error instanceof CsrfException
                  && SecurityContextHolder.getContext().getAuthentication() == null
                  && !isPublicAuthPost) {
                writeLoginRequired(response, mapper);
              } else {
                String message = error instanceof CsrfException
                    ? "请求校验失败，请刷新页面后重试" : "当前账号无权访问";
                writeJson(response, mapper, 403, Result.error(ErrorCode.FORBIDDEN, message));
              }
            }))
        .logout(logout -> logout
            .logoutUrl("/api/auth/logout")
            .deleteCookies("INTERVIEW_SESSION")
            .logoutSuccessHandler((request, response, authentication) ->
                writeJson(response, mapper, 200, Result.success())))
        .build();
  }

  private static OncePerRequestFilter singleUserAuthenticationFilter(AccountService accounts) {
    return new OncePerRequestFilter() {
      @Override
      protected void doFilterInternal(
          HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
          throws ServletException, IOException {
        if (SecurityContextHolder.getContext().getAuthentication() == null) {
          AccountPrincipal principal = accounts.getSingleUserPrincipal();
          var auth = UsernamePasswordAuthenticationToken.authenticated(
              principal, null, principal.getAuthorities());
          var context = SecurityContextHolder.createEmptyContext();
          context.setAuthentication(auth);
          SecurityContextHolder.setContext(context);
        }
        filterChain.doFilter(request, response);
      }
    };
  }

  private static OncePerRequestFilter activeAccountCheckFilter(
      AccountService accounts, ObjectMapper mapper) {
    return new OncePerRequestFilter() {
      @Override
      protected void doFilterInternal(
          HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
          throws ServletException, IOException {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null
            && authentication.getPrincipal() instanceof AccountPrincipal principal
            && !accounts.isAccountEnabled(principal.getUserId())) {
          var session = request.getSession(false);
          if (session != null) {
            session.invalidate();
          }
          SecurityContextHolder.clearContext();
          writeJson(
              response,
              mapper,
              401,
              Result.error(ErrorCode.UNAUTHORIZED, "账号已被禁用，请联系管理员"));
          return;
        }
        filterChain.doFilter(request, response);
      }
    };
  }

  private static void writeLoginRequired(HttpServletResponse response, ObjectMapper mapper)
      throws IOException {
    writeJson(response, mapper, 401, Result.error(ErrorCode.UNAUTHORIZED, "请先登录"));
  }

  private static void writeJson(
      HttpServletResponse response, ObjectMapper mapper, int status, Result<?> result)
      throws IOException {
    response.setStatus(status);
    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
    mapper.writeValue(response.getOutputStream(), result);
  }
}
