/*
 * Copyright The WildFly Authors
 * SPDX-License-Identifier: Apache-2.0
 */
package org.wildfly.extension.ai;

import static org.wildfly.extension.ai.AIAttributeDefinitions.API_KEY;
import static org.wildfly.extension.ai.AIAttributeDefinitions.CREDENTIAL_REFERENCE;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import javax.xml.stream.XMLStreamException;
import org.jboss.as.controller.AttributeDefinition;
import org.jboss.as.controller.SimpleAttributeDefinition;
import org.jboss.as.controller.SimpleAttributeDefinitionBuilder;
import org.wildfly.extension.ai.chat.OpenAIChatLanguageModelProviderRegistrar;
import org.jboss.as.controller.SubsystemSchema;
import org.jboss.as.controller.access.management.SensitiveTargetAccessConstraintDefinition;
import org.jboss.as.controller.persistence.xml.ResourceXMLChoice;
import org.jboss.as.controller.persistence.xml.ResourceXMLElement;
import org.jboss.as.controller.persistence.xml.ResourceXMLParticleFactory;
import org.jboss.as.controller.persistence.xml.SubsystemResourceRegistrationXMLElement;
import org.jboss.as.controller.persistence.xml.SubsystemResourceXMLElementReader;
import org.jboss.as.controller.persistence.xml.SubsystemResourceXMLSchema;
import org.jboss.as.controller.xml.VersionedNamespace;
import org.jboss.as.controller.xml.XMLCardinality;
import org.jboss.as.version.Stability;
import org.jboss.dmr.ModelNode;
import org.jboss.dmr.ModelType;
import org.jboss.staxmapper.IntVersion;
import org.jboss.staxmapper.XMLExtendedStreamReader;
import org.wildfly.extension.ai.chat.GeminiChatLanguageModelProviderRegistrar;
import org.wildfly.extension.ai.chat.MistralAIChatLanguageModelProviderRegistrar;
import org.wildfly.extension.ai.chat.OllamaChatLanguageModelProviderRegistrar;
import org.wildfly.extension.ai.embedding.model.InMemoryEmbeddingModelProviderRegistrar;
import org.wildfly.extension.ai.embedding.model.OllamaEmbeddingModelProviderRegistrar;
import org.wildfly.extension.ai.embedding.store.ChromaEmbeddingStoreProviderRegistrar;
import org.wildfly.extension.ai.embedding.store.InMemoryEmbeddingStoreProviderRegistrar;
import org.wildfly.extension.ai.embedding.store.Neo4jEmbeddingStoreProviderRegistrar;

import org.wildfly.extension.ai.rag.retriever.EmbeddingStoreContentRetrieverProviderRegistrar;
import org.wildfly.extension.ai.rag.retriever.WebSearchContentContentRetrieverProviderRegistrar;
import org.wildfly.extension.ai.embedding.store.WeaviateEmbeddingStoreProviderRegistrar;
import org.wildfly.extension.ai.mcp.client.McpToolProviderProviderRegistrar;
import org.wildfly.extension.ai.mcp.client.McpClientSseProviderRegistrar;
import org.wildfly.extension.ai.mcp.client.McpClientStdioProviderRegistrar;
import org.wildfly.extension.ai.memory.ChatMemoryProviderRegistrar;
import org.wildfly.extension.ai.rag.retriever.Neo4JContentRetrieverProviderRegistrar;

/**
 * Enumeration of AI subsystem schema versions.
 */
enum AISubsystemSchema implements SubsystemResourceXMLSchema<AISubsystemSchema> {
    VERSION_1_0(1, 0),
    VERSION_2_0(2, 0),;
    static final AISubsystemSchema CURRENT = VERSION_2_0;

    private static final SimpleAttributeDefinition API_KEY_1_0 = new SimpleAttributeDefinitionBuilder("api-key", ModelType.STRING, false)
            .addAccessConstraint(SensitiveTargetAccessConstraintDefinition.CREDENTIAL)
            .setAllowExpression(true)
            .setStability(Stability.EXPERIMENTAL)
            .build();
    private final ResourceXMLParticleFactory factory = ResourceXMLParticleFactory.newInstance(this);
    private final VersionedNamespace<IntVersion, AISubsystemSchema> namespace;

    AISubsystemSchema(int major, int minor) {
        this.namespace = SubsystemSchema.createLegacySubsystemURN(AISubsystemRegistrar.NAME, Stability.EXPERIMENTAL, new IntVersion(major, minor));
    }

    @Override
    public VersionedNamespace<IntVersion, AISubsystemSchema> getNamespace() {
        return this.namespace;
    }

