package com.pongpat.todoapi.todo;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class TodoRepository {

	private static final String COLUMNS = "id, title, description, completed, created_at, updated_at";
	private final JdbcClient jdbcClient;

	public TodoRepository(JdbcClient jdbcClient) {
		this.jdbcClient = jdbcClient;
	}

	public List<Todo> findAll() {
		return jdbcClient.sql("SELECT " + COLUMNS + " FROM todos ORDER BY id ASC")
				.query(Todo.class)
				.list();
	}

	public Optional<Todo> findById(long id) {
		return jdbcClient.sql("SELECT " + COLUMNS + " FROM todos WHERE id = :id")
				.param("id", id)
				.query(Todo.class)
				.optional();
	}

	public Todo create(String title, String description) {
		return jdbcClient.sql("""
					INSERT INTO todos(title, description)
					VALUES(:title, :description)
					RETURNING
				""" + COLUMNS)
				.param("title", title)
				.param("description", description)
				.query(Todo.class)
				.single();
	}

	public Optional<Todo> update(
			long id,
			String title,
			String description,
			boolean completed) {
		return jdbcClient.sql("""
					UPDATE todos
					SET
						title = :title,
						description = :description,
				              completed = :completed,
				              updated_at = CURRENT_TIMESTAMP
					WHERE id = :id
					RETURNING
				""" + COLUMNS)
				.param("id", id)
				.param("title", title)
				.param("description", description)
				.param("completed", completed)
				.query(Todo.class)
				.optional();
	}

	public boolean deleteById(long id) {
		return jdbcClient.sql("DELETE FROM todos WHERE id = :id")
				.param("id", id)
				.update() == 1;

	}

	public List<Todo> findAfter(long after, int limit) {
    return jdbcClient.sql(
            "SELECT " + COLUMNS
            + " FROM todos WHERE id > :after"
            + " ORDER BY id ASC LIMIT :limit"
        )
        .param("after", after)
        .param("limit", limit)
        .query(Todo.class)
        .list();
}
}
