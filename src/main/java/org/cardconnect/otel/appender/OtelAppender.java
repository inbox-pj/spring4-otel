package org.cardconnect.otel.appender;

import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.instrumentation.logback.appender.v1_0.OpenTelemetryAppender;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

/**
 * This component installs the OpenTelemetry Logback appender to automatically
 * include trace and span IDs in log entries.
 */
@Component
class OtelAppender implements InitializingBean {

    private final OpenTelemetry openTelemetry;

    OtelAppender(OpenTelemetry openTelemetry) {
        this.openTelemetry = openTelemetry;
    }

    @Override
    public void afterPropertiesSet() {
        OpenTelemetryAppender.install(this.openTelemetry);
    }

}
