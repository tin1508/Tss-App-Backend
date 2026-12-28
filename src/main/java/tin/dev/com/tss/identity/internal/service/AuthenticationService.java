package tin.dev.com.tss.identity.internal.service;

import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

import jakarta.transaction.Transactional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import tin.dev.com.tss.common.exception.AppException;
import tin.dev.com.tss.common.exception.ErrorCode;
import tin.dev.com.tss.identity.internal.dto.request.AuthenticationRequest;
import tin.dev.com.tss.identity.internal.dto.request.IntrospectRequest;
import tin.dev.com.tss.identity.internal.dto.request.LogoutRequest;
import tin.dev.com.tss.identity.internal.dto.request.RefreshTokenRequest;
import tin.dev.com.tss.identity.internal.dto.response.AuthenticationResponse;
import tin.dev.com.tss.identity.internal.dto.response.IntrospectResponse;
import tin.dev.com.tss.identity.internal.entity.InvalidatedToken;
import tin.dev.com.tss.identity.internal.entity.User;
import tin.dev.com.tss.identity.internal.repository.InvalidatedTokenRepository;
import tin.dev.com.tss.identity.internal.repository.UserRepository;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class AuthenticationService {
    UserRepository userRepository;
    InvalidatedTokenRepository invalidatedTokenRepository;
    PasswordEncoder passwordEncoder;

    static String ACCESS_TOKEN = "access";
    static String REFRESH_TOKEN = "refresh";
    static String TOKEN_ISSUER = "tindev.com";

    @NonFinal
    @Value("${jwt.signerKey}")
    protected String SIGNER_KEY;

    @NonFinal
    @Value("${jwt.access-token-duration}")
    protected long ACCESS_TOKEN_DURATION;

    @NonFinal
    @Value("${jwt.refresh-token-duration}")
    protected long REFRESH_TOKEN_DURATION;

    // verify token
    @Transactional
    public IntrospectResponse introspect(IntrospectRequest request) throws ParseException, JOSEException {
        boolean isValid;

        try {
            var signedJWT = verifyToken(request.token(), false);
            String username = signedJWT.getJWTClaimsSet()
                    .getSubject();
            isValid = userRepository.findByUsername(username)
                    .map(User::isActive)
                    .orElse(false);
        } catch (AppException ex) {
            isValid = false;
        }

        return IntrospectResponse.builder().valid(isValid).build();
    }

    @Transactional
    public AuthenticationResponse authenticate(
            AuthenticationRequest request
    ) {
        if (request.username() == null
                || request.username().isBlank()
                || request.password() == null
                || request.password().isBlank()) {
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }

        String identifier = request.username().trim();

        var user = userRepository
                .findByEmailOrUsername(identifier, identifier)
                .orElseThrow(() ->
                        new AppException(ErrorCode.UNAUTHENTICATED));

        boolean authenticated = passwordEncoder.matches(
                request.password(),
                user.getPassword()
        );

        if (!authenticated) {
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }

        if(!user.isActive()){
            throw new AppException(ErrorCode.USER_NOT_ACTIVE);
        }
        var accessToken = generateAccessToken(user);
        var refreshToken = generateRefreshToken(user);

        return AuthenticationResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .authenticated(true)
                .build();
    }

    @Transactional(rollbackOn = Exception.class)
    public AuthenticationResponse refreshToken(RefreshTokenRequest request) throws ParseException, JOSEException {

        // verify the refresh token
        var signedJwt = verifyToken(request.token(), true);
        var claims = signedJwt.getJWTClaimsSet();

        // extract token information
        var jit = claims.getJWTID();
        var expiryTime = claims.getExpirationTime();
        var username = claims.getSubject();

        InvalidatedToken invalidatedToken = InvalidatedToken.builder()
                .id(jit)
                .expiryTime(expiryTime.toInstant())
                .build();
        invalidatedTokenRepository.save(invalidatedToken);

        var user = userRepository
                .findByEmailOrUsername(username, username)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        // check user status
        if (!user.isActive()) {
            throw new AppException(ErrorCode.USER_NOT_ACTIVE);
        }
        consume(claims);

        // generate new tokens
        var accessToken = generateAccessToken(user);
        var refreshToken = generateRefreshToken(user);

        return AuthenticationResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .authenticated(true)
                .build();
    }

    @Transactional
    public void logout(LogoutRequest request) throws ParseException, JOSEException {
        try {
            var signToken = verifyToken(request.token(), true);
            String jit = signToken.getJWTClaimsSet().getJWTID();
            Date expiryTime = signToken.getJWTClaimsSet().getExpirationTime();

            InvalidatedToken invalidatedToken = InvalidatedToken.builder()
                    .id(jit)
                    .expiryTime(expiryTime.toInstant())
                    .build();
            invalidatedTokenRepository.save(invalidatedToken);
        } catch (AppException ex) {
            log.info("Token already expired");
        }
    }

    private void consume(JWTClaimsSet claims){
        int rows = invalidatedTokenRepository.consumeOnce(
                claims.getJWTID(), claims.getExpirationTime().toInstant()
        );
        if(rows != 1) throw new AppException(ErrorCode.UNAUTHENTICATED);
    }

    private SignedJWT verifyToken(
            String token,
            boolean isRefresh
    ) throws JOSEException, ParseException {

        if (token == null || token.isBlank()) {
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }

        SignedJWT signedJWT;

        try {
            signedJWT = SignedJWT.parse(token);
        } catch (ParseException ex) {
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }

        // 1. Validate signing algorithm
        if (!JWSAlgorithm.HS512.equals(
                signedJWT.getHeader().getAlgorithm())) {
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }

        // 2. Validate signature
        JWSVerifier verifier = new MACVerifier(
                SIGNER_KEY.getBytes(StandardCharsets.UTF_8)
        );

        if (!signedJWT.verify(verifier)) {
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }

        JWTClaimsSet claims;

        try {
            claims = signedJWT.getJWTClaimsSet();
        } catch (ParseException ex) {
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }

        // 3. Validate issuer
        if (!TOKEN_ISSUER.equals(claims.getIssuer())) {
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }

        // 4. Validate token type
        String expectedType = isRefresh
                ? REFRESH_TOKEN
                : ACCESS_TOKEN;

        if (!expectedType.equals(claims.getClaim("type"))) {
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }

        // 5. Validate expiration
        Date expiryTime = claims.getExpirationTime();

        if (expiryTime == null
                || !expiryTime.toInstant().isAfter(Instant.now())) {
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }

        // 6. Validate required claims
        String jwtId = claims.getJWTID();
        String subject = claims.getSubject();

        if (jwtId == null || jwtId.isBlank()
                || subject == null || subject.isBlank()) {
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }

        // 7. Check invalidated tokens
        if (invalidatedTokenRepository.existsById(jwtId)) {
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }

        return signedJWT;
    }

    private String generateAccessToken(User user) {
        return generateToken(
                user,
                ACCESS_TOKEN,
                ACCESS_TOKEN_DURATION
        );
    }

    private String generateRefreshToken(User user) {
        return generateToken(
                user,
                REFRESH_TOKEN,
                REFRESH_TOKEN_DURATION
        );
    }
    private String generateToken(User user, String tokenType, long expirationTime) {
        // create header and use HS512 to sign token
        JWSHeader header = new JWSHeader(JWSAlgorithm.HS512);

        // create payload
        // claims are data in body
        JWTClaimsSet jwtClaimsSet = new JWTClaimsSet.Builder()
                .subject(user.getUsername()) // identify who is logging in
                .issuer(TOKEN_ISSUER) // domain name
                .issueTime(new Date()) // issued time
                .expirationTime(new Date(
                        Instant.now().plus(expirationTime, ChronoUnit.SECONDS).toEpochMilli()))
                .jwtID(UUID.randomUUID().toString())
                .claim("scope", buildScope(user))
                .claim("type", tokenType)
                .build();
        Payload payload = new Payload(jwtClaimsSet.toJSONObject());
        JWSObject jwsObject = new JWSObject(header, payload);

        // sign token
        try {
            jwsObject.sign(new MACSigner(SIGNER_KEY.getBytes(StandardCharsets.UTF_8)));
            return jwsObject.serialize();
        } catch (JOSEException e) {
            log.error("Cannot create token", e);
            throw new RuntimeException(e);
        }
    }

    private String buildScope(User user) {
        Set<String> authorities = new HashSet<>();

        if (!CollectionUtils.isEmpty(user.getRoles())) {
            user.getRoles().forEach(role -> {
                authorities.add("ROLE_" + role.getName());
                if (!CollectionUtils.isEmpty(role.getPermissions()))
                    role.getPermissions().forEach(permission -> authorities.add(permission.getName()));
            });
        }
        return String.join(" ", authorities);
    }
}
