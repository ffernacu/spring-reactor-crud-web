package pe.ffernacu.spring_reactor.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.web.WebProperties;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import pe.ffernacu.spring_reactor.dto.DishDTO;
import pe.ffernacu.spring_reactor.model.Dish;
import pe.ffernacu.spring_reactor.service.IDishService;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@WebFluxTest(controllers = DishController.class)
class DishControllerTest {

    @Autowired
    private WebTestClient client;

    @MockitoBean //antes MockBean
    private IDishService service;

    @Qualifier("defaultMapper")
    @MockitoBean
    private ModelMapper modelMapper;

    @MockitoBean
    private WebProperties.Resources resources;

    private Dish dish1;
    private Dish dish2;
    private DishDTO dishDTO1;
    private DishDTO dishDTO2;
    private List<Dish> dishes;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        dish1 = new Dish("1", "Soda", 28.7,true);
        dish2 = new Dish("2", "Pizza", 2.7,true);

        dishDTO1 = new DishDTO("1", "Soda", 28.7,true);
        dishDTO2 = new DishDTO("2", "Pizza", 2.7,true);

        dishes = Arrays.asList(dish1, dish2);
    }

    @Test
    void findAll() {
        when(service.findAll()).thenReturn(Flux.fromIterable(dishes));
        when(modelMapper.map(dish1, DishDTO.class)).thenReturn(dishDTO1);
        when(modelMapper.map(dish2, DishDTO.class)).thenReturn(dishDTO2);

        client.get()
                .uri("/v1/dishes")
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.APPLICATION_JSON);
    }

    @Test
    void save() {

        Mockito.when(service.save(any())).thenReturn(Mono.just(dish1));
        when(modelMapper.map(dish1, DishDTO.class)).thenReturn(dishDTO1);

        client.post()
                .uri("/v1/dishes")
                .accept(MediaType.APPLICATION_JSON)
                .body(Mono.just(dishDTO1), DishDTO.class)
                .exchange()
                .expectStatus().isCreated()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.nameDish").isNotEmpty();
    }

    @Test
    void update() {

        Mockito.when(service.update(any(), any())).thenReturn(Mono.just(dish1));
        Mockito.when(modelMapper.map(dish1, DishDTO.class)).thenReturn(dishDTO1);

        client.put()
                .uri("/v1/dishes/update?id=".concat(dish1.getId()))
                .accept(MediaType.APPLICATION_JSON)
                .body(Mono.just(dishDTO1), DishDTO.class)
                .exchange()
                .expectStatus().isAccepted()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.nameDish").isNotEmpty();
    }

    @Test
    void findById() {
    }

    @Test
    void deleteById_NoContent() {
        Mockito.when(service.deleteById(any())).thenReturn(Mono.just(true));

        client.delete()
                .uri("/v1/dishes/".concat(dishDTO1.getId()))
                .exchange()
                .expectStatus().isNoContent();
    }

    @Test
    void deleteById_NotFound() {
        Mockito.when(service.deleteById(any())).thenReturn(Mono.just(false));

        client.delete()
                .uri("/v1/dishes/".concat(dishDTO1.getId()))
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    void getPage() {
    }

    @Test
    void getHateoas() {
    }
}