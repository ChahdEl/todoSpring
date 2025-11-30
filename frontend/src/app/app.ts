import { Component, signal, effect, OnInit } from '@angular/core'; 
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MatIconModule } from '@angular/material/icon';
import { TodoService } from './services/todo.service';
import { Todo } from './models/todo.model';
import { MatButtonModule } from '@angular/material/button';

type TodoStatus = 'TODO' | 'DONE' | 'CANCELLED';
type TodoPriority = 'LOW' | 'MEDIUM' | 'HIGH' | 'CRITICAL';


interface TodoWithStatus extends Todo {
  status: TodoStatus;
  priority: TodoPriority;
}

@Component({
  selector: 'app-root',
  imports: [CommonModule, MatIconModule, MatButtonModule, FormsModule],
  templateUrl: './app.html',
  styleUrl: './app.scss'
})
export class App implements OnInit { 
  todos = signal<TodoWithStatus[]>([]);
  isLoading = signal(true);
  isDark = signal(window.matchMedia('(prefers-color-scheme: dark)').matches);
  editingTodo = signal<TodoWithStatus | null>(null);
  editTitle = '';
  editPriority: TodoPriority = 'MEDIUM';
  editDueDate = '';
 
  private draggedTodo: TodoWithStatus | null = null;

  constructor(private todoService: TodoService) {
    const media = window.matchMedia('(prefers-color-scheme: dark)');
    media.addEventListener('change', e => this.isDark.set(e.matches));
    effect(() => document.documentElement.dataset['theme'] = this.isDark() ? 'dark' : 'light');
  }
  ngOnInit() {
    this.loadTodos();
  }
  
  loadTodos() {
    this.isLoading.set(true);
    
    this.todoService.getTodos().subscribe({
      next: (data) => {
        const todosWithStatus: TodoWithStatus[] = data.map(todo => {
          console.log('🔍 Todo individuel:', todo);
          return {
            ...todo,
            status: (todo as any).status || (todo.completed ? 'DONE' : 'TODO'),
            priority: (todo as any).priority || 'MEDIUM'
          };
        });
        
        const priorityOrder: Record<TodoPriority, number> = {
          CRITICAL: 0,
          HIGH: 1,
          MEDIUM: 2,
          LOW: 3
        };
        todosWithStatus.sort((a, b) => priorityOrder[a.priority] - priorityOrder[b.priority]);
        
        this.todos.set(todosWithStatus);
        this.isLoading.set(false);
        
      },
      error: (err) => {
        this.isLoading.set(false);
      }
    });
  }

  addTodo(title: string, priority: string = 'MEDIUM', dueDate: string = '') {
    if (!title.trim()) return;
    
    const newTodo: Todo = {
      title: title.trim(),
      completed: false,
      priority: priority as TodoPriority,
      dueDate: dueDate || undefined
    };
    
    this.todoService.addTodo(newTodo).subscribe(todo => {
      const todoWithStatus: TodoWithStatus = { 
        ...todo, 
        status: (todo as any).status || 'TODO',
        priority: (todo as any).priority || 'MEDIUM'
      };
      this.todos.update(t => {
        const updated = [...t, todoWithStatus];
        const priorityOrder: Record<TodoPriority, number> = {
          CRITICAL: 0,
          HIGH: 1,
          MEDIUM: 2,
          LOW: 3
        };
        updated.sort((a, b) => priorityOrder[a.priority] - priorityOrder[b.priority]);
        return updated;
      });
    });
  }

  delete(id?: number) {
    if (!id) return;
    this.todoService.deleteTodo(id).subscribe(() => {
      this.todos.update(t => t.filter(x => x.id !== id));
    });
  }

  toggleTheme() {
    this.isDark.set(!this.isDark());
  }

  editTodo(todo: TodoWithStatus) {
    this.editingTodo.set(todo);
    this.editTitle = todo.title;
    this.editPriority = todo.priority;
    this.editDueDate = todo.dueDate || '';
  }

