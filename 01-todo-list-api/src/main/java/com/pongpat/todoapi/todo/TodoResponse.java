package com.pongpat.todoapi.todo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.OffsetDateTime;

public record TodoResponse(

        @Schema(description = "Server-generated ID.", example = "42") long id,

        @Schema(example = "Review API docs") String title,

        @Schema(types = { "string", "null" }, example = "Check the GET responses") String description,

        @Schema(example = "false") boolean completed,

        @Schema(example = "2026-12-24T10:00:00Z") OffsetDateTime createdAt,

        @Schema(example = "2026-12-24T10:00:00Z") OffsetDateTime updatedAt

) {

    public static TodoResponse from(Todo todo) {
        return new TodoResponse(
                todo.id(),
                todo.title(),
                todo.description(),
                todo.completed(),
                todo.createdAt(),
                todo.updatedAt());
    }
}