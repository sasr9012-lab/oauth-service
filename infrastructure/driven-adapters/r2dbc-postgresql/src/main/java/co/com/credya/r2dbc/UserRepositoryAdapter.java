package co.com.credya.r2dbc;

import co.com.credya.model.user.User;
import co.com.credya.model.user.gateways.UserRepository;
import co.com.credya.r2dbc.entity.UserEntity;
import co.com.credya.r2dbc.helper.ReactiveAdapterOperations;
import lombok.extern.slf4j.Slf4j;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.reactive.TransactionalOperator;
import reactor.core.publisher.Mono;

@Slf4j
@Repository
public class UserRepositoryAdapter extends ReactiveAdapterOperations<
        User,
        UserEntity,
        Long,
        UserReactiveRepository
> implements UserRepository{

    private final TransactionalOperator operator;
    private final UserReactiveRepository repository;

    public UserRepositoryAdapter(UserReactiveRepository repository, ObjectMapper mapper,TransactionalOperator operator){
        super(repository, mapper, entity -> mapper.map(entity,User.class));
        this.operator = operator;
        this.repository = repository;
    }

    @Override
    public Mono<User> save(User user){
        log.trace("Saving user to database: {}", user);
        return super.save(user)
                .doOnNext(saved -> log.info("User saved in DB: {}", saved))
                .as(operator::transactional)
                .doOnError(e -> log.error("Error saving user: {}", user, e));
    }

    @Override
    public Mono<Boolean> existsByEmail(String email) {
        log.info("Checking if email exists: " + email);
        return repository.existsByEmail(email)
                .doOnNext(exists -> log.info("Email " + email + " exists? " + exists));
    }

}
