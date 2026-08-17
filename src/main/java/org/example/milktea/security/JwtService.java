package org.example.milktea.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JwtService {

    @Value("${app.jwt.secret}")
    private String secret;

    @Value("${app.jwt.access-expiration}")
    private long accessExpiration;

    @Value("${app.jwt.refresh-expiration}")
    private long refreshExpiration;


    private SecretKey getSigningKey() {

        byte[] keyBytes =
                Decoders.BASE64.decode(secret);

        return Keys.hmacShaKeyFor(
                keyBytes
        );
    }


    // =============================
    // ACCESS TOKEN
    // =============================

    public String generateAccessToken(
            UserPrincipal userPrincipal
    ) {

        Date now = new Date();

        return Jwts.builder()

                .subject(
                        userPrincipal.getUsername()
                )

                .claim(
                        "role",
                        userPrincipal
                                .getUser()
                                .getRole()
                )

                .claim(
                        "type",
                        "access"
                )

                .issuedAt(now)

                .expiration(
                        new Date(
                                now.getTime()
                                        + accessExpiration
                        )
                )

                .signWith(
                        getSigningKey()
                )

                .compact();
    }


    // =============================
    // REFRESH TOKEN
    // =============================

    public String generateRefreshToken(
            UserPrincipal userPrincipal
    ) {

        Date now = new Date();

        return Jwts.builder()

                .subject(
                        userPrincipal.getUsername()
                )

                .claim(
                        "type",
                        "refresh"
                )

                .issuedAt(now)

                .expiration(
                        new Date(
                                now.getTime()
                                        + refreshExpiration
                        )
                )

                .signWith(
                        getSigningKey()
                )

                .compact();
    }


    // =============================
    // PARSE TOKEN
    // =============================

    public Claims extractAllClaims(
            String token
    ) {

        return Jwts.parser()

                .verifyWith(
                        getSigningKey()
                )

                .build()

                .parseSignedClaims(token)

                .getPayload();
    }


    public String extractEmail(
            String token
    ) {

        return extractAllClaims(token)
                .getSubject();
    }


    public String extractTokenType(
            String token
    ) {

        return extractAllClaims(token)
                .get(
                        "type",
                        String.class
                );
    }


    public boolean isAccessTokenValid(
            String token,
            UserDetails userDetails
    ) {

        Claims claims =
                extractAllClaims(token);

        String email =
                claims.getSubject();

        String type =
                claims.get(
                        "type",
                        String.class
                );

        return email.equals(
                userDetails.getUsername()
        )
                && "access".equals(type)
                && claims.getExpiration()
                .after(new Date());
    }
}