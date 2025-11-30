package ma.ensaf.todo.service;

import java.time.LocalDate; // ← Ajouter cet import
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import ma.ensaf.todo.dto.TodoStatsDTO;
import ma.ensaf.todo.entity.Todo;
import ma.ensaf.todo.repository.TodoRepository;

@Service
@RequiredArgsConstructor
@Transactional
public class TodoService {

	private final TodoRepository repository;

	/**
	 * Récupérer toutes les tâches (triées par priorité)
	 */
	@Transactional(readOnly = true)
	public List<Todo> findAll() {
		return repository.findAllOrderedByPriority();
	}

	public TodoService(TodoRepository repository) {
		this.repository = repository;
	}

	/**
	 * Récupérer une tâche par ID
	 */
	@Transactional(readOnly = true)
	public Todo findById(Long id) {
		return repository.findById(id).orElseThrow(() -> new RuntimeException("Todo not found: " + id));
	}

	/**
	 * Créer une nouvelle tâche
	 */
	public Todo create(Todo todo) {
		// Définir les valeurs par défaut si nécessaire
		if (todo.getStatus() == null) {
			todo.setStatus(Todo.TodoStatus.TODO);
		}
		if (todo.getPriority() == null) {
			todo.setPriority(Todo.TodoPriority.MEDIUM);
		}

		return repository.save(todo);
	}

	/**
	 * Mettre à jour une tâche
	 */
	public Todo update(Long id, Todo todo) {
		// Vérifier que la tâche existe
		Todo existingTodo = repository.findById(id).orElseThrow(() -> new RuntimeException("Todo not found: " + id));

		// Mettre à jour les champs
		existingTodo.setTitle(todo.getTitle());
		existingTodo.setCompleted(todo.isCompleted());

		if (todo.getStatus() != null) {
			existingTodo.setStatus(todo.getStatus());
		}

		if (todo.getPriority() != null) {
			existingTodo.setPriority(todo.getPriority());
		}

		existingTodo.setDueDate(todo.getDueDate());

		// Synchroniser completed avec status
		if (todo.isCompleted() && existingTodo.getStatus() != Todo.TodoStatus.DONE) {
			existingTodo.setStatus(Todo.TodoStatus.DONE);
		} else if (!todo.isCompleted() && existingTodo.getStatus() == Todo.TodoStatus.DONE) {
			existingTodo.setStatus(Todo.TodoStatus.TODO);
		}

		return repository.save(existingTodo);
	}

	/**
	 * Supprimer une tâche
	 */
	public void delete(Long id) {
		if (!repository.existsById(id)) {
			throw new RuntimeException("Todo not found: " + id);
		}

		repository.deleteById(id);
	}

	// ========== NOUVELLES MÉTHODES ==========

	/**
	 * Récupérer par statut
	 */
	@Transactional(readOnly = true)
	public List<Todo> findByStatus(Todo.TodoStatus status) {
		return repository.findByStatus(status);
	}

	/**
	 * Récupérer par priorité
	 */
	@Transactional(readOnly = true)
	public List<Todo> findByPriority(Todo.TodoPriority priority) {
		return repository.findByPriority(priority);
	}

	/**
	 * Récupérer les tâches en retard
	 */
	@Transactional(readOnly = true)
	public List<Todo> findOverdue() {
		return repository.findOverdue(LocalDate.now(), Todo.TodoStatus.TODO);
	}

	/**
	 * Obtenir les statistiques
	 */
	@Transactional(readOnly = true)
	public TodoStatsDTO getStats() {

		long total = repository.count();
		long todoCount = repository.countByStatus(Todo.TodoStatus.TODO);
		long doneCount = repository.countByStatus(Todo.TodoStatus.DONE);
		long cancelledCount = repository.countByStatus(Todo.TodoStatus.CANCELLED);
		long overdueCount = repository.findOverdue(LocalDate.now(), Todo.TodoStatus.TODO).size();

		long lowCount = repository.countByPriority(Todo.TodoPriority.LOW);
		long mediumCount = repository.countByPriority(Todo.TodoPriority.MEDIUM);
		long highCount = repository.countByPriority(Todo.TodoPriority.HIGH);
		long criticalCount = repository.countByPriority(Todo.TodoPriority.CRITICAL);

		double completionRate = total > 0 ? (double) doneCount / total * 100 : 0;

		TodoStatsDTO stats = new TodoStatsDTO();
		stats.setTotal(total);
		stats.setTodoCount(todoCount);
		stats.setDoneCount(doneCount);
		stats.setCancelledCount(cancelledCount);
		stats.setOverdueCount(overdueCount);
		stats.setLowPriorityCount(lowCount);
		stats.setMediumPriorityCount(mediumCount);
		stats.setHighPriorityCount(highCount);
		stats.setCriticalPriorityCount(criticalCount);
		stats.setCompletionRate(Math.round(completionRate * 100.0) / 100.0);

		return stats;
	}

	/**
	 * Mettre à jour le statut uniquement
	 */
	public Todo updateStatus(Long id, Todo.TodoStatus status) {
		Todo todo = repository.findById(id).orElseThrow(() -> new RuntimeException("Todo not found: " + id));

		todo.setStatus(status);

		// Synchroniser completed avec status
		todo.setCompleted(status == Todo.TodoStatus.DONE);

		return repository.save(todo);
	}

	/**
	 * Mettre à jour la priorité uniquement
	 */
	public Todo updatePriority(Long id, Todo.TodoPriority priority) {
		Todo todo = repository.findById(id).orElseThrow(() -> new RuntimeException("Todo not found: " + id));

		todo.setPriority(priority);

		return repository.save(todo);
	}
}