package ma.ensaf.todo.dto;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.validation.constraints.NotBlank;
import ma.ensaf.todo.entity.Todo;

public class TodoDTO {

	private Long id;

	@NotBlank(message = "Le titre est obligatoire")
	private String title;

	private boolean completed;

	private Todo.TodoStatus status;

	private Todo.TodoPriority priority;

	@Column(name = "due_date")
	private LocalDate dueDate;

	@Column(name = "created_at")
	private LocalDate createdAt;

	@Column(name = "updated_at")
	private LocalDate updatedAt;

	private boolean overdue;

	public TodoDTO() {
	}

	public TodoDTO(Long id, String title, boolean completed, Todo.TodoStatus status, Todo.TodoPriority priority,
			LocalDate dueDate, LocalDate createdAt, LocalDate updatedAt, boolean overdue) {
		this.id = id;
		this.title = title;
		this.completed = completed;
		this.status = status;
		this.priority = priority;
		this.dueDate = dueDate;
		this.createdAt = createdAt;
		this.updatedAt = updatedAt;
		this.overdue = overdue;
	}

	// Getters et Setters
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public boolean isCompleted() {
		return completed;
	}

	public void setCompleted(boolean completed) {
		this.completed = completed;
	}

	public Todo.TodoStatus getStatus() {
		return status;
	}

	public void setStatus(Todo.TodoStatus status) {
		this.status = status;
	}

	public Todo.TodoPriority getPriority() {
		return priority;
	}

	public void setPriority(Todo.TodoPriority priority) {
		this.priority = priority;
	}

	public LocalDate getDueDate() {
		return dueDate;
	}

	public void setDueDate(LocalDate dueDate) {
		this.dueDate = dueDate;
	}

	public LocalDate getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDate createdAt) {
		this.createdAt = createdAt;
	}

	public LocalDate getUpdatedAt() {
		return updatedAt;
	}

	public void setUpdatedAt(LocalDate updatedAt) {
		this.updatedAt = updatedAt;
	}

	public boolean isOverdue() {
		return overdue;
	}

	public void setOverdue(boolean overdue) {
		this.overdue = overdue;
	}

	// Conversion Entity -> DTO
	public static TodoDTO fromEntity(Todo todo) {
		return new TodoDTO();
	}

	// Conversion DTO -> Entity
	public Todo toEntity() {
		Todo todo = new Todo();
		todo.setId(this.id);
		todo.setTitle(this.title);
		todo.setCompleted(this.completed);
		todo.setStatus(this.status != null ? this.status : Todo.TodoStatus.TODO);
		todo.setPriority(this.priority != null ? this.priority : Todo.TodoPriority.MEDIUM);
		todo.setDueDate(this.dueDate);
		return todo;
	}
}
