package org.jboss.as.server;

import org.jboss.as.server.deployment.DeploymentUnitProcessor;

/**
 * Java 8 compatibility replacement for the comparator shipped in JBoss AS
 * 7.1.1.Final. The original compares the other wrapper class instead of the
 * other deployment processor class when priorities are equal, violating the
 * Comparable contract and causing ConcurrentSkipListSet to loop indefinitely.
 */
final class DeployerChainAddHandler$RegisteredProcessor
        implements Comparable<DeployerChainAddHandler$RegisteredProcessor> {

    private final int priority;
    private final DeploymentUnitProcessor processor;

    DeployerChainAddHandler$RegisteredProcessor(
            final int priority,
            final DeploymentUnitProcessor processor) {
        this.priority = priority;
        this.processor = processor;
    }

    @Override
    public int compareTo(final DeployerChainAddHandler$RegisteredProcessor other) {
        final int relativePriority = priority < other.priority ? -1 : priority == other.priority ? 0 : 1;
        if (relativePriority != 0) {
            return relativePriority;
        }
        return processor.getClass().getName().compareTo(other.processor.getClass().getName());
    }

    int getPriority() {
        return priority;
    }

    DeploymentUnitProcessor getProcessor() {
        return processor;
    }
}
