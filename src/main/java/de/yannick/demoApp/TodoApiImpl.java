package de.yannick.demoApp;

import de.yannick.demoApp.api.DefaultApi;
import de.yannick.demoApp.model.DeleteTodo200Response;
import de.yannick.demoApp.model.Todo;
import de.yannick.demoApp.model.TodoInput;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

@RestController
public class TodoApiImpl implements DefaultApi {

    private final HashMap<Integer, Todo> todoStorage = new HashMap<>();
    private int currentId = 1;

    @Override
    public ResponseEntity<List<Todo>> listTodos() {
        List<Todo> todos = new ArrayList<>(todoStorage.values());
        return ResponseEntity.ok(todos);
    }

    @Override
    public ResponseEntity<Todo> getTodoById(Integer id) {
        Todo todo = todoStorage.get(id);
        if (todo == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(todo);
    }

    @Override
    public ResponseEntity<Todo> createTodo(TodoInput todoInput) {
        Todo todo = new Todo();
        todo.setId(currentId++);
        todo.setTask(todoInput.getTask());
        todo.setCompleted(todoInput.getCompleted());
        todoStorage.put(todo.getId(), todo);
        return ResponseEntity.status(201).body(todo);
    }

    @Override
    public ResponseEntity<Todo> updateTodo(Integer id, TodoInput todoInput) {
        Todo existingTodo = todoStorage.get(id);
        if (existingTodo == null) {
            return ResponseEntity.notFound().build();
        }
        existingTodo.setTask(todoInput.getTask());
        existingTodo.setCompleted(todoInput.getCompleted());
        return ResponseEntity.ok(existingTodo);
    }

    @Override
    public ResponseEntity<DeleteTodo200Response> deleteTodo(Integer id) {
        Todo removedTodo = todoStorage.remove(id);
        if (removedTodo == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(new DeleteTodo200Response());
    }
}
