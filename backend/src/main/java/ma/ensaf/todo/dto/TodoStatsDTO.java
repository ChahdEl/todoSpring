package ma.ensaf.todo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO pour les statistiques
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TodoStatsDTO {

	private long total;
	private long todoCount;
	private long doneCount;
	private long cancelledCount;
	private long overdueCount;

	private long lowPriorityCount;
	private long mediumPriorityCount;
	private long highPriorityCount;
	private long criticalPriorityCount;

	private double completionRate;

	public long getTotal() {
		return total;
	}

	public void setTotal(long total) {
		this.total = total;
	}

	public long getTodoCount() {
		return todoCount;
	}

	public void setTodoCount(long todoCount) {
		this.todoCount = todoCount;
	}

	public long getDoneCount() {
		return doneCount;
	}

	public void setDoneCount(long doneCount) {
		this.doneCount = doneCount;
	}

	public long getCancelledCount() {
		return cancelledCount;
	}

	public void setCancelledCount(long cancelledCount) {
		this.cancelledCount = cancelledCount;
	}

	public long getOverdueCount() {
		return overdueCount;
	}

	public void setOverdueCount(long overdueCount) {
		this.overdueCount = overdueCount;
	}

	public long getLowPriorityCount() {
		return lowPriorityCount;
	}

	public void setLowPriorityCount(long lowPriorityCount) {
		this.lowPriorityCount = lowPriorityCount;
	}

	public long getMediumPriorityCount() {
		return mediumPriorityCount;
	}

	public void setMediumPriorityCount(long mediumPriorityCount) {
		this.mediumPriorityCount = mediumPriorityCount;
	}

	public long getHighPriorityCount() {
		return highPriorityCount;
	}

	public void setHighPriorityCount(long highPriorityCount) {
		this.highPriorityCount = highPriorityCount;
	}

	public long getCriticalPriorityCount() {
		return criticalPriorityCount;
	}

	public void setCriticalPriorityCount(long criticalPriorityCount) {
		this.criticalPriorityCount = criticalPriorityCount;
	}

	public double getCompletionRate() {
		return completionRate;
	}

	public void setCompletionRate(double completionRate) {
		this.completionRate = completionRate;
	}

}