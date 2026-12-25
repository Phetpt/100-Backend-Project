package com.pongpat.todoapi;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import com.pongpat.todoapi.todo.Todo;
import com.pongpat.todoapi.todo.TodoRepository;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
class TodoRepositoryTest {

  @Autowired
  private TodoRepository repository;

  @Test
  void createShouldSaveTodoWithDefaultValues() {
    // Arrange
    String title = "Learn Spring Boot";

    // Act
    Todo saved = repository.create(title, null);

    // Assert
    assertTrue(saved.id() > 0);
    assertEquals(title, saved.title());
    assertNull(saved.description());
    assertFalse(saved.completed());
    assertNotNull(saved.createdAt());
    assertNotNull(saved.updatedAt());

    assertEquals(
        saved,
        repository.findById(saved.id()).orElseThrow());
  }

  @Test
  void findAllShouldReturnEmptyListWhenNoTodosExist() {

    // Act
    List<Todo> todos = repository.findAll();

    // Assert
    assertTrue(todos.isEmpty());
  }

  @Test
  void findAllShouldOrderById() {

    // Arrange
    Todo first = repository.create("Zebra", null);
    Todo second = repository.create("Apple", null);
    Todo third = repository.create("Banana", null);

    // Act
    List<Todo> todos = repository.findAll();

    // Assert
    assertEquals(3, todos.size());
    assertEquals(List.of(first, second, third), todos);
  }

  @Test
  void findByIdShouldReturnTheRequestedTodo() {

    // Arrange
    repository.create("Other task", null);

    Todo saved = repository.create(
        "Learn Java",
        "Study Java Collections");

    // Act
    Todo found = repository.findById(saved.id())
        .orElseThrow();

    // Assert
    assertEquals(saved, found);
    assertEquals("Learn Java", found.title());
    assertEquals("Study Java Collections", found.description());
  }

  @Test
  void findByIdShouldReturnEmptyForMissingId() {

    // Act
    Optional<Todo> result = repository.findById(999L);

    // Assert
    assertTrue(result.isEmpty());
  }

  @Test
  void updateShouldChangeOnlyTheRequestedTodo() {

    // Arrange
    Todo other = repository.create("Keep me", null);

    Todo saved = repository.create(
        "Learn Java",
        "Study OOP");

    // Act
    Todo updated = repository.update(
        saved.id(),
        "Learn Advanced Java",
        null,
        true).orElseThrow();

    // Assert
    assertEquals(saved.id(), updated.id());
    assertEquals("Learn Advanced Java", updated.title());
    assertNull(updated.description());
    assertTrue(updated.completed());

    assertEquals(saved.createdAt(), updated.createdAt());

    assertEquals(
        updated,
        repository.findById(saved.id()).orElseThrow());

    assertEquals(
        other,
        repository.findById(other.id()).orElseThrow());
  }

  @Test
  void updateShouldReturnEmptyForMissingId() {

    // Act
    Optional<Todo> result = repository.update(
        999L,
        "Missing Todo",
        null,
        true);

    // Assert
    assertTrue(result.isEmpty());
  }

  @Test
  void deleteShouldRemoveOnlyTheRequestedTodoAndReturnFalseOnRetry() {

    // Arrange
    Todo other = repository.create("Keep me", null);
    Todo saved = repository.create("Delete me", null);

    // Act
    boolean deleted = repository.deleteById(saved.id());

    // Assert
    assertTrue(deleted);

    assertTrue(
        repository.findById(saved.id()).isEmpty());

    assertEquals(
        other,
        repository.findById(other.id()).orElseThrow());

    // Delete again
    assertFalse(repository.deleteById(saved.id()));
  }
}
