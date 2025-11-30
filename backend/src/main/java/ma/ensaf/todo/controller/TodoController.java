package ma.ensaf.todo.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import ma.ensaf.todo.dto.TodoStatsDTO;
import ma.ensaf.todo.entity.Todo;
import ma.ensaf.todo.service.TodoService;

@RestController
@RequestMapping("/api/todos")
@CrossOrigin(origins = "http://localhost:4200", allowCredentials = "true")
@RequiredArgsConstructor
public class TodoController {

	private final TodoService service;

	public TodoController(TodoService service) {
		super();
		this.service = service;
	}

	@GetMapping
	public List<Todo> findAll() {
		return service.findAll();
	}

	@GetMapping("/{id}")
	public Todo findById(@PathVariable Long id) {
		return service.findById(id);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Todo create(@Valid @RequestBody Todo todo) {
		return service.create(todo);
	}

	@PutMapping("/{id}")
	public Todo update(@PathVariable Long id, @Valid @RequestBody Todo todo) {
		return service.update(id, todo);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable Long id) {
		service.delete(id);
	}

	@GetMapping("/status/{status}")
	public List<Todo> findByStatus(@PathVariable Todo.TodoStatus status) {
		return service.findByStatus(status);
	}

	@GetMapping("/priority/{priority}")
	public List<Todo> findByPriority(@PathVariable Todo.TodoPriority priority) {
		return service.findByPriority(priority);
	}

	@GetMapping("/overdue")
	public List<Todo> findOverdue() {
		return service.findOverdue();
	}

	@GetMapping("/stats")
	public TodoStatsDTO getStats() {
		return service.getStats();
	}

	@PatchMapping("/{id}/status")
	public Todo updateStatus(@PathVariable Long id, @RequestParam Todo.TodoStatus status) {
		return service.updateStatus(id, status);
	}

	@PatchMapping("/{id}/priority")
	public Todo updatePriority(@PathVariable Long id, @RequestParam Todo.TodoPriority priority) {
		return service.updatePriority(id, priority);
	}
}