package com.relayforge.shared.web;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import jakarta.servlet.FilterChain;

import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class CorrelationIdFilterTest {

    private final CorrelationIdFilter filter = new CorrelationIdFilter();

    @Test
    void generatesIdWhenHeaderIsAbsent() throws Exception {
        MockHttpServletResponse response = run(new MockHttpServletRequest(), new AtomicReference<>());

        String id = response.getHeader(CorrelationIdFilter.HEADER_NAME);
        assertThat(id).isNotBlank();
        assertThat(UUID.fromString(id)).isNotNull();
    }

    @Test
    void reusesWellFormedClientId() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(CorrelationIdFilter.HEADER_NAME, "client-req-1234");
        AtomicReference<String> seenInMdc = new AtomicReference<>();

        MockHttpServletResponse response = run(request, seenInMdc);

        assertThat(response.getHeader(CorrelationIdFilter.HEADER_NAME)).isEqualTo("client-req-1234");
        assertThat(seenInMdc.get()).isEqualTo("client-req-1234");
    }

    @Test
    void replacesIdThatCouldInjectLogContent() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(CorrelationIdFilter.HEADER_NAME, "abc\nFAKE LOG LINE");

        MockHttpServletResponse response = run(request, new AtomicReference<>());

        assertThat(response.getHeader(CorrelationIdFilter.HEADER_NAME)).doesNotContain("\n", "FAKE");
    }

    @Test
    void clearsMdcAfterRequest() throws Exception {
        run(new MockHttpServletRequest(), new AtomicReference<>());

        assertThat(MDC.get(CorrelationIdFilter.MDC_KEY)).isNull();
    }

    private MockHttpServletResponse run(MockHttpServletRequest request, AtomicReference<String> seenInMdc)
            throws Exception {
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = (req, res) -> seenInMdc.set(MDC.get(CorrelationIdFilter.MDC_KEY));
        filter.doFilter(request, response, chain);
        return response;
    }
}
