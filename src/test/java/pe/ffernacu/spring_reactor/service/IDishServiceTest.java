package pe.ffernacu.spring_reactor.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import pe.ffernacu.spring_reactor.model.Dish;
import pe.ffernacu.spring_reactor.repo.IDishRepository;
import pe.ffernacu.spring_reactor.service.Impl.DishServiceImpl;
import reactor.core.publisher.Flux;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@ExtendWith(SpringExtension.class)
class IDishServiceTest {

    @MockitoBean
    private IDishService service;

    @MockitoBean
    private IDishRepository iDishRepository;

    @BeforeEach
    void setUp() {
        service = new DishServiceImpl(iDishRepository);
    }

    @Test
    void findAll(){
        Mockito.when(service.findAll()).thenReturn(Flux.just(new Dish()));

        Flux<Dish> fx = service.findAll();
        assertNotNull(fx);
    }
}