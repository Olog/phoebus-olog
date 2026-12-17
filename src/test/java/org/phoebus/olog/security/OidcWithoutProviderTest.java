/*
 * Copyright (C) 2026 The Olog contributors.
 *
 *  This program is free software; you can redistribute it and/or
 *  modify it under the terms of the GNU General Public License
 *  as published by the Free Software Foundation; either version 2
 *  of the License, or (at your option) any later version.
 *
 *  This program is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with this program; if not, write to the Free Software
 *  Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 */

package org.phoebus.olog.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.phoebus.olog.AuthenticationResource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.web.SpringJUnitWebConfig;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * <code>oidc</code> is listed in <code>authenticationProviders</code>, but no identity provider is configured
 * (no <code>ClientRegistrationRepository</code>). The service must start with OIDC login disabled.
 */
@SpringJUnitWebConfig(classes = {OidcWithoutProviderTest.TestConfig.class, WebSecurityConfig.class,
        OidcSecurityConfig.class, AuthenticationResource.class})
@TestPropertySource(properties = {"authenticationProviders=oidc", "spring.session.timeout=30"})
class OidcWithoutProviderTest {

    @Configuration
    @EnableWebMvc
    @EnableWebSecurity
    static class TestConfig {
    }

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private OidcSecurityConfig oidcSecurityConfig;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    @Test
    void passwordLoginOnlyIsAdvertised() {
        assertTrue(oidcSecurityConfig.authenticationOptions().passwordLogin());
        assertTrue(oidcSecurityConfig.authenticationOptions().oidcProviders().isEmpty());
    }

    @Test
    void authorizationEndpointDoesNotRedirect() throws Exception {
        int status = mockMvc.perform(get("/Olog/oauth2/authorization/test")).andReturn().getResponse().getStatus();
        assertEquals(4, status / 100, "expected a client error, got " + status);
    }

    @Test
    void protectedEndpointsStillRequireAuthentication() throws Exception {
        mockMvc.perform(put("/Olog/logs")).andExpect(status().isUnauthorized());
    }
}
