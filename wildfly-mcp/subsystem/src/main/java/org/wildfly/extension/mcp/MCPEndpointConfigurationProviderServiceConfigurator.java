/*
 * Copyright The WildFly Authors
 * SPDX-License-Identifier: Apache-2.0
 */
package org.wildfly.extension.mcp;

import static org.wildfly.extension.mcp.Capabilities.MCP_SERVER_PROVIDER_CAPABILITY;
import static org.wildfly.extension.mcp.MCPEndpointConfiguration.MIN_REQUEST_STATE_SECRET_LENGTH;
import static org.wildfly.extension.mcp.MCPSubsystemRegistrar.MESSAGES_PATH;
import static org.wildfly.extension.mcp.MCPSubsystemRegistrar.PAGE_SIZE;
import static org.wildfly.extension.mcp.MCPSubsystemRegistrar.SSE_PATH;
import static org.wildfly.extension.mcp.MCPSubsystemRegistrar.ALLOWED_ORIGINS;
import static org.wildfly.extension.mcp.MCPSubsystemRegistrar.ALLOW_UNSIGNED_REQUEST_STATE;
import static org.wildfly.extension.mcp.MCPSubsystemRegistrar.STREAMABLE_PATH;
import static org.wildfly.extension.mcp.MCPSubsystemRegistrar.TIMEOUT;
import static org.wildfly.extension.mcp.MCPSubsystemRegistrar.REQUEST_TIMEOUT;
import static org.wildfly.extension.mcp.MCPSubsystemRegistrar.CACHE_TTL;
import static org.wildfly.extension.mcp.MCPSubsystemRegistrar.CACHE_SCOPE;

import java.time.Duration;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;
import javax.crypto.SecretKey;
import org.jboss.as.controller.OperationContext;
import org.jboss.as.controller.OperationFailedException;
import org.jboss.dmr.ModelNode;
import org.wildfly.security.credential.SecretKeyCredential;
import org.wildfly.security.credential.store.CredentialStore;
import org.wildfly.security.credential.store.CredentialStoreException;
import org.wildfly.service.Installer;
import org.wildfly.subsystem.service.ResourceServiceConfigurator;
import org.wildfly.subsystem.service.ResourceServiceInstaller;
import org.wildfly.subsystem.service.ServiceDependency;
import org.wildfly.subsystem.service.capability.CapabilityServiceInstaller;

import static org.wildfly.extension.mcp.MCPSubsystemRegistrar.REQUEST_STATE_SECRET;

public class MCPEndpointConfigurationProviderServiceConfigurator implements ResourceServiceConfigurator {

    @Override
    public ResourceServiceInstaller configure(OperationContext context, ModelNode model) throws OperationFailedException {
        final String ssePath = SSE_PATH.resolveModelAttribute(context, model).asString();
        final String messagesPath = MESSAGES_PATH.resolveModelAttribute(context, model).asString();
        final String streamablePath = STREAMABLE_PATH.resolveModelAttribute(context, model).asString();
        final int pageSize = PAGE_SIZE.resolveModelAttribute(context, model).asInt(0);
        final boolean allowUnsignedRequestState = ALLOW_UNSIGNED_REQUEST_STATE.resolveModelAttribute(context, model).asBoolean();
        final long timeout = TIMEOUT.resolve(context, model).getSeconds();
        final ModelNode secretReference = REQUEST_STATE_SECRET.resolveModelAttribute(context, model);
        final String secretAlias = secretReference.isDefined() ? secretReference.require("alias").asString() : null;
        final ServiceDependency<CredentialStore> credentialStore = secretReference.isDefined()
                ? ServiceDependency.on(MCPSubsystemRegistrar.CREDENTIAL_STORE_CAPABILITY, CredentialStore.class, secretReference.require("store").asString())
                : ServiceDependency.empty();
        final Duration requestTimeoutSeconds = REQUEST_TIMEOUT.resolve(context, model);
        List<String> originsList = ALLOWED_ORIGINS.unwrap(context, model);
        final Set<String> allowedOrigins = originsList.isEmpty()
                ? Collections.emptySet()
                : Collections.unmodifiableSet(new LinkedHashSet<>(originsList));
        final Duration cacheTtlMs = CACHE_TTL.resolve(context, model);
        final CacheScope cacheScope = CacheScope.fromString(CACHE_SCOPE.resolveModelAttribute(context, model).asString());
        Supplier<MCPEndpointConfiguration> factory = new Supplier<>() {
            @Override
            public MCPEndpointConfiguration get() {
                byte[] requestStateSecret = resolveRequestStateSecret(credentialStore, secretAlias);
                return new MCPEndpointConfiguration(ssePath, messagesPath, streamablePath, pageSize, timeout,
                        requestTimeoutSeconds, requestStateSecret, allowUnsignedRequestState, allowedOrigins,
                        cacheTtlMs, cacheScope);
            }
        };
        return CapabilityServiceInstaller.BlockingBuilder.of(MCP_SERVER_PROVIDER_CAPABILITY, factory)
                .requires(credentialStore)
                .startWhen(Installer.StartWhen.AVAILABLE)
                .build();
    }

    /** Resolves the HMAC key from the configured credential store and alias. */
    private static byte[] resolveRequestStateSecret(ServiceDependency<CredentialStore> credentialDependency, String alias) {
        if (alias == null) {
            return null;
        }
        SecretKeyCredential credential;
        try {
            credential = credentialDependency.get().retrieve(alias, SecretKeyCredential.class);
        } catch (CredentialStoreException e) {
            throw new IllegalStateException(e);
        }
        if (credential == null || credential.getSecretKey() == null) {
            throw MCPLogger.ROOT_LOGGER.credentialReferenceMissingSecretKey();
        }
        return validateRequestStateSecret(credential.getSecretKey(), alias);
    }

    /**
     * Fails service start rather than letting an unusable key silently disable requestState signing
     * (a {@code null} or empty secret would leave the codec unconfigured).
     */
    static byte[] validateRequestStateSecret(SecretKey secretKey, String alias) {
        byte[] encoded = secretKey.getEncoded();
        if (encoded == null || encoded.length < MIN_REQUEST_STATE_SECRET_LENGTH) {
            throw MCPLogger.ROOT_LOGGER.invalidRequestStateSecretKey(alias, MIN_REQUEST_STATE_SECRET_LENGTH);
        }
        return encoded;
    }

}
