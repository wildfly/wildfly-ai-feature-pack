/*
 * Copyright The WildFly Authors
 * SPDX-License-Identifier: Apache-2.0
 */
package org.wildfly.extension.mcp.server;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import jakarta.json.Json;
import jakarta.json.JsonObject;
import java.util.List;
import java.util.Map;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import org.junit.Test;
import org.wildfly.extension.mcp.injection.WildFlyMCPRegistry;
import org.wildfly.extension.mcp.injection.tool.MCPFeatureMetadata;
import org.wildfly.extension.mcp.injection.tool.MethodMetadata;
import org.wildfly.mcp.api.tool.InputResponses;

public class InputResponsesTestCase {

    @Test
    public void testDefaultConfigurationRejectsUnsignedStateBeforeToolInvocation() {
        MCPHandlerConfig config = MCPHandlerConfig.DEFAULT;
        WildFlyMCPRegistry registry = new WildFlyMCPRegistry();
        registry.addTool("test-tool", MCPFeatureMetadata.builder(MCPFeatureMetadata.Kind.TOOL, "test-tool",
                new MethodMetadata("test", "Test tool", null, null, List.of(), getClass().getName(), "void")).build());
        ThreadPoolExecutor executor = new ThreadPoolExecutor(1, 1, 0, TimeUnit.MILLISECONDS, new LinkedBlockingQueue<>());
        try {
            ToolMessageHandler handler = new ToolMessageHandler(registry, getClass().getClassLoader(), executor,
                    config.pageSize(), null, config.allowUnsignedRequestState(), null);
            TestResponder responder = new TestResponder();
            JsonObject message = Json.createObjectBuilder().add("id", 1)
                    .add("params", Json.createObjectBuilder().add("name", "test-tool")
                            .add("requestState", "client-supplied-state"))
                    .build();

            handler.toolsCall(message, responder, new TestMCPConnection("test"), null, Map.of(), null);

            assertTrue(responder.hasError());
            assertEquals(-32602, responder.lastError().getInt("code"));
            assertTrue(responder.lastError().getString("message").contains("Unsigned requestState rejected"));
            assertEquals(0, executor.getTaskCount());
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    public void testPromptUnsignedStatePolicy() {
        ThreadPoolExecutor executor = new ThreadPoolExecutor(1, 1, 0, TimeUnit.MILLISECONDS, new LinkedBlockingQueue<>());
        try {
            JsonObject message = Json.createObjectBuilder().add("id", 1)
                    .add("params", Json.createObjectBuilder().add("name", "missing-prompt")
                            .add("requestState", "client-supplied-state"))
                    .build();
            for (boolean allowUnsigned : new boolean[] {false, true}) {
                PromptMessageHandler handler = new PromptMessageHandler(new WildFlyMCPRegistry(),
                        getClass().getClassLoader(), executor, 0, null, allowUnsigned, null);
                TestResponder responder = new TestResponder();
                handler.promptsGet(message, responder, new TestMCPConnection("test"), null);

                assertEquals(-32602, responder.lastError().getInt("code"));
                String error = responder.lastError().getString("message");
                if (allowUnsigned) {
                    assertEquals(org.wildfly.extension.mcp.MCPLogger.ROOT_LOGGER.invalidPromptName("missing-prompt"), error);
                } else {
                    assertTrue(error.contains("Unsigned requestState rejected"));
                }
            }
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    public void testDecodedRequestStateIsInjectedInsteadOfToken() {
        JsonObject params = Json.createObjectBuilder()
                .add("requestState", "opaque-signed-token")
                .add("inputResponses", Json.createObjectBuilder()
                        .add("confirm", Json.createObjectBuilder().add("ok", true)))
                .build();
        RequestStateCodec.DecodedState decodedState = new RequestStateCodec.DecodedState(
                Json.createObjectBuilder().add("toolState", "server-state").build(),
                "user", "request-1", "tool");

        InputResponses inputResponses = ToolMessageHandler.parseInputResponses(params, decodedState, true, false);

        assertTrue(inputResponses.hasResponses());
        assertTrue(inputResponses.responses().get("confirm").getBoolean("ok"));
        assertEquals("server-state", inputResponses.requestState());
    }
}
