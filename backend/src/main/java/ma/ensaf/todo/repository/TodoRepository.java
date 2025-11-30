package ma.ensaf.todo.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import ma.ensaf.todo.entity.Todo;

@Repository
public interface TodoRepository extends JpaRepository<Todo, Long> {

	@Query("SELECT t FROM Todo t ORDER BY " + "CASE t.priority " + "  WHEN 'CRITICAL' THEN 1 " + "  WHEN 'HIGH' THEN 2 "
			+ "  WHEN 'MEDIUM' THEN 3 " + "  WHEN 'LOW' THEN 4 " + "END, " + "t.createdAt DESC")
	List<Todo> findAllOrderedByPriority();

	List<Todo> findByStatus(Todo.TodoStatus status);

	List<Todo> findByPriority(Todo.TodoPriority priority);

	@Query("SELECT t FROM Todo t WHERE t.dueDate < :today AND t.status = :status")
	List<Todo> findOverdue(@Param("today") LocalDate today, @Param("status") Todo.TodoStatus status);

	long countByStatus(Todo.TodoStatus status);

	long countByPriority(Todo.TodoPriority priority);

	List<Todo> findByStatusAndPriority(Todo.TodoStatus status, Todo.TodoPriority priority);

	@Query("SELECT t FROM Todo t WHERE t.dueDate BETWEEN :start AND :end AND t.status = :status")
	List<Todo> findDueSoon(@Param("start") LocalDate start, @Param("end") LocalDate end,
			@Param("status") Todo.TodoStatus status);
}