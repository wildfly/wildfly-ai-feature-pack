/*
 * Copyright The WildFly Authors
 * SPDX-License-Identifier: Apache-2.0
 */

package org.wildfly.extension.mcp;

import static org.jboss.logging.Logger.Level.ERROR;
import static org.jboss.logging.Logger.Level.INFO;
import static org.jboss.logging.Logger.Level.WARN;

import java.lang.invoke.MethodHandles;

import org.jboss.as.server.deployment.DeploymentUnit;
import org.jboss.as.server.deployment.DeploymentUnitProcessingException;
import org.jboss.logging.BasicLogger;
import org.jboss.logging.Logger;
import org.jboss.logging.annotations.Cause;
import org.jboss.logging.annotations.LogMessage;
import org.jboss.logging.annotations.Message;
import org.jboss.logging.annotations.MessageLogger;
import org.wildfly.extension.mcp.api.RequestMetadata;

@MessageLogger(projectCode = "WFMCP", length = 5)
public interface MCPLogger extends BasicLogger {

    MCPLogger ROOT_LOGGER = Logger.getMessageLogger(MethodHandles.lookup(), MCPLogger.class, "org.wildfly.extension.mcp");

    @LogMessage(level = WARN)
    @Message(id = 1, value = "The deployment does not have Jakarta Dependency Injection enabled.")
    void cdiRequired();

    @Message(id = 2, value = "Unable to resolve annotation index for deployment unit: %s")
    DeploymentUnitProcessingException unableToResolveAnnotationIndex(DeploymentUnit deploymentUnit);

    @LogMessage(level = INFO)
    @Message(id = 3, value = "Registered MCP endpoint '%s' for host '%s'")
    void endpointRegistered(String path, String hostName);

    @LogMessage(level = INFO)
    @Message(id = 4, value = "Unregistered MCP endpoint '%s' for host '%s'")
    void endpointUnregistered(String path, String hostName);

    @LogMessage(level = WARN)
    @Message(id = 5, value = "Invalid HTTP Method: %s")
    void invalidHttpMethod(String method);

    @LogMessage(level = WARN)
    @Message(id = 6, value = "Invalid value for HTTP header: %s")
    void invalidAcceptHeaders(String header);

    @LogMessage(level = WARN)
    @Message(id = 8, value = "Managed executor service not available, using default executor service")
    void managedExecutorServiceNotAvailable();

    @LogMessage(level = WARN)
    @Message(id = 9, value = "Invalid MCP-Protocol-Version header: expected '%s' but got '%s'")
    void invalidProtocolVersion(String expected, String actual);

    @LogMessage(level = ERROR)
    @Message(id = 10, value = "Failure sending message")
    void failureSendingMessage(@Cause Throwable cause);

    @LogMessage(level = WARN)
    @Message(id = 11, value = "Failed to send event to client: %s")
    void failedToSendEvent(String data);

    @LogMessage(level = WARN)
    @Message(id = 12, value = "Elicitation request %d timed out after %d ms")
    void elicitationTimedOut(long requestId, long timeoutMillis);

    @LogMessage(level = WARN)
    @Message(id = 13, value = "Connection id is missing: %s")
    void connectionIdMissing(String requestPath);

    @LogMessage(level = ERROR)
    @Message(id = 14, value = "Error invoking tool %s")
    void errorInvokingTool(@Cause Throwable cause, String toolName);

    @LogMessage(level = ERROR)
    @Message(id = 15, value = "Error processing MCP request")
    void errorProcessingRequest(@Cause Throwable cause);

    @LogMessage(level = ERROR)
    @Message(id = 16, value = "Error invoking prompt %s")
    void errorInvokingPrompt(@Cause Throwable cause, String promptName);

    @LogMessage(level = ERROR)
    @Message(id = 17, value = "Error invoking resource %s")
    void errorInvokingResource(@Cause Throwable cause, String resourceUri);

    @LogMessage(level = ERROR)
    @Message(id = 18, value = "Error invoking resource template %s")
    void errorInvokingResourceTemplate(@Cause Throwable cause, String resourceUri);

    @LogMessage(level = ERROR)
    @Message(id = 19, value = "Error invoking completion %s")
    void errorInvokingCompletion(@Cause Throwable cause, String name);

    @LogMessage(level = INFO)
    @Message(id = 20, value = "Closing stale MCP connection [%s] due to inactivity timeout")
    void closingStaleConnection(String id);

