package com.siddu.agent.github.security;



import com.siddu.agent.config.GitHubProperties;
import io.jsonwebtoken.Jwts;
import org.bouncycastle.openssl.PEMKeyPair;
import org.bouncycastle.openssl.PEMParser;
import org.bouncycastle.openssl.jcajce.JcaPEMKeyConverter;
import org.bouncycastle.asn1.pkcs.PrivateKeyInfo;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.StringReader;
import java.nio.file.Files;
import java.security.PrivateKey;
import java.time.Instant;
import java.util.Date;

@Service
public class GitHubAppJwtService {

    private final GitHubProperties properties;
    private final PrivateKey privateKey;

    public GitHubAppJwtService(GitHubProperties properties) {
        this.properties = properties;
        this.privateKey = loadPrivateKey();
    }

    private PrivateKey loadPrivateKey() {
        try {
            String pemContent = Files.readString(
                    properties.privateKeyPath()
            );

            try (PEMParser parser =
                         new PEMParser(new StringReader(pemContent))) {

                Object pemObject = parser.readObject();

                JcaPEMKeyConverter converter =
                        new JcaPEMKeyConverter();

                if (pemObject instanceof PEMKeyPair keyPair) {
                    return converter.getKeyPair(keyPair).getPrivate();
                }

                if (pemObject instanceof PrivateKeyInfo privateKeyInfo) {
                    return converter.getPrivateKey(privateKeyInfo);
                }

                throw new IllegalStateException(
                        "Unsupported GitHub private key format"
                );
            }

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Unable to load GitHub App private key", e
            );
        }
    }

    public String generateAppJwt() {

        Instant now = Instant.now();

        return Jwts.builder()
                .issuer(properties.id())
                .issuedAt(Date.from(now.minusSeconds(60)))
                .expiration(Date.from(now.plusSeconds(9 * 60)))
                .signWith(privateKey, Jwts.SIG.RS256)
                .compact();
    }
}
