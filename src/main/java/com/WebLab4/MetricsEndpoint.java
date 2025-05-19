package com.WebLab4;

import io.micrometer.core.instrument.binder.jvm.JvmGcMetrics;
import io.micrometer.core.instrument.binder.jvm.JvmMemoryMetrics;
import io.micrometer.core.instrument.binder.jvm.ClassLoaderMetrics;
import io.micrometer.prometheusmetrics.PrometheusConfig;
import io.micrometer.prometheusmetrics.PrometheusMeterRegistry;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;

import java.util.List;

@Path("/metrics")
public class MetricsEndpoint {

    private final PrometheusMeterRegistry registry = new PrometheusMeterRegistry(PrometheusConfig.DEFAULT);

    public MetricsEndpoint() {
        new JvmMemoryMetrics().bindTo(registry);
        new JvmGcMetrics().bindTo(registry);
        new ClassLoaderMetrics().bindTo(registry);

        new JMXBinder(
                "com.WebLab4:type=HitStatistics",
                "total_points",
                "TotalPoints",
                List.of("HitStatistics", "total_points")
        ).bindTo(registry);

        new JMXBinder(
                "com.WebLab4:type=HitStatistics",
                "misses",
                "Misses",
                List.of("HitStatistics", "misses")
        ).bindTo(registry);

        new JMXBinder(
                "com.WebLab4:type=HitRatio",
                "hit_ratio",
                "HitRatio",
                List.of("HitStatistics", "hit_ratio")
        ).bindTo(registry);
    }

    @GET
    @Produces("text/plain")
    public String getMetrics() {
        return registry.scrape();
    }
}