    @Override
    public void readElement(XMLExtendedStreamReader reader, List<ModelNode> operations)
            throws XMLStreamException {
        if (this == VERSION_1_0) {
            int firstOperation = operations.size();
            new SubsystemResourceXMLElementReader(this.getSubsystemXMLElement_1_0()).readElement(reader, operations);
            for (ModelNode operation : operations.subList(firstOperation, operations.size())) {
                if (operation.hasDefined(API_KEY_1_0.getName())) {
                    ModelNode key = operation.remove(API_KEY_1_0.getName());
                    operation.get(API_KEY.getName(), "clear-text").set(key);
                }
            }
        } else {
            SubsystemResourceXMLSchema.super.readElement(reader, operations);
        }
    }

   public SubsystemResourceRegistrationXMLElement getSubsystemXMLElement_1_0() {
        ResourceXMLChoice providerChoices = this.factory.choice().withCardinality(XMLCardinality.Unbounded.OPTIONAL)
                .addElement(this.chatLanguageModels_1_0())
                .addElement(this.embeddingModels())
                .addElement(this.embeddingStores())
                .addElement(this.contentRetrievers())
                .addElement(this.chatMemories())
                .addElement(this.mcp())
                .build();
        return this.factory.subsystemElement(AISubsystemRegistrar.REGISTRATION)
                .withContent(providerChoices)
                .build();
    }

    private ResourceXMLElement chatLanguageModels_1_0() {
        return this.factory.element(this.resolve("chat-language-models"))
                .withContent(
                        this.factory
                                .choice()
                                .withCardinality(XMLCardinality.Unbounded.OPTIONAL)
                                .addElement(this.factory.namedElement(GeminiChatLanguageModelProviderRegistrar.REGISTRATION)
                                        .addAttributes(chatLanguageModelsAttributes_1_0(GeminiChatLanguageModelProviderRegistrar.ATTRIBUTES)).build())
                                .addElement(this.factory.namedElement(OllamaChatLanguageModelProviderRegistrar.REGISTRATION)
                                        .addAttributes(chatLanguageModelsAttributes_1_0(OllamaChatLanguageModelProviderRegistrar.ATTRIBUTES)).build())
                                .addElement(this.factory.namedElement(OpenAIChatLanguageModelProviderRegistrar.REGISTRATION)
                                        .addAttributes(chatLanguageModelsAttributes_1_0(OpenAIChatLanguageModelProviderRegistrar.ATTRIBUTES)).build())
                                .addElement(this.factory.namedElement(MistralAIChatLanguageModelProviderRegistrar.REGISTRATION)
                                        .addAttributes(chatLanguageModelsAttributes_1_0(MistralAIChatLanguageModelProviderRegistrar.ATTRIBUTES)).build())
                                .build()
                ).build();
    }
    private Iterable<AttributeDefinition> chatLanguageModelsAttributes_1_0( Collection<AttributeDefinition> attributes) {
        List<AttributeDefinition> legacyAttributes = new ArrayList<>(attributes);
        if (legacyAttributes.remove(API_KEY)) {
            legacyAttributes.add(API_KEY_1_0);
        }
        return legacyAttributes;
    }
    @Override
    public SubsystemResourceRegistrationXMLElement getSubsystemXMLElement() {
        ResourceXMLChoice providerChoices = this.factory.choice().withCardinality(XMLCardinality.Unbounded.OPTIONAL)
                .addElement(this.chatLanguageModels())
                .addElement(this.embeddingModels())
                .addElement(this.embeddingStores())
                .addElement(this.contentRetrievers())
                .addElement(this.chatMemories())
                .addElement(this.mcp())
                .build();
        return this.factory.subsystemElement(AISubsystemRegistrar.REGISTRATION)
                .withContent(providerChoices)
                .build();
    }

    private ResourceXMLElement chatLanguageModels() {
        return this.factory.element(this.resolve("chat-language-models"))
                .withContent(
                        this.factory
                                .choice()
                                .withCardinality(XMLCardinality.Unbounded.OPTIONAL)
                                .addElement(this.factory.namedElement(GeminiChatLanguageModelProviderRegistrar.REGISTRATION).addAttributes(GeminiChatLanguageModelProviderRegistrar.ATTRIBUTES)
                                        .withContent(this.factory.choice().withCardinality(XMLCardinality.Single.OPTIONAL).addElement(API_KEY).build()).build())
                                .addElement(this.factory.namedElement(OllamaChatLanguageModelProviderRegistrar.REGISTRATION).addAttributes(OllamaChatLanguageModelProviderRegistrar.ATTRIBUTES).build())
                                .addElement(this.factory.namedElement(OpenAIChatLanguageModelProviderRegistrar.REGISTRATION).addAttributes(OpenAIChatLanguageModelProviderRegistrar.ATTRIBUTES)
                                        .withContent(this.factory.choice().withCardinality(XMLCardinality.Single.OPTIONAL).addElement(API_KEY).build()).build())
                                .addElement(this.factory.namedElement(MistralAIChatLanguageModelProviderRegistrar.REGISTRATION).addAttributes(MistralAIChatLanguageModelProviderRegistrar.ATTRIBUTES)
                                        .withContent(this.factory.choice().withCardinality(XMLCardinality.Single.OPTIONAL).addElement(API_KEY).build()).build())
                                .build()
                ).build();
    }