    @LogMessage(level = ERROR)
    @Message(id = 21, value = "Failed to close MCP connection %s")
    void errorClosingConnection(@Cause Throwable cause, String id);

    @LogMessage(level = WARN)
    @Message(id = 22, value = "Failed to broadcast notification to connection %s")
    void errorBroadcastingNotification(@Cause Throwable cause, String connectionId);

    @LogMessage(level = WARN)
    @Message(id = 23, value = "Failed to send shutdown notification to connection %s")
    void errorBroadcastingShutdownNotification(@Cause Throwable cause, String connectionId);

    @LogMessage(level = WARN)
    @Message(id = 24, value = "Failed to serialize structuredContent for tool %s")
    void errorSerializingStructuredContent(@Cause Throwable cause, String toolName);

    @Message(id = 25, value = "Missing required argument: %s")
    String missingRequiredArgument(String argument);

    @Message(id = 26, value = "Message params must be present")
    String missingRequiredMessage();

    @LogMessage(level = WARN)
    @Message(id = 27, value = "Could not generate output schema for return type %s: %s")
    void errorGeneratingOutputSchema(@Cause Throwable cause, String returnType, String errorMessage);

    @Message(id = 28, value = "Invalid tool name: %s")
    String invalidToolName(String tool);

    @Message(id = 29, value = "Tool invocation failed")
    String errorInvokingTool();

    @Message(id = 30, value = "pageSize must not be negative: %d")
    IllegalArgumentException invalidPageSize(int pageSize);

    @Message(id = 31, value = "Invalid prompt name: %s")
    String invalidPromptName(String prompt);

    @Message(id = 32, value = "Invalid resource name: %s")
    String invalidResourceName(String resourceUri);

    @Message(id = 33, value = "Resource URI not defined")
    String resourceUriNotDefined();

    @Message(id = 34, value = "No resource template matches URI: %s")
    String noMatchingResourceTemplate(String resourceUri);

    @LogMessage(level = ERROR)
    @Message(id = 35, value = "Skipping tool '%s' from listing (schema generation failed): %s")
    void errorSkippingToolFromListing(String toolName, String reason);

    @LogMessage(level = WARN)
    @Message(id = 36, value = "Schema generator class '%s' does not implement ToolSchemaGenerator")
    void warnSchemaGeneratorInvalidType(String className);

    @LogMessage(level = WARN)
    @Message(id = 37, value = "Failed to resolve schema generator '%s'")
    void warnFailedToResolveSchemaGenerator(@Cause Throwable cause, String className);

    @Message(id = 38, value = "Invalid elicitation response (no %s): %s")
    IllegalStateException elicitationInvalidResponse(String type, String responseMessage);

    @Message(id = 39, value = "Invalid endpoint path '%s' for parameter '%s': only alphanumeric characters (a-z, A-Z, 0-9), hyphens (-), and underscores (_) are allowed")
    String invalidEndpointPath(String value, String parameterName);

    @Message(id = 40, value = "Connection was already shut down")
    String connectionAlreadyShutdown();

    @Message(id = 41, value = "Unable to obtain the connection to be closed: %s")
    String unableToObtainConnectionToClose(String id);

    @Message(id = 42, value = "Unsupported method: %s")
    String unsupportedMethod(String method);

    @LogMessage(level = WARN)
    @Message(id = 43, value = "OpenTelemetry MCP listener initialization failed; tracing and metrics are disabled")
    void openTelemtryListenerInitializationFailure(@Cause Throwable cause);

    @Message(id = 44, value = "Unhandled content block type: %s")
    @LogMessage(level = WARN)
    void warnUnhandledContentBlockType(String className);

    @LogMessage(level = WARN)
    @Message(id = 45, value = "Origin header '%s' does not match host '%s'")
    void originValidationFailed(String origin, String host);

    @LogMessage(level = WARN)
    @Message(id = 46, value = "JSON-RPC batch requests are not supported on Streamable HTTP")
    void batchRequestRejected();

    @LogMessage(level = WARN)
    @Message(id = 47, value = "%s header '%s' does not match JSON-RPC %s '%s'")
    void headerMismatch(String headerName, String headerValue, String fieldName, String fieldValue);

    @LogMessage(level = WARN)
    @Message(id = 48, value = "Unknown session: %s")
    void unknownSession(String sessionId);

    @Message(id = 49, value = "The 'request-state-secret' credential store reference must contain a secret key")
    IllegalArgumentException invalidRequestStateSecret(@Cause Throwable cause);

