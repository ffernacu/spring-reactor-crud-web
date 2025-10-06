package pe.ffernacu.spring_reactor.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.ffernacu.spring_reactor.model.Dish;
import pe.ffernacu.spring_reactor.service.IDishService;
import reactor.core.publisher.Flux;

import java.time.Duration;
import java.util.UUID;

@RestController
@RequestMapping("/v1/backpressure")
@RequiredArgsConstructor
public class BackPresureController {
    private final IDishService iDishService;

    @GetMapping(value = "/event" , produces = "text/event-stream")
    public Flux<Dish> eventStream(){
        return Flux.interval(Duration.ofMillis(10))
                .map(t -> new Dish(UUID.randomUUID().toString(), "Soda", 10.8, true));
    }

    @GetMapping(value = "/json", produces = "application/json")
    public Flux<Dish> json(){
        return Flux.interval(Duration.ofMillis(10))
                .map(t -> new Dish(UUID.randomUUID().toString(), "Soda", 10.8, true));
    }

    @GetMapping(value = "/event2" , produces = "text/event-stream")
    public Flux<Dish> eventStream2(){
        return iDishService.findAll().repeat(1000);
    }

    @GetMapping(value = "/json2", produces = "application/json")
    public Flux<Dish> json2(){
        return iDishService.findAll().repeat(1000);
    }

    @GetMapping("/limitRate")
    public Flux<Integer> limitRange(){
        return Flux.range(1,1000)
                .log()
                //.limitRate(6)
                .limitRate(100,10)
                .delayElements(Duration.ofMillis(1));
    }


}
