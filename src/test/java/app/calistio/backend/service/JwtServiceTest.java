package app.calistio.backend.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import app.calistio.backend.entity.AppUser;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.io.DecodingException;
import io.jsonwebtoken.security.WeakKeyException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class JwtServiceTest {

  private static final String SECRET =
      "dGVzdC1qd3Qtc2VjcmV0LWtleS1mb3ItY2FsaXN0aW8tYmFja2VuZC0yNTYtYml0cw==";
  private static final String OTHER_SECRET =
      "YW5vdGhlci1qd3Qtc2VjcmV0LWtleS1mb3ItY2FsaXN0aW8tYmFja2VuZC10ZXN0cw==";

  private final JwtService jwtService = new JwtService(SECRET, 24L);

  @Test
  @DisplayName("Should generate valid token and extract username and userId")
  void generateToken_validUser_extractsClaimsAndValidates() {
    // given
    AppUser user =
        AppUser.builder().id(42L).username("calisthenics_pro").email("pro@calist.io").build();

    // when
    String token = jwtService.generateToken(user);

    // then
    assertThat(token).isNotBlank();
    assertThat(jwtService.isTokenValid(token)).isTrue();
    assertThat(jwtService.extractUsername(token)).isEqualTo("calisthenics_pro");
    assertThat(jwtService.extractUserId(token)).isEqualTo(42L);
  }

  @Test
  @DisplayName("Should accurately extract large Long userId from token")
  void generateToken_largeUserId_extractsExactLong() {
    // given
    long largeId = 10_000_000_000L;
    AppUser user = AppUser.builder().id(largeId).username("big_id_user").build();

    // when
    String token = jwtService.generateToken(user);

    // then
    assertThat(jwtService.isTokenValid(token)).isTrue();
    assertThat(jwtService.extractUserId(token)).isEqualTo(largeId);
  }

  @Test
  @DisplayName("Should return null userId when token was generated for user without id")
  void generateToken_nullUserId_extractsNullUserId() {
    // given
    AppUser user = AppUser.builder().id(null).username("no_id_user").build();

    // when
    String token = jwtService.generateToken(user);

    // then
    assertThat(jwtService.isTokenValid(token)).isTrue();
    assertThat(jwtService.extractUsername(token)).isEqualTo("no_id_user");
    assertThat(jwtService.extractUserId(token)).isNull();
  }

  @Test
  @DisplayName("Should return null username when token was generated for user without username")
  void generateToken_nullUsername_extractsNullUsername() {
    // given
    AppUser user = AppUser.builder().id(7L).username(null).build();

    // when
    String token = jwtService.generateToken(user);

    // then
    assertThat(jwtService.isTokenValid(token)).isTrue();
    assertThat(jwtService.extractUsername(token)).isNull();
    assertThat(jwtService.extractUserId(token)).isEqualTo(7L);
  }

  @Test
  @DisplayName("Should reject expired token and throw ExpiredJwtException on claim extraction")
  void isTokenValid_expiredToken_returnsFalseAndExtractionThrows() {
    // given
    JwtService expiredJwtService = new JwtService(SECRET, -1L);
    AppUser user = AppUser.builder().id(1L).username("expired_user").build();
    String expiredToken = expiredJwtService.generateToken(user);

    // when
    boolean valid = jwtService.isTokenValid(expiredToken);

    // then
    assertThat(valid).isFalse();
    assertThatThrownBy(() -> jwtService.extractUsername(expiredToken))
        .isInstanceOf(ExpiredJwtException.class);
    assertThatThrownBy(() -> jwtService.extractUserId(expiredToken))
        .isInstanceOf(ExpiredJwtException.class);
  }

  @Test
  @DisplayName("Should return false for token signed with a different secret key")
  void isTokenValid_tokenSignedWithDifferentKey_returnsFalse() {
    // given
    JwtService otherJwtService = new JwtService(OTHER_SECRET, 24L);
    AppUser user = AppUser.builder().id(1L).username("other_key_user").build();
    String foreignToken = otherJwtService.generateToken(user);

    // when
    boolean valid = jwtService.isTokenValid(foreignToken);

    // then
    assertThat(valid).isFalse();
  }

  @Test
  @DisplayName("Should return false for tampered token signature")
  void isTokenValid_tamperedToken_returnsFalse() {
    // given
    AppUser user = AppUser.builder().id(1L).username("tampered_user").build();
    String validToken = jwtService.generateToken(user);
    char lastChar = validToken.charAt(validToken.length() - 1);
    char replacement = (lastChar == 'A') ? 'B' : 'A';
    String tamperedToken = validToken.substring(0, validToken.length() - 1) + replacement;

    // when
    boolean valid = jwtService.isTokenValid(tamperedToken);

    // then
    assertThat(valid).isFalse();
  }

  @ParameterizedTest
  @ValueSource(strings = {"not.a.valid.jwt", "random-string", "a.b.c"})
  @DisplayName("Should return false and throw JwtException for malformed tokens")
  void isTokenValid_malformedToken_returnsFalseAndExtractionThrows(String malformedToken) {
    // when
    boolean valid = jwtService.isTokenValid(malformedToken);

    // then
    assertThat(valid).isFalse();
    assertThatThrownBy(() -> jwtService.extractUsername(malformedToken))
        .isInstanceOf(JwtException.class);
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {"   "})
  @DisplayName("Should return false for null, empty, or blank tokens")
  void isTokenValid_nullEmptyOrBlankToken_returnsFalse(String token) {
    // when
    boolean valid = jwtService.isTokenValid(token);

    // then
    assertThat(valid).isFalse();
  }

  @Test
  @DisplayName("Should throw WeakKeyException when secret key is shorter than 256 bits")
  void constructor_weakSecret_throwsWeakKeyException() {
    // given
    String shortBase64Secret =
        Base64.getEncoder().encodeToString("short".getBytes(StandardCharsets.UTF_8));

    // when / then
    assertThatThrownBy(() -> new JwtService(shortBase64Secret, 24L))
        .isInstanceOf(WeakKeyException.class);
  }

  @Test
  @DisplayName("Should throw DecodingException when secret is not valid Base64")
  void constructor_invalidBase64Secret_throwsDecodingException() {
    // given
    String invalidBase64 = "not-valid-base64!@#$";

    // when / then
    assertThatThrownBy(() -> new JwtService(invalidBase64, 24L))
        .isInstanceOf(DecodingException.class);
  }
}
