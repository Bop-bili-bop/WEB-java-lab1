package com.example.spacecatsmarket.domain;

import jakarta.persistence.*;
import java.util.Objects;

@Entity
public class Category {

	protected Category() {}

	@Id
	private String id;
	private String name;
	private String description;

	public Category(String id, String name, String description) {
		this.id = Objects.requireNonNull(id, "id must not be null");
		this.name = Objects.requireNonNull(name, "name must not be null");
		this.description = Objects.requireNonNull(description, "description must not be null");
	}

	public String getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public String getDescription() {
		return description;
	}
}
