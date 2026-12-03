/*
 * Copyright The WildFly Authors
 * SPDX-License-Identifier: Apache-2.0
 */
package org.wildfly.extension.mcp;

import static org.junit.Assert.assertThrows;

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
}
