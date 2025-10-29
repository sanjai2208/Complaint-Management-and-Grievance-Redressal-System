package com.project.cms.security;

import com.project.cms.model.Role;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.time.Instant;
import java.util.Date;
import java.util.Set;
import java.util.stream.Collectors;
@Service
public class JwtTokenService {

    private final JwtProperties props;
    public JwtTokenService(JwtProperties props){
        this.props = props;
    }

    public String generateToken(String subjectEmail, Set<Role> roles){
        Instant now = Instant.now();
        Instant exp = now.plusSeconds(props.getExpirationSeconds());
        Key key = signingKey();
        return Jwts.builder()
                .setIssuer(props.getIssuer())
                .setSubject(subjectEmail)
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(exp))
                .claim("roles", roles.stream().map(Enum::name).collect(Collectors.toList()))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }
    public Jws<Claims> parseAndValidate(String token) throws JwtException{
        return Jwts.parserBuilder()
                .requireIssuer(props.getIssuer())
                .setSigningKey(signingKey())
                .build()
                .parseClaimsJws(token);
    }
    private Key signingKey(){
        return  Keys.hmacShaKeyFor(props.getSecret().getBytes(StandardCharsets.UTF_8));
    }
}
