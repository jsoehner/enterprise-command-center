package com.camel.aggregator.routes;

import com.camel.aggregator.model.Order;
import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class WorkOrderRoute extends RouteBuilder {

    private static final String ORDER_ID_PATTERN = "ORD-[A-Z0-9]{4,16}";

    @Override
    public void configure() throws Exception {

        // Map validation failures to 400 and everything else to a generic 500.
        // Prevents Camel's default HTTP binding from leaking exception messages and
        // stack traces to API clients (CWE-209).
        onException(IllegalArgumentException.class)
            .handled(true)
            .log("Rejected invalid work-order request: ${exception.class.simpleName}")
            .setHeader(Exchange.HTTP_RESPONSE_CODE, constant(400))
            .setHeader(Exchange.CONTENT_TYPE, constant("application/json"))
            .process(exchange -> exchange.getMessage().setBody(
                Map.of("status", 400, "error", "Bad Request",
                       "message", exchange.getProperty(Exchange.EXCEPTION_CAUGHT, Exception.class).getMessage())));

        onException(IllegalStateException.class)
            .handled(true)
            .setHeader(Exchange.HTTP_RESPONSE_CODE, constant(503))
            .setHeader(Exchange.CONTENT_TYPE, constant("application/json"))
            .setBody(constant(Map.of("status", 503, "error", "Service Unavailable")));

        onException(Exception.class)
            .handled(true)
            .log(org.apache.camel.LoggingLevel.ERROR, "Unhandled work-order error: ${exception.class.name}")
            .setHeader(Exchange.HTTP_RESPONSE_CODE, constant(500))
            .setHeader(Exchange.CONTENT_TYPE, constant("application/json"))
            .setBody(constant(Map.of("status", 500, "error", "Internal Server Error")));

        rest("/orders")
            .get("/summary")
                .to("bean:workOrderService?method=getQueueSummary")
            
            .get("/all")
                .to("bean:workOrderService?method=getAllOrders")
            
            .post("/create")
                .type(Order.class)
                .to("bean:workOrderService?method=submitOrder")
            
            .get("/billing")
                .to("bean:workOrderService?method=getPendingBilling")
            
            .post("/billing/{id}/bill")
                .to("direct:process-billing")
            
            .get("/shipping")
                .to("bean:workOrderService?method=getPendingShipping")
            
            .post("/shipping/{id}/ship")
                .to("direct:process-shipping");

        rest("/health")
            .get("/status")
                .to("bean:serviceHealthMonitor?method=getAllStatuses");

        from("direct:validate-order-id")
            .process(exchange -> {
                String id = exchange.getMessage().getHeader("id", String.class);
                if (id == null || !id.matches(ORDER_ID_PATTERN)) {
                    throw new IllegalArgumentException("Invalid Order ID format. Expected format 'ORD-[A-Z0-9]{4,16}'.");
                }
            });

        from("direct:process-billing")
            .to("direct:validate-order-id")
            .log("Processing billing for order ${header.id}")
            .to("bean:workOrderService?method=billOrder")
            .setBody(constant("Order billed successfully"));

        from("direct:process-shipping")
            .to("direct:validate-order-id")
            .log("Processing shipping for order ${header.id}")
            .to("bean:workOrderService?method=shipOrder")
            .setBody(constant("Order shipped successfully"));
    }
}