    // RequestMetadata validation
    @Message(id = 51, value = "Missing required field '%s' in _meta")
    RequestMetadata.MCPMetadataValidationException missingMetadataField(String fieldName);

    // RequestStateCodec
    @Message(id = 53, value = "Invalid requestState encoding")
    String invalidRequestStateEncoding();

    @Message(id = 54, value = "Invalid requestState format")
    String invalidRequestStateFormat();

    @Message(id = 55, value = "requestState signature verification failed")
    String requestStateSignatureVerificationFailed();

    @Message(id = 56, value = "Invalid requestState payload")
    String invalidRequestStatePayload();

    @Message(id = 57, value = "requestState has expired")
    String requestStateExpired();

    @Message(id = 58, value = "Secret must be at least 16 bytes")
    IllegalArgumentException secretTooShort();

    // Progress validation
    @Message(id = 59, value = "Total must be positive")
    IllegalArgumentException totalMustBePositive();

    @Message(id = 60, value = "Amount must be positive")
    IllegalArgumentException amountMustBePositive();

    @Message(id = 61, value = "Progress %s exceeds total %s")
    IllegalArgumentException progressExceedsTotal(Object progress, Object total);

    // StreamableHttpHandler
    @Message(id = 62, value = "Invalid Base64 padding: length %d is not a multiple of 4")
    IllegalArgumentException invalidBase64Padding(int length);

    // ProgressTokenImpl
    @Message(id = 63, value = "Token is not an integer")
    IllegalStateException tokenNotInteger();

    @Message(id = 64, value = "Internal error")
    String internalError();

    @LogMessage(level = WARN)
    @Message(id = 65, value = "Unsigned requestState rejected — configure the 'request-state-secret' credential store reference to enable HMAC verification")
    void unsignedRequestStateRejected();

    @LogMessage(level = WARN)
    @Message(id = 66, value = "Accepting unsigned requestState because the 'allow-unsigned-request-state' "
            + "subsystem attribute is true — configure the 'request-state-secret' credential store reference "
            + "to enable HMAC verification")
    void unsignedRequestStateAccepted();

    @Message(id = 67, value = "Failed to send synchronous notification")
    RuntimeException failedToSendSyncNotification(@Cause Throwable cause);

    @LogMessage(level = WARN)
    @Message(id = 68, value = "Managed scheduled executor service not available, using default scheduled executor service")
    void managedScheduledExecutorServiceNotAvailable();

    @Message(id = 69, value = "HMAC computation failed")
    IllegalStateException hmacComputationFailed(@Cause Throwable cause);

    @Message(id = 70, value = "Missing required header argument: %s")
    String missingRequiredHeaderArgument(String headerName);

    @Message(id = 71, value = "Unsigned requestState rejected — configure a 'request-state-secret' "
            + "credential store reference or set the 'allow-unsigned-request-state' subsystem attribute to true "
            + "to accept unsigned tokens")
    IllegalArgumentException unsignedRequestStateRejectedInvocation();

    // JSON-RPC error responses (no message ID to avoid WFMCP prefix in client-facing messages)
    @Message(id = 72, value = "The credential referenced by 'request-state-secret' does not contain a secret key; "
            + "generate one with the credential store's generate-secret-key operation or elytron-tool")
    IllegalStateException credentialReferenceMissingSecretKey();

    @Message(id = 73, value = "The secret key referenced by 'request-state-secret' (alias '%s') must have an encoded form "
            + "of at least %d bytes")
    IllegalStateException invalidRequestStateSecretKey(String alias, int minLength);

    // StreamableHttpHandler JSON-RPC error responses (no message ID to avoid WFMCP prefix in client-facing messages)
    @Message(id = Message.NONE, value = "Unknown session: %s")
    String unknownSessionError(String sessionId);

    @Message(id = Message.NONE, value = "Missing Mcp-Session-Id header; required to terminate a session")
    String missingSessionIdForTermination();

    @Message(id = Message.NONE, value = "Invalid JSON")
    String invalidJson();

    @Message(id = Message.NONE, value = "JSON-RPC batch requests are not supported; send one request per POST")
    String batchRequestNotSupported();

    @Message(id = Message.NONE, value = "Expected a JSON object")
    String expectedJsonObject();

    @Message(id = Message.NONE, value = "Unsupported protocol version: %s")
    String unsupportedProtocolVersion(String version);

