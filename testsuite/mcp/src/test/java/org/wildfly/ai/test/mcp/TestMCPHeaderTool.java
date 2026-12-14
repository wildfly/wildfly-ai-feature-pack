/*
 * Copyright The WildFly Authors
 * SPDX-License-Identifier: Apache-2.0
 */
package org.wildfly.ai.test.mcp;

import org.mcpjava.server.tools.McpParamHeader;
import org.mcpjava.server.tools.Tool;
import org.mcpjava.server.tools.ToolArg;

public class TestMCPHeaderTool {

    @Tool(name = "greet-with-header", description = "Greets a user using a header-provided language")
    String greetWithHeader(@ToolArg(required = false, description = "Language for greeting") @McpParamHeader("language") String language,
            @ToolArg(description = "Name to greet") String name) {
        String lang = language != null ? language : "en";
        return switch (lang) {
            case "fr" -> "Bonjour, " + name;
            case "es" -> "Hola, " + name;
            default -> "Hello, " + name;
        };
    }

    @Tool(name = "header-only-echo", description = "Echoes the value of a required header")
    String headerOnlyEcho(@ToolArg(description = "Value to echo") @McpParamHeader("echo-value") String value) {
        return "echo: " + value;
    }

    @Tool(name = "camel-case-header", description = "Echoes a header with camelCase name")
    String camelCaseHeader(@ToolArg(description = "Tenant identifier") @McpParamHeader("tenantId") String tenantId) {
        return "tenant: " + tenantId;
    }
}
