export interface Todo {
  id?: number;
  title: string;
  completed: boolean;
  status?: 'TODO' | 'DONE' | 'CANCELLED';
  priority?: 'LOW' | 'MEDIUM' | 'HIGH' | 'CRITICAL';
  dueDate?: string;
  createdAt?: string;
  updatedAt?: string;
}
