package de.yannick.demoApp;

import de.yannick.demoApp.model.DeleteTodo200Response;
import de.yannick.demoApp.model.Todo;
import de.yannick.demoApp.model.TodoInput;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TodoApiImplTest {

	@InjectMocks
	private TodoApiImpl todoApi;

	@Test
	void listTodosReturnsEmptyListInitially() {
		ResponseEntity<List<Todo>> response = todoApi.listTodos();

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertNotNull(response.getBody());
		assertTrue(response.getBody().isEmpty());
	}

	@Test
	void createTodoReadsInputAndReturnsCreatedTodo() {
		TodoInput todoInput = mock(TodoInput.class);
		when(todoInput.getTask()).thenReturn("Buy milk");
		when(todoInput.getCompleted()).thenReturn(false);

		ResponseEntity<Todo> response = todoApi.createTodo(todoInput);

		assertEquals(HttpStatus.CREATED, response.getStatusCode());
		Todo created = response.getBody();
		assertNotNull(created);
		assertEquals(1, created.getId());
		assertEquals("Buy milk", created.getTask());
		assertEquals(false, created.getCompleted());
		verify(todoInput).getTask();
		verify(todoInput).getCompleted();
	}

	// Eigene Unit-Tests

	@Test
	void getTodoByIdReturnsNotFoundForUnknownId() {
		ResponseEntity<Todo> response = todoApi.getTodoById(42);

		assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
		assertNull(response.getBody());
	}

	@Test
	void updateTodoReturnsNotFoundAndDoesNotReadInputForUnknownId() {
		TodoInput todoInput = mock(TodoInput.class);

		ResponseEntity<Todo> response = todoApi.updateTodo(42, todoInput);

		assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
		assertNull(response.getBody());
		verifyNoInteractions(todoInput);
	}

	@Test
	void deleteTodoRemovesExistingTodo() {
		TodoInput todoInput = mock(TodoInput.class);
		when(todoInput.getTask()).thenReturn("Buy milk");
		when(todoInput.getCompleted()).thenReturn(false);
		Integer id = todoApi.createTodo(todoInput).getBody().getId();

		ResponseEntity<DeleteTodo200Response> response = todoApi.deleteTodo(id);

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertNotNull(response.getBody());
		assertEquals(HttpStatus.NOT_FOUND, todoApi.getTodoById(id).getStatusCode());
		assertTrue(todoApi.listTodos().getBody().isEmpty());
	}

	@Test
	void deleteTodoReturnsNotFoundForUnknownId() {
		ResponseEntity<DeleteTodo200Response> response = todoApi.deleteTodo(42);

		assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
		assertNull(response.getBody());
	}

}
