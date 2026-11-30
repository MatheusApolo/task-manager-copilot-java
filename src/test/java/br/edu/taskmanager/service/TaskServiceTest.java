package br.edu.taskmanager.service;
import static org.junit.jupiter.api.Assertions.*; import static org.mockito.Mockito.*;
import br.edu.taskmanager.dto.TaskRequest; import br.edu.taskmanager.entity.*; import br.edu.taskmanager.exception.TaskNotFoundException; import br.edu.taskmanager.repository.TaskRepository;
import java.util.List; import java.util.Optional; import org.junit.jupiter.api.*; import org.mockito.*;
class TaskServiceTest {
 @Mock TaskRepository repository; @InjectMocks TaskService service;
 @BeforeEach void setup(){MockitoAnnotations.openMocks(this);}
 @Test void shouldListAllTasksWhenNoFiltersAreProvided(){
  when(repository.findAll()).thenReturn(List.of());

  var result=service.findAll(null,null);

  assertTrue(result.isEmpty());
  verify(repository).findAll();
 }
 @Test void shouldFilterTasksByTitle(){
  Task task=new Task("Estudar Copilot","Laboratório",TaskStatus.PENDING,TaskPriority.HIGH);
  when(repository.findByTitleContainingIgnoreCase("copilot")).thenReturn(List.of(task));

  var result=service.findAll("copilot",null);

  assertEquals(1,result.size());
  assertEquals(task.getTitle(),result.get(0).title());
  assertEquals(task.getDescription(),result.get(0).description());
  assertEquals(task.getStatus(),result.get(0).status());
  assertEquals(task.getPriority(),result.get(0).priority());
  verify(repository).findByTitleContainingIgnoreCase("copilot");
 }
 @Test void shouldFilterTasksByStatus(){
  when(repository.findByStatus(TaskStatus.PENDING)).thenReturn(List.of());

  var result=service.findAll(null,TaskStatus.PENDING);

  assertTrue(result.isEmpty());
  verify(repository).findByStatus(TaskStatus.PENDING);
 }
 @Test void shouldFilterTasksByTitleAndStatus(){
  when(repository.findByTitleContainingIgnoreCaseAndStatus("copilot",TaskStatus.PENDING)).thenReturn(List.of());

  var result=service.findAll("copilot",TaskStatus.PENDING);

  assertTrue(result.isEmpty());
  verify(repository).findByTitleContainingIgnoreCaseAndStatus("copilot",TaskStatus.PENDING);
 }
 @Test void shouldTreatBlankTitleAsNoTitleFilter(){
  when(repository.findAll()).thenReturn(List.of());

  var result=service.findAll("   ",null);

  assertTrue(result.isEmpty());
  verify(repository).findAll();
  verify(repository,never()).findByTitleContainingIgnoreCase(anyString());
 }
 @Test void shouldCreateTaskWhenInputIsValid(){
  TaskRequest request=new TaskRequest("Estudar Copilot","Laboratório",TaskStatus.PENDING,TaskPriority.HIGH);
  Task task=new Task(request.title(),request.description(),request.status(),request.priority());
  when(repository.save(any(Task.class))).thenReturn(task);
  var result=service.create(request);
  ArgumentCaptor<Task> taskCaptor=ArgumentCaptor.forClass(Task.class);
  verify(repository).save(taskCaptor.capture());
  Task savedTask=taskCaptor.getValue();
  assertEquals(request.title(),savedTask.getTitle());
  assertEquals(request.status(),savedTask.getStatus());
  assertEquals(request.priority(),savedTask.getPriority());
  assertEquals("Estudar Copilot",result.title());
  assertEquals(TaskPriority.HIGH,result.priority());
 }
 @Test void shouldThrowWhenTaskDoesNotExist(){when(repository.findById(99L)).thenReturn(Optional.empty());assertThrows(TaskNotFoundException.class,()->service.findById(99L));}
 @Test void shouldDeleteExistingTask(){Task task=new Task("Tarefa válida","Descrição",TaskStatus.PENDING,TaskPriority.MEDIUM);when(repository.findById(1L)).thenReturn(Optional.of(task));service.delete(1L);verify(repository).delete(task);}
 @Test void shouldUpdateExistingTask(){Task task=new Task("Título antigo","Descrição",TaskStatus.PENDING,TaskPriority.LOW);when(repository.findById(1L)).thenReturn(Optional.of(task));var result=service.update(1L,new TaskRequest("Título novo","Nova descrição",TaskStatus.DONE,TaskPriority.HIGH));assertEquals(TaskStatus.DONE,result.status());assertEquals(TaskPriority.HIGH,result.priority());assertEquals("Título novo",result.title());}
}
