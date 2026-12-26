package app.calistio.backend.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import app.calistio.backend.entity.AppUser;
import app.calistio.backend.repository.UserRepository;
import app.calistio.backend.service.JwtService;
import jakarta.servlet.FilterChain;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetails;

@ExtendWith(MockitoExtension.class)
class JwtAuthenticationFilterTest {

  @Mock private JwtService jwtService;
  @Mock private UserRepository userRepository;
  @Mock private FilterChain filterChain;

  @InjectMocks private JwtAuthenticationFilter filter;

  private MockHttpServletRequest request;
  private MockHttpServletResponse response;

  @BeforeEach
  void setUp() {
    SecurityContextHolder.clearContext();
    request = new MockHttpServletRequest();
    response = new MockHttpServletResponse();
  }

  @AfterEach
  void tearDown() {
    SecurityContextHolder.clearContext();
  }

  @Test
  @DisplayName("Should continue filter chain without auth when Authorization header is missing")
  void doFilterInternal_missingAuthorizationHeader_skipsAuthentication() throws Exception {
    // when
    filter.doFilterInternal(request, response, filterChain);

    // then
    verify(filterChain).doFilter(request, response);
    verifyNoInteractions(jwtService, userRepository);
    assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
  }

  @ParameterizedTest
  @ValueSource(strings = {"Basic dXNlcjpwYXNz", "Bearer", "Token abc123", ""})
  @DisplayName("Should continue filter chain without auth for non-Bearer Authorization headers")
  void doFilterInternal_nonBearerAuthorizationHeader_skipsAuthentication(String headerValue)
      throws Exception {
    // given
    request.addHeader("Authorization", headerValue);

    // when
    filter.doFilterInternal(request, response, filterChain);

    // then
    verify(filterChain).doFilter(request, response);
    verifyNoInteractions(jwtService, userRepository);
    assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
  }

  @Test
  @DisplayName("Should continue filter chain without auth when JWT token is invalid")
  void doFilterInternal_invalidToken_skipsAuthentication() throws Exception {
    // given
    request.addHeader("Authorization", "Bearer invalid-token");
    when(jwtService.isTokenValid("invalid-token")).thenReturn(false);

    // when
    filter.doFilterInternal(request, response, filterChain);

    // then
    verify(filterChain).doFilter(request, response);
    verify(jwtService).isTokenValid("invalid-token");
    verify(jwtService, never()).extractUserId("invalid-token");
    verifyNoInteractions(userRepository);
    assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
  }

  @Test
  @DisplayName("Should keep existing authentication when SecurityContext is already populated")
  void doFilterInternal_existingAuthentication_preservesExistingAuth() throws Exception {
    // given
    Authentication existingAuth =
        new UsernamePasswordAuthenticationToken("existingUser", null, List.of());
    SecurityContextHolder.getContext().setAuthentication(existingAuth);
    request.addHeader("Authorization", "Bearer valid-token");
    when(jwtService.isTokenValid("valid-token")).thenReturn(true);

    // when
    filter.doFilterInternal(request, response, filterChain);

    // then
    verify(filterChain).doFilter(request, response);
    verify(jwtService).isTokenValid("valid-token");
    verify(jwtService, never()).extractUserId("valid-token");
    verifyNoInteractions(userRepository);
    assertThat(SecurityContextHolder.getContext().getAuthentication()).isSameAs(existingAuth);
  }

  @Test
  @DisplayName("Should skip repository lookup when extracted userId is null")
  void doFilterInternal_nullUserId_skipsAuthentication() throws Exception {
    // given
    request.addHeader("Authorization", "Bearer valid-token");
    when(jwtService.isTokenValid("valid-token")).thenReturn(true);
    when(jwtService.extractUserId("valid-token")).thenReturn(null);

    // when
    filter.doFilterInternal(request, response, filterChain);

    // then
    verify(filterChain).doFilter(request, response);
    verifyNoInteractions(userRepository);
    assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
  }

  @Test
  @DisplayName("Should not authenticate when user for token userId does not exist")
  void doFilterInternal_userNotFound_skipsAuthentication() throws Exception {
    // given
    request.addHeader("Authorization", "Bearer valid-token");
    when(jwtService.isTokenValid("valid-token")).thenReturn(true);
    when(jwtService.extractUserId("valid-token")).thenReturn(99L);
    when(userRepository.findById(99L)).thenReturn(Optional.empty());

    // when
    filter.doFilterInternal(request, response, filterChain);

    // then
    verify(filterChain).doFilter(request, response);
    verify(userRepository).findById(99L);
    assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
  }

  @Test
  @DisplayName("Should set Authentication with WebAuthenticationDetails when token and user valid")
  void doFilterInternal_validTokenAndExistingUser_authenticatesUser() throws Exception {
    // given
    AppUser user =
        AppUser.builder()
            .id(1L)
            .username("john_doe")
            .email("john@example.com")
            .password("hashed")
            .build();
    request.addHeader("Authorization", "Bearer valid-token");
    request.setRemoteAddr("127.0.0.1");
    when(jwtService.isTokenValid("valid-token")).thenReturn(true);
    when(jwtService.extractUserId("valid-token")).thenReturn(1L);
    when(userRepository.findById(1L)).thenReturn(Optional.of(user));

    // when
    filter.doFilterInternal(request, response, filterChain);

    // then
    verify(filterChain).doFilter(request, response);
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    assertThat(auth).isInstanceOf(UsernamePasswordAuthenticationToken.class);
    assertThat(auth.getPrincipal()).isSameAs(user);
    assertThat(auth.getCredentials()).isNull();
    assertThat(auth.getAuthorities()).isEmpty();
    assertThat(auth.getDetails()).isInstanceOf(WebAuthenticationDetails.class);
  }

  @Test
  @DisplayName("Should execute filter via public doFilter entry point")
  void doFilter_delegatesToDoFilterInternal() throws Exception {
    // given
    FilterChain chain = mock(FilterChain.class);

    // when
    filter.doFilter(request, response, chain);

    // then
    verify(chain).doFilter(request, response);
  }
}