    @Message(id = Message.NONE, value = "MCP-Protocol-Version header '%s' does not match session's negotiated version '%s'")
    String protocolVersionMismatch(String headerVersion, String negotiatedVersion);

    @Message(id = Message.NONE, value = "Missing Mcp-Method header; required for protocol version 2026-07-28")
    String missingMcpMethodHeader();

    @Message(id = Message.NONE, value = "Mcp-Method header '%s' does not match JSON-RPC method '%s'")
    String mcpMethodHeaderMismatch(String headerValue, String jsonRpcMethod);

    @Message(id = Message.NONE, value = "Missing Mcp-Name header; required for %s when params contains a name")
    String missingMcpNameHeader(String method);

    @Message(id = Message.NONE, value = "Mcp-Name header '%s' does not match JSON-RPC params.name '%s'")
    String mcpNameHeaderMismatch(String headerValue, String bodyName);

    @Message(id = Message.NONE, value = "Mcp-Param-%s header contains invalid Base64 encoding")
    String mcpParamInvalidBase64(String paramKey);

    @Message(id = Message.NONE, value = "Mcp-Param-%s header '%s' does not match body parameter '%s'")
    String mcpParamHeaderMismatch(String paramKey, String headerValue, String bodyValue);

    @Message(id = Message.NONE, value = "Missing Mcp-Param-%s header; required when params.arguments.%s is present")
    String missingMcpParamHeader(String headerKey, String bodyKey);

    @Message(id = Message.NONE, value = "Response envelopes are not accepted on stateless endpoints")
    String responseEnvelopesNotAccepted();

    @Message(id = Message.NONE, value = "MCP-Protocol-Version header '%s' does not match _meta protocolVersion '%s'")
    String protocolVersionMetaMismatch(String headerVersion, String bodyVersion);

    @Message(id = Message.NONE, value = "Missing required _meta with '%s' and '%s' for protocol version 2026-07-28")
    String missingRequiredMeta(String field1, String field2);

    @Message(id = Message.NONE, value = "Request timed out")
    String requestTimedOut();

    @Message(id = Message.NONE, value = "Request processing interrupted")
    String requestProcessingInterrupted();

    @Message(id = Message.NONE, value = "No response generated")
    String noResponseGenerated();

    @Message(id = Message.NONE, value = "Invalid jsonrpc version: %s")
    String invalidJsonRpcVersion(String version);

    @Message(id = Message.NONE, value = "Method not set")
    String methodNotSet();

    @Message(id = Message.NONE, value = "Missing connection ID")
    String missingConnectionId();

    @Message(id = Message.NONE, value = "Reference not found")
    String completionReferenceNotFound();

    @Message(id = Message.NONE, value = "Reference type not found")
    String completionReferenceTypeNotFound();

    @Message(id = Message.NONE, value = "Argument not found")
    String completionArgumentNotFound();

    @Message(id = Message.NONE, value = "Unsupported reference found: %s")
    String unsupportedCompletionReference(String referenceType);

    @Message(id = Message.NONE, value = "Invalid requestState: %s")
    String invalidRequestState(String reason);

    @Message(id = Message.NONE, value = "The first message from the client must be \"initialize\": %s")
    String firstMessageMustBeInitialize(String method);

    @Message(id = Message.NONE, value = "Initialization params not found")
    String initializationParamsNotFound();

    @Message(id = Message.NONE, value = "Unable to initialize connection [connectionId: %s]")
    String unableToInitializeConnection(String connectionId);

    @Message(id = Message.NONE, value = "Client not initialized yet [%s]")
    String clientNotInitialized(String connectionId);

    @Message(id = Message.NONE, value = "Missing params")
    String missingParams();

    @Message(id = Message.NONE, value = "'%s' must be an object")
    String fieldMustBeAnObject(String fieldName);

    @Message(id = Message.NONE, value = "'%s' must be an array")
    String fieldMustBeAnArray(String fieldName);

    @Message(id = Message.NONE, value = "Each subscription must be an object")
    String eachSubscriptionMustBeAnObject();

    @Message(id = Message.NONE, value = "Missing 'notifications' or 'subscriptions' field")
    String missingNotificationsOrSubscriptions();

    @Message(id = Message.NONE, value = "Client does not support required capability: %s")
    String missingRequiredClientCapability(String capability);

    @Message(id = Message.NONE, value = "Invocation failed")
    String invocationFailed();
}