  saveEdit() {
    const todo = this.editingTodo();
    if (!todo || !this.editTitle.trim()) return;

    const updatedTodo: Todo = {
      ...todo,
      title: this.editTitle.trim(),
      priority: this.editPriority,
      dueDate: this.editDueDate || undefined
    };

    this.todoService.updateTodo(updatedTodo).subscribe(() => {
      this.todos.update(todos => {
        const updated = todos.map(t =>
          t.id === todo.id
            ? { ...t, title: this.editTitle.trim(), priority: this.editPriority, dueDate: this.editDueDate || undefined }
            : t
        );
        
        const priorityOrder: Record<TodoPriority, number> = {
          CRITICAL: 0,
          HIGH: 1,
          MEDIUM: 2,
          LOW: 3
        };
        updated.sort((a, b) => priorityOrder[a.priority] - priorityOrder[b.priority]);
        return updated;
      });
      this.cancelEdit();
    });
  }

  cancelEdit() {
    this.editingTodo.set(null);
    this.editTitle = '';
    this.editPriority = 'MEDIUM';
    this.editDueDate = '';
  }


  getPriorityLabel(priority?: TodoPriority): string {
    const labels: Record<TodoPriority, string> = {
      LOW: '🟢 Basse',
      MEDIUM: '🟡 Moyenne',
      HIGH: '🟠 Haute',
      CRITICAL: '🔴 Critique'
    };
    return labels[priority || 'MEDIUM'];
  }

  formatDate(dateStr?: string): string {
    if (!dateStr) return '';
    
    const date = new Date(dateStr);
    const today = new Date();
    const tomorrow = new Date(today);
    tomorrow.setDate(tomorrow.getDate() + 1);
    
    const dateOnly = new Date(date.getFullYear(), date.getMonth(), date.getDate());
    const todayOnly = new Date(today.getFullYear(), today.getMonth(), today.getDate());
    const tomorrowOnly = new Date(tomorrow.getFullYear(), tomorrow.getMonth(), tomorrow.getDate());
    
    if (dateOnly.getTime() === todayOnly.getTime()) {
      return "Aujourd'hui";
    } else if (dateOnly.getTime() === tomorrowOnly.getTime()) {
      return 'Demain';
    }
    
    return date.toLocaleDateString('fr-FR', { day: 'numeric', month: 'short' });
  }

  isOverdue(dateStr?: string): boolean {
    if (!dateStr) return false;
    const dueDate = new Date(dateStr);
    const today = new Date();
    today.setHours(0, 0, 0, 0);
    dueDate.setHours(0, 0, 0, 0);
    return dueDate < today;
  }

  onDragStart(event: DragEvent, todo: TodoWithStatus) {
    this.draggedTodo = todo;
    
    if (event.target) {
      (event.target as HTMLElement).classList.add('dragging');
    }
    
    if (event.dataTransfer) {
      event.dataTransfer.effectAllowed = 'move';
      event.dataTransfer.setData('text/plain', todo.id?.toString() || '');
    }
  }

  onDragEnd(event: DragEvent) {
    if (event.target) {
      (event.target as HTMLElement).classList.remove('dragging');
    }
  }

  onDragOver(event: DragEvent) {
    event.preventDefault();
    
    if (event.dataTransfer) {
      event.dataTransfer.dropEffect = 'move';
    }
  }

  onDrop(event: DragEvent, newStatus: TodoStatus) {
    event.preventDefault();
    
    if (!this.draggedTodo) return;

    const todoId = this.draggedTodo.id;
    const oldStatus = this.draggedTodo.status;

    if (oldStatus === newStatus) {
      this.draggedTodo = null;
      return;
    }

    this.todos.update(todos => 
      todos.map(t => 
        t.id === todoId 
          ? { 
              ...t, 
              status: newStatus, 
              completed: newStatus === 'DONE' 
            }
          : t
      )
    );

    const updatedTodo: Todo = {
      ...this.draggedTodo,
      status: newStatus,
      completed: newStatus === 'DONE'
    };

    this.todoService.updateTodo(updatedTodo).subscribe({
      next: () => {
        console.log(`Tâche déplacée vers ${newStatus}`);
      },
      error: (err) => {
        console.error('Erreur lors du déplacement:', err);
        this.todos.update(todos => 
          todos.map(t => 
            t.id === todoId 
              ? { 
                  ...t, 
                  status: oldStatus, 
                  completed: oldStatus === 'DONE' 
                }
              : t
          )
        );
      }
    });

    this.draggedTodo = null;
  }

  getTodosByStatus(status: TodoStatus): TodoWithStatus[] {
    return this.todos().filter(t => t.status === status);
  }
}