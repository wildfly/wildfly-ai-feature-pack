/*
 * Copyright The WildFly Authors
 * SPDX-License-Identifier: Apache-2.0
 */
package org.wildfly.extension.ai;

import java.util.EnumSet;
import org.jboss.as.controller.capability.RuntimeCapability;
import org.jboss.as.network.OutboundSocketBinding;

import org.jboss.as.subsystem.test.AbstractSubsystemSchemaTest;
import org.jboss.as.subsystem.test.AdditionalInitialization;
import org.jboss.as.version.Stability;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameters;

@RunWith(Parameterized.class)
public class AISubsystemTestCase extends AbstractSubsystemSchemaTest<AISubsystemSchema> {

    @Parameters
    public static Iterable<AISubsystemSchema> parameters() {
        // Schema 1.0 is no longer parsed, see AISubsystemRejectedConfigurationTestCase
        return EnumSet.complementOf(EnumSet.of(AISubsystemSchema.VERSION_1_0));
    }

    public AISubsystemTestCase(AISubsystemSchema schema) {
        super(AISubsystemRegistrar.NAME, new AIExtension(), schema, AISubsystemSchema.CURRENT);
    }

    @Override
    protected AdditionalInitialization createAdditionalInitialization() {
        return AdditionalInitialization.withCapabilities(Stability.EXPERIMENTAL, RuntimeCapability.resolveCapabilityName(OutboundSocketBinding.SERVICE_DESCRIPTOR, "weaviate"));
    }
}
