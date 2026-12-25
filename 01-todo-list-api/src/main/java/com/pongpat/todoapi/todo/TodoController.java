package com.pongpat.todoapi.todo;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.PositiveOrZero;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PutMapping;

@Tag(name = "Todos", description = "Manage tasks and track their completion.")
@RestController
@RequestMapping("/api/todos")
public class TodoController {

  private final TodoRepository repository;

  public TodoController(TodoRepository repository) {
    this.repository = repository;
  }

  @Operation(operationId = "createTodo", summary = "Create a todo", description = "Creates an incomplete todo and returns its URL in the Location header.")
  @ApiResponse(responseCode = "201", description = "Todo created", headers = @Header(name = "Location", description = "Path to the created todo", schema = @Schema(type = "string", example = "/api/todos/42")), content = @Content(mediaType = "application/json", schema = @Schema(implementation = TodoResponse.class)))
  @PostMapping
  public ResponseEntity<TodoResponse> create(@Valid @RequestBody CreateTodoRequest request) {
    Todo saved = repository.create(
        request.title().strip(),
        request.description());

    URI location = URI.create("/api/todos/" + saved.id());

    return ResponseEntity.created(location).body(TodoResponse.from(saved));
  }

  @Operation(operationId = "getTodoById", summary = "Get a todo by ID", description = "Returns the todo with the specified ID.")
  @ApiResponse(responseCode = "200", description = "Todo found", content = @Content(mediaType = "application/json", schema = @Schema(implementation = TodoResponse.class)))
  @GetMapping("/{id}")
  public ResponseEntity<TodoResponse> findById(
      @PathVariable long id) {

    Todo todo = repository.findById(id)
        .orElseThrow(() -> new TodoNotFoundException(id));

    return ResponseEntity.ok(TodoResponse.from(todo));
  }

  @Operation(operationId = "listTodos", summary = "List todos", description = "Returns todos in ascending ID order. Follow the Link header for the next page.")
  @ApiResponse(
    responseCode = "200",
    description = "Page of todos",
    headers = @Header(
        name = "Link",
        description = "Next page URL. Omitted on the last page.",
        schema = @Schema(
            type = "string",
            example = "</api/todos?after=2&limit=2>; rel=\"next\""
        )
    ),
    content = @Content(
        mediaType = "application/json",
        array = @ArraySchema(
            schema = @Schema(implementation = TodoResponse.class)
        )
    )
)
  @GetMapping
  public ResponseEntity<List<TodoResponse>> getTodos(
      @Parameter(description = "Return todos with IDs greater than this value. Use 0 for the first page.", example = "0") @RequestParam(defaultValue = "0") @PositiveOrZero long after,

      @Parameter(description = "Maximum number of todos per page.", example = "2") @RequestParam(defaultValue = "20") @Min(1) @Max(100) int limit) {
    // Fetch one extra row to determine whether another page exists.
    List<Todo> rows = repository.findAfter(after, limit + 1);

    List<TodoResponse> page = rows.stream()
        .limit(limit)
        .map(TodoResponse::from)
        .toList();

    if (rows.size() <= limit) {
      return ResponseEntity.ok(page);
    }

    long lastId = page.getLast().id();

    String next = "</api/todos?after=%d&limit=%d>; rel=\"next\""
        .formatted(lastId, limit);

    return ResponseEntity.ok()
        .header("Link", next)
        .body(page);
  }

  @Operation(operationId = "updateTodo", summary = "Replace a todo", description = "Replaces the title, description and completion status. Omitting description clears it.")
  @ApiResponse(responseCode = "200", description = "Todo updated", content = @Content(mediaType = "application/json", schema = @Schema(implementation = TodoResponse.class)))
  @PutMapping("/{id}")
  public ResponseEntity<TodoResponse> updateTodo(@PathVariable long id, @Valid @RequestBody UpdateTodoRequest request) {
    var updated = repository.update(id,
        request.title().strip(),
        request.description(),
        request.completed());

    Todo todo = updated.orElseThrow(() -> new TodoNotFoundException(id));
    return ResponseEntity.ok(TodoResponse.from(todo));
  }

  @Operation(operationId = "deleteTodo", summary = "Delete a todo", description = "Deletes the specified todo and returns no response body.")
  @ApiResponse(responseCode = "204", description = "Todo deleted", content = @Content)
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteTodo(@PathVariable long id) {
    if (!repository.deleteById(id)) {
      throw new TodoNotFoundException(id);
    }
    return ResponseEntity.noContent().build();
  }

}
