package evgenygl907v1.homework2.service;

import evgenygl907v1.homework2.dao.UserRepository;
import evgenygl907v1.homework2.entity.User;
import evgenygl907v1.homework2.exception.UserNotFoundException;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.List;

@Service
public class DefaultUserService {
    private final UserRepository userRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;

    public DefaultUserService(UserRepository userRepository, KafkaTemplate<String, String> kafkaTemplate) {
        this.userRepository = userRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Transactional
    public User createUser(String name, String email, Integer age) {
        User user = new User(name, email, age);
        User saved = userRepository.save(user);

//        String jsonMessage = String.format("{\"operation\":\"CREATE\",\"email\":\"%s\"}", saved.getEmail());
//        kafkaTemplate.send("user-events", jsonMessage);
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                String jsonMessage = String.format("{\"operation\":\"CREATE\",\"email\":\"%s\"}", saved.getEmail());
                kafkaTemplate.send("user-events", jsonMessage);
            }
        });

        return saved;
    }

    public User findUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("Пользователь с id " + id + " не найден"));
    }

    public List<User> listUsers() {
        return userRepository.findAll();
    }

    @Transactional
    public User updateUser(Long id, String name, String email, Integer age) {
        User user = findUser(id);
        user.setName(name);
        user.setEmail(email);
        user.setAge(age);
        return userRepository.save(user);
    }

    @Transactional
    public void deleteUser(Long id) {
        User user = findUser(id);
        userRepository.deleteById(id);

//        String jsonMessage = String.format("{\"operation\":\"DELETE\",\"email\":\"%s\"}", user.getEmail());
//        kafkaTemplate.send("user-events", jsonMessage);
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                String jsonMessage = String.format("{\"operation\":\"DELETE\",\"email\":\"%s\"}", user.getEmail());
                kafkaTemplate.send("user-events", jsonMessage);
            }
        });
    }
}