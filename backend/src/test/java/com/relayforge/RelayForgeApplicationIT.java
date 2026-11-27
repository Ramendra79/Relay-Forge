package com.relayforge;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.web.SecurityFilterChain;

import com.relayforge.config.RelayForgeProperties;
import com.relayforge.support.IntegrationTest;

@IntegrationTest
class RelayForgeApplicationIT {

    @Autowired
    private ApplicationContext context;

    @Test
    void contextStartsWithFoundationBeans() {
        assertThat(context.getBeansOfType(SecurityFilterChain.class)).hasSize(1);
        assertThat(context.getBean(JwtDecoder.class)).isNotNull();
        assertThat(context.getBean(RelayForgeProperties.class).cors().allowedOrigins())
                .containsExactly("http://localhost:3000");
    }
}
