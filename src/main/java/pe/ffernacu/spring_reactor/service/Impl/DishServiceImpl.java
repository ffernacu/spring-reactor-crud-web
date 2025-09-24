package pe.ffernacu.spring_reactor.service.Impl;


import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pe.ffernacu.spring_reactor.model.Dish;
import pe.ffernacu.spring_reactor.repo.IDishRepository;
import pe.ffernacu.spring_reactor.repo.IGenericRepository;
import pe.ffernacu.spring_reactor.service.IDishService;

/**
 * IDishService: al extender de la implementacion generica ya no es necesario implementarlo
 * es opcional cuando haya abtracciones de nuevos metodos propia de IDishService
 * en resumen se agrega para futuros metodos
 */
@Service
@RequiredArgsConstructor
public class DishServiceImpl extends IGenericServiceImpl<Dish, String> implements IDishService {

    private final IDishRepository iDishRepository;

    @Override
    protected IGenericRepository<Dish, String> getGenericRepo() {
        return iDishRepository;
    }
}
