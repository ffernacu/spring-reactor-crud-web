package pe.ffernacu.spring_reactor.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;
import pe.ffernacu.spring_reactor.handler.ClientHandler;
import pe.ffernacu.spring_reactor.handler.DishHandler;
import pe.ffernacu.spring_reactor.handler.InvoiceHandler;

import static org.springframework.web.reactive.function.server.RequestPredicates.*;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
public class RouterConfig {

    @Bean
    public RouterFunction<ServerResponse> routesDish(DishHandler dishHandler){
        return route(GET("/v2/dishes"), dishHandler::findAll)
                .andRoute(GET("/v2/dishes/{id}"),dishHandler::findById)
                .andRoute(POST("/v2/dishes"), dishHandler::save)
                .andRoute(PUT("/v2/dishes"), dishHandler::update)
                .andRoute(DELETE("/v2/dishes"), dishHandler::delete);
    }

    @Bean
    public RouterFunction<ServerResponse> routesClient(ClientHandler clientHandler){
        return route(GET("/v2/clients"), clientHandler::findAll)
                .andRoute(GET("/v2/clients/{id}"),clientHandler::findById)
                .andRoute(POST("/v2/clients"), clientHandler::save)
                .andRoute(PUT("/v2/clients"), clientHandler::update)
                .andRoute(DELETE("/v2/clients"), clientHandler::delete);
    }

    @Bean
    public RouterFunction<ServerResponse> routesInvoice(InvoiceHandler invoiceHandler){
        return route(GET("/v2/invoices"), invoiceHandler::findAll)
                .andRoute(GET("/v2/invoices/{id}"),invoiceHandler::findById)
                .andRoute(POST("/v2/invoices"), invoiceHandler::save)
                .andRoute(PUT("/v2/invoices"), invoiceHandler::update)
                .andRoute(DELETE("/v2/invoices"), invoiceHandler::delete);
    }
}
