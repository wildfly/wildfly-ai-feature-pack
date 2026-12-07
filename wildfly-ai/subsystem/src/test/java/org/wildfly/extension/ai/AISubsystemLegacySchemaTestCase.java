/*
 * Copyright The WildFly Authors
 * SPDX-License-Identifier: Apache-2.0
 */
package org.wildfly.extension.ai;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import javax.xml.stream.XMLStreamException;

import org.jboss.as.subsystem.test.AbstractSubsystemTest;
import org.jboss.as.subsystem.test.AdditionalInitialization;
import org.jboss.as.version.Stability;
import org.junit.Test;

/**
 * Checks that a configuration using the no longer supported schema 1.0 is rejected with a clear error.
 */
public class AISubsystemLegacySchemaTestCase extends AbstractSubsystemTest {

    private static final String LEGACY_NAMESPACE = AISubsystemSchema.VERSION_1_0.getNamespace().getUri();
    private static final String CURRENT_NAMESPACE = AISubsystemSchema.CURRENT.getNamespace().getUri();

    public AISubsystemLegacySchemaTestCase() {
        super(AISubsystemRegistrar.NAME, new AIExtension(), Stability.EXPERIMENTAL);
    }

    @Test
    public void rejectsFullConfiguration() throws Exception {
        assertRejected(parseFailure(readResource("ai-experimental-1.0.xml")));
    }

    @Test
    public void rejectsEmptySubsystem() throws Exception {
        assertRejected(parseFailure("<subsystem xmlns=\"" + LEGACY_NAMESPACE + "\"/>"));
    }

    @Test
    public void rejectsConfigurationWithoutApiKey() throws Exception {
        // Even content that would be valid in the current schema is rejected: the namespace itself is unsupported.
        assertRejected(parseFailure("<subsystem xmlns=\"" + LEGACY_NAMESPACE + "\"><chat-memories>"
                + "<chat-memory name=\"memory\" size=\"5\" type=\"MESSAGE\"/></chat-memories></subsystem>"));
    }

    @Test
    public void failsToBoot() throws Exception {
        String xml = readResource("ai-experimental-1.0.xml");
        Exception exception = assertThrows(Exception.class,
                () -> createKernelServicesBuilder(AdditionalInitialization.withCapabilities(Stability.EXPERIMENTAL)).setSubsystemXml(xml).build());
        XMLStreamException cause = findCause(exception, XMLStreamException.class);
        assertNotNull("Expected an XMLStreamException cause, got " + exception, cause);
        assertRejected(cause);
    }

    @Test
    public void currentSchemaIsStillParsed() throws Exception {
        assertTrue(parse("<subsystem xmlns=\"" + CURRENT_NAMESPACE + "\"/>").size() > 0);
    }

    private XMLStreamException parseFailure(String xml) {
        return assertThrows(XMLStreamException.class, () -> parse(xml));
    }

    private static void assertRejected(XMLStreamException exception) {
        String message = exception.getMessage();
        assertTrue(message, message.contains(LEGACY_NAMESPACE + " is no longer supported"));
        assertTrue(message, message.contains("migrate your configuration to " + CURRENT_NAMESPACE));
        assertNotNull("The error should point to the offending element", exception.getLocation());
        assertEquals(message, 1, countOccurrences(message, LEGACY_NAMESPACE));
    }

    private static int countOccurrences(String text, String token) {
        int count = 0;
        for (int index = text.indexOf(token); index >= 0; index = text.indexOf(token, index + token.length())) {
            count++;
        }
        return count;
    }

    private static <T extends Throwable> T findCause(Throwable throwable, Class<T> type) {
        for (Throwable current = throwable; current != null; current = current.getCause()) {
            if (type.isInstance(current)) {
                return type.cast(current);
            }
        }
        return null;
    }
}
