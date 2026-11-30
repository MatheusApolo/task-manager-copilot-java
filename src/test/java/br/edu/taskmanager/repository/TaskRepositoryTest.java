package br.edu.taskmanager.repository;

import br.edu.taskmanager.entity.Task;
import br.edu.taskmanager.entity.TaskPriority;
import br.edu.taskmanager.entity.TaskStatus;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest
class TaskRepositoryTest {
    @Autowired
    private TaskRepository repository;

    @Test
    void shouldFindTitleSubstringIgnoringCase() {
        repository.saveAll(List.of(
                new Task("Estudar Copilot", "Lab", TaskStatus.PENDING, TaskPriority.MEDIUM),
                new Task("COPILOT avancado", "Curso", TaskStatus.DONE, TaskPriority.HIGH),
                new Task("Estudar Java", "Curso", TaskStatus.PENDING, TaskPriority.LOW)));
        repository.flush();

        List<Task> results = repository.findByTitleContainingIgnoreCase("cOpIlOt");

        assertEquals(2, results.size());
        assertEquals(
                Set.of("Estudar Copilot", "COPILOT avancado"),
                results.stream().map(Task::getTitle).collect(java.util.stream.Collectors.toSet()));
    }

    @Test
    void shouldFindTasksByStatus() {
        repository.saveAll(List.of(
                new Task("Tarefa pendente 1", "Lab", TaskStatus.PENDING, TaskPriority.MEDIUM),
                new Task("Tarefa concluída", "Curso", TaskStatus.DONE, TaskPriority.HIGH),
                new Task("Tarefa pendente 2", "Exercício", TaskStatus.PENDING, TaskPriority.LOW)));
        repository.flush();

        List<Task> results = repository.findByStatus(TaskStatus.PENDING);

        assertEquals(2, results.size());
        assertEquals(
                Set.of("Tarefa pendente 1", "Tarefa pendente 2"),
                results.stream().map(Task::getTitle).collect(java.util.stream.Collectors.toSet()));
    }

    @Test
    void shouldCombineTitleAndStatusFilters() {
        repository.saveAll(List.of(
                new Task("Copilot pendente", "Lab", TaskStatus.PENDING, TaskPriority.MEDIUM),
                new Task("Copilot concluido", "Curso", TaskStatus.DONE, TaskPriority.HIGH),
                new Task("Java pendente", "Curso", TaskStatus.PENDING, TaskPriority.LOW)));
        repository.flush();

        List<Task> results = repository.findByTitleContainingIgnoreCaseAndStatus("copilot", TaskStatus.PENDING);

        assertEquals(1, results.size());
        assertEquals("Copilot pendente", results.get(0).getTitle());
        assertEquals(TaskStatus.PENDING, results.get(0).getStatus());
    }
}
