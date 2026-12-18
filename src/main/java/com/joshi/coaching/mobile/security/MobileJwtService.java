package com.joshi.coaching.mobile.security;

import com.joshi.coaching.model.UserAccount;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

@Service
public class MobileJwtService {
    private final String secret; private final long expirySeconds;
    public MobileJwtService(@Value("${asmj.mobile.jwt.secret:}") String secret, @Value("${asmj.mobile.jwt.expiry-seconds:3600}") long expirySeconds){this.secret=secret;this.expirySeconds=expirySeconds;}
    private SecretKey key(){if(secret==null||secret.getBytes(StandardCharsets.UTF_8).length<32) throw new IllegalStateException("MOBILE_JWT_SECRET must be configured with at least 32 characters before mobile authentication is enabled."); return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));}
    public String createToken(UserAccount user){Instant now=Instant.now();return Jwts.builder().subject(user.getEmail()).claim("uid",user.getId()).claim("role",user.getRole().name()).issuedAt(Date.from(now)).expiration(Date.from(now.plusSeconds(expirySeconds))).signWith(key()).compact();}
    public String getSubject(String token){return claims(token).getSubject();}
    public boolean isValid(String token){try{return claims(token).getExpiration().after(new Date());}catch(Exception ex){return false;}}
    private Claims claims(String token){return Jwts.parser().verifyWith(key()).build().parseSignedClaims(token).getPayload();}
    public long getExpirySeconds(){return expirySeconds;}
}