    private ResourceXMLElement embeddingModels() {
        return this.factory.element(this.resolve("embedding-models"))
                .withContent(
                        this.factory
                                .choice()
                                .withCardinality(XMLCardinality.Unbounded.OPTIONAL)
                                .addElement(this.factory.namedElement(OllamaEmbeddingModelProviderRegistrar.REGISTRATION).addAttributes(OllamaEmbeddingModelProviderRegistrar.ATTRIBUTES).build())
                                .addElement(this.factory.namedElement(InMemoryEmbeddingModelProviderRegistrar.REGISTRATION).addAttributes(InMemoryEmbeddingModelProviderRegistrar.ATTRIBUTES).build())
                                .build()
                ).build();
    }

    private ResourceXMLElement embeddingStores() {
        return this.factory.element(this.resolve("embedding-stores"))
                .withContent(
                        this.factory
                                .choice()
                                .withCardinality(XMLCardinality.Unbounded.OPTIONAL)
                                .addElement(this.factory.namedElement(ChromaEmbeddingStoreProviderRegistrar.REGISTRATION).addAttributes(ChromaEmbeddingStoreProviderRegistrar.ATTRIBUTES).build())
                                .addElement(this.factory.namedElement(InMemoryEmbeddingStoreProviderRegistrar.REGISTRATION).addAttributes(InMemoryEmbeddingStoreProviderRegistrar.ATTRIBUTES).build())
                                .addElement(this.factory.namedElement(Neo4jEmbeddingStoreProviderRegistrar.REGISTRATION).addAttributes(Neo4jEmbeddingStoreProviderRegistrar.ATTRIBUTES)
                                        .withContent(this.factory.choice().withCardinality(XMLCardinality.Single.OPTIONAL).addElement(CREDENTIAL_REFERENCE).build()).build())
                                .addElement(this.factory.namedElement(WeaviateEmbeddingStoreProviderRegistrar.REGISTRATION).addAttributes(WeaviateEmbeddingStoreProviderRegistrar.ATTRIBUTES).build())
                                .build()
                ).build();
    }

    private ResourceXMLElement contentRetrievers() {
        return this.factory.element(this.resolve("content-retrievers"))
                .withContent(
                        this.factory
                                .choice()
                                .withCardinality(XMLCardinality.Unbounded.OPTIONAL)
                                .addElement(this.factory.namedElement(EmbeddingStoreContentRetrieverProviderRegistrar.REGISTRATION).addAttributes(EmbeddingStoreContentRetrieverProviderRegistrar.ATTRIBUTES).build())
                                .addElement(this.factory.namedElement(Neo4JContentRetrieverProviderRegistrar.REGISTRATION).addAttributes(Neo4JContentRetrieverProviderRegistrar.ATTRIBUTES)
                                        .withContent(this.factory.choice().withCardinality(XMLCardinality.Single.OPTIONAL).addElement(CREDENTIAL_REFERENCE).build()).build())
                                .addElement(this.factory.namedElement(WebSearchContentContentRetrieverProviderRegistrar.REGISTRATION).addAttributes(WebSearchContentContentRetrieverProviderRegistrar.ATTRIBUTES)
                                        .withContent(this.factory.choice()
                                                .addElement(WebSearchContentContentRetrieverProviderRegistrar.GOOGLE_SEARCH_ENGINE)
                                                .addElement(WebSearchContentContentRetrieverProviderRegistrar.TAVILY_SEARCH_ENGINE)
                                                .build())
                                        .build())
                                .build()
                ).build();
    }

    private ResourceXMLElement chatMemories() {
        return this.factory.element(this.resolve("chat-memories"))
                .withContent(
                        this.factory
                                .choice()
                                .withCardinality(XMLCardinality.Unbounded.OPTIONAL)
                                .addElement(this.factory.namedElement(ChatMemoryProviderRegistrar.REGISTRATION).addAttributes(ChatMemoryProviderRegistrar.ATTRIBUTES).build())
                                .build()
                ).build();
    }

    private ResourceXMLElement mcp() {
        return this.factory.element(this.resolve("mcp"))
                .withContent(
                        this.factory
                                .choice()
                                .withCardinality(XMLCardinality.Unbounded.OPTIONAL)
                                .addElement(this.factory.namedElement(McpToolProviderProviderRegistrar.REGISTRATION).addAttributes(McpToolProviderProviderRegistrar.ATTRIBUTES).build())
                                .addElement(this.factory.namedElement(McpClientSseProviderRegistrar.REGISTRATION).addAttributes(McpClientSseProviderRegistrar.ATTRIBUTES).build())
                                .addElement(this.factory.namedElement(McpClientStdioProviderRegistrar.REGISTRATION).addAttributes(McpClientStdioProviderRegistrar.ATTRIBUTES).build())
                                .build()
                ).build();
    }
}
