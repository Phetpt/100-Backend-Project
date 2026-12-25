package com.pongpat.todoapi.todo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateTodoRequest(

    @Schema(
        description = "A non-blank task title.",
        example = "Review API docs",
        pattern = "\\S"
    )
    @NotBlank
    @Size(max = 200)
    String title,

    @Schema(
        description = "Optional details.",
        types = {"string", "null"},
        example = "Check the GET responses"
    )
    @Size(max = 2000)
    String description

) {}