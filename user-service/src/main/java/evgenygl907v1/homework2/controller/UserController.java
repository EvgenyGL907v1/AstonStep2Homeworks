package evgenygl907v1.homework2.controller;

import evgenygl907v1.homework2.dto.UserRequest;
import evgenygl907v1.homework2.dto.UserResponse;
import evgenygl907v1.homework2.entity.User;
import evgenygl907v1.homework2.service.DefaultUserService;
import jakarta.validation.Valid;
import org.springframework.hateoas.Link;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;

import java.util.List;
import java.util.stream.Collectors;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/api/users")
@Tag(name = "User Management", description = "API для управления пользователями")
public class UserController {
    private final DefaultUserService userService;

    public UserController(DefaultUserService userService) {
        this.userService = userService;
    }

    @Operation(summary = "Получить всех пользователей", description = "Возвращает список всех пользователей с ссылками для навигации")
    @GetMapping
    public CollectionModel<EntityModel<UserResponse>> getAllUsers() {
        List<EntityModel<UserResponse>> users = userService.listUsers().stream()
                .map(user -> {
                    UserResponse response = toResponse(user);
                    return EntityModel.of(response,
                            linkTo(methodOn(UserController.class).getUserById(user.getId())).withSelfRel()
                    );
                })
                .collect(Collectors.toList());

        return CollectionModel.of(users, linkTo(methodOn(UserController.class).getAllUsers()).withSelfRel()
        );
    }

    @Operation(summary = "Получить пользователя по ID", description = "Возвращает пользователя и ссылки на связанные действия")
    @GetMapping("/{id}")
    public EntityModel<UserResponse> getUserById(@PathVariable Long id) {
        User user = userService.findUser(id);
        UserResponse response = toResponse(user);

        Link deleteLink = Link.of(linkTo(UserController.class).slash(id).toUri().toString(), "delete");

        return EntityModel.of(response,
                linkTo(methodOn(UserController.class).getUserById(id)).withSelfRel(),
                linkTo(methodOn(UserController.class).getAllUsers()).withRel("all-users"),
                linkTo(methodOn(UserController.class).updateUser(id, null)).withRel("update"),
                deleteLink
        );
    }

    @Operation(summary = "Создать пользователя", description = "Создает нового пользователя и отправляет событие в Kafka")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse createUser(@Valid @RequestBody UserRequest request) {
        User user = userService.createUser(request.getName(), request.getEmail(), request.getAge());
        return toResponse(user);
    }

    @Operation(summary = "Обновить пользователя", description = "Обновляет данные существующего пользователя")
    @PutMapping("/{id}")
    public UserResponse updateUser(@Valid @PathVariable Long id, @RequestBody UserRequest request) {
        User user = userService.updateUser(id, request.getName(), request.getEmail(), request.getAge());
        return toResponse(user);
    }

    @Operation(summary = "Удалить пользователя", description = "Удаляет пользователя и отправляет событие в Kafka")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT) // Вернет 204 No Content
    public void deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
    }

    private UserResponse toResponse(User user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setName(user.getName());
        response.setEmail(user.getEmail());
        response.setAge(user.getAge());
        response.setCreatedAt(user.getCreatedAt());
        return response;
    }
}