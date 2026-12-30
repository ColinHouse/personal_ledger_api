package com.wu;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.wu.service.AccountsService;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = "jwt.secret=only-for-test-only-for-test-only-for-test")
@AutoConfigureMockMvc
class LedgerAuthenticationTest {

    private static final String ACCOUNTS = "/api/ledger/accounts/list";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JwtEncoder encoder;

    @MockitoBean
    private AccountsService accountsService;

    @Test
    void swaggerAttachesTheBearerTokenToAgentAndSetupRequests() throws Exception {
        var spec = mvc.perform(get("/v3/api-docs")).andExpect(status().isOk());
        for (String path : new String[]{"/api/agent/chat", "/api/agent/confirm", "/api/agent/cancel", "/api/ledger/setup"}) {
            spec.andExpect(jsonPath("$.paths['" + path + "'].post.security[0].bearerAuth").isArray());
        }
        spec.andExpect(jsonPath("$.paths['/api/auth/demo'].post.security").doesNotExist())
                .andExpect(jsonPath("$.components.schemas.Chat.properties.useAi.example").value(false));
    }

    @Test
    void anonymousRequestsStopBeforeTheController() throws Exception {
        mvc.perform(get(ACCOUNTS).param("userId", "2"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, "Bearer"))
                .andExpect(jsonPath("$.code").value(401));
        mvc.perform(post("/api/ledger/transactions/add"))
                .andExpect(status().isUnauthorized());
        verifyNoInteractions(accountsService);
    }

    @Test
    void signedIdentityWinsOverQueryParameter() throws Exception {
        mvc.perform(get(ACCOUNTS).param("userId", "2")
                        .header(HttpHeaders.AUTHORIZATION, bearer(1L, Instant.now().plusSeconds(120))))
                .andExpect(status().isOk());
        verify(accountsService).listAccounts(1L);
    }

    @Test
    void expiredOrIncompleteTokensAreRejected() throws Exception {
        Instant future = Instant.now().plusSeconds(120);
        for (String authorization : new String[] {
                "Bearer invalid", bearer(1L, Instant.now().minusSeconds(5)), bearer(1L, null),
                bearer(null, future), bearer(0L, future), bearer("2", future)
        }) {
            mvc.perform(get(ACCOUNTS).header(HttpHeaders.AUTHORIZATION, authorization))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.code").value(401));
        }
        verifyNoInteractions(accountsService);
    }

    private String bearer(Object userId, Instant expiresAt) {
        JwtClaimsSet.Builder claims = JwtClaimsSet.builder().issuedAt(Instant.now().minusSeconds(60));
        if (userId != null) {
            claims.claim("userId", userId);
        }
        if (expiresAt != null) {
            claims.expiresAt(expiresAt);
        }
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return "Bearer " + encoder.encode(JwtEncoderParameters.from(header, claims.build())).getTokenValue();
    }
}
