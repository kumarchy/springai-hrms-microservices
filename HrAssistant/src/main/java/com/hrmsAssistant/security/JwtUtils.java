package com.hrmsAssistant.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.security.Key;
import java.util.Date;
import java.util.List;

@Component
public class JwtUtils {
    private String jwtSecret = "addfhjt18749626wfrjwmkdsoiethe78891fkkejiosw684fwkejtois96287wwiomvmfjnthiw14775swioegfkjla78";
    private int jwtExpirationMs = 172800000;

    public String getJwtFromHeader(HttpServletRequest request){
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken!=null && bearerToken.startsWith("Bearer ")){
            return bearerToken.substring(7);
        }
        return null;
    }

    public String generateToken(String userId, String employeeId, String email, String role){
        JwtBuilder builder = Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("email", email)
                .claim("roles", List.of(role))
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + jwtExpirationMs));

        if (employeeId != null) {
            builder.claim("employeeId", employeeId);
        }
        return builder.signWith(key()).compact();
    }

    // it converts jwtsecret into cryptographic secret which sign jwt tokens
    private Key key(){
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret));
    }

    public boolean validateJwtToken(String jwtToken){
        try {
            Jwts.parser().verifyWith((SecretKey) key()).build()
                    .parseSignedClaims(jwtToken);
        }catch (Exception e){
            e.printStackTrace();
        }

        return true;
    }

    public String getUserIdFromToken(String jwt){
        return Jwts.parser().verifyWith((SecretKey) key())
                .build().parseSignedClaims(jwt)
                .getPayload().getSubject();
    }

    public Claims getAllClaims(String jwt){
        return Jwts.parser().verifyWith((SecretKey) key())
                .build().parseSignedClaims(jwt).getPayload();
    }

}
