/*
 * Copyright The WildFly Authors
 * SPDX-License-Identifier: Apache-2.0
 */
package org.wildfly.extension.mcp;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertThrows;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.jboss.as.controller.OperationFailedException;
import org.jboss.dmr.ModelNode;
import org.junit.Test;

public class RequestStateSecretReferenceTestCase {

    @Test
    public void requiresStoreAndAliasAndRejectsUnsupportedFields() throws Exception {
        ModelNode reference = new ModelNode();
        reference.get("store").set("test-store");
        reference.get("alias").set("test-key");
        MCPSubsystemRegistrar.REQUEST_STATE_SECRET.getValidator().validateParameter("request-state-secret", reference);

        ModelNode missingStore = reference.clone();
        missingStore.remove("store");
        assertThrows(OperationFailedException.class, () -> MCPSubsystemRegistrar.REQUEST_STATE_SECRET.getValidator()
                .validateParameter("request-state-secret", missingStore));
        ModelNode missingAlias = reference.clone();
        missingAlias.remove("alias");
        assertThrows(OperationFailedException.class, () -> MCPSubsystemRegistrar.REQUEST_STATE_SECRET.getValidator()
                .validateParameter("request-state-secret", missingAlias));
        for (String field : new String[] {"clear-text", "type"}) {
            ModelNode unsupported = reference.clone();
            unsupported.get(field).set("unsupported");
            assertThrows(OperationFailedException.class, () -> MCPSubsystemRegistrar.REQUEST_STATE_SECRET.getValidator()
                    .validateParameter("request-state-secret", unsupported));
        }
    }

    @Test
    public void acceptsSecretKeyOfMinimumLength() {
        byte[] key = new byte[MCPEndpointConfiguration.MIN_REQUEST_STATE_SECRET_LENGTH];
        assertArrayEquals(key, MCPEndpointConfigurationProviderServiceConfigurator
                .validateRequestStateSecret(new SecretKeySpec(key, "AES"), "test-key"));
    }

    @Test
    public void rejectsSecretKeyTooShort() {
        SecretKey shortKey = new SecretKeySpec(new byte[MCPEndpointConfiguration.MIN_REQUEST_STATE_SECRET_LENGTH - 1], "AES");
        assertThrows(IllegalStateException.class, () -> MCPEndpointConfigurationProviderServiceConfigurator
                .validateRequestStateSecret(shortKey, "test-key"));
    }

    @Test
    public void rejectsSecretKeyWithoutEncodedForm() {
        SecretKey unencodable = new SecretKey() {
            @Override
            public String getAlgorithm() {
                return "AES";
            }

            @Override
            public String getFormat() {
                return null;
            }

            @Override
            public byte[] getEncoded() {
                return null;
            }
        };
        assertThrows(IllegalStateException.class, () -> MCPEndpointConfigurationProviderServiceConfigurator
                .validateRequestStateSecret(unencodable, "test-key"));
    }
}
