package com.pongpat.todoapi.todo;

import java.time.OffsetDateTime;

public record Todo(
  long id,
  String title,
  String description,
  boolean completed,
  OffsetDateTime createdAt,
  OffsetDateTime updatedAt
) {}
