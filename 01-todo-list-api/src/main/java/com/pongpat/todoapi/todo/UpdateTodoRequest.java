package com.pongpat.todoapi.todo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateTodoRequest(

    @Schema(
        description = "A non-blank task title.",
        example = "Review API docs",
        pattern = "\\S"
    )
    @NotBlank
    @Size(max = 200)
    String title,

    @Schema(
        description = "Omit or send null to clear the description.",
        types = {"string", "null"},
        example = "Check the GET responses"
    )
    @Size(max = 2000)
    String description,

    @Schema(
        description = "Whether the task is complete.",
        example = "true"
    )
    @NotNull
    Boolean completed

) {}