/*
 * Copyright 2012-2025 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.springframework.samples.petclinic.model;

import jakarta.persistence.Access;
import jakarta.persistence.AccessType;
import jakarta.persistence.Column;
import jakarta.persistence.Transient;
import jakarta.persistence.MappedSuperclass;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Simple JavaBean domain object representing an person.
 *
 * @author Ken Krebs
 */
@MappedSuperclass
public class Person extends BaseEntity {

	@Transient
	private PersonName name = new PersonName(null, null);

	public String fullName() {
		return this.name.displayName();
	}

	@Access(AccessType.PROPERTY)
	@Column(length = 30)
	@Size(max = 30)
	@NotBlank
	public String getFirstName() {
		return this.name.firstName();
	}

	public void setFirstName(String firstName) {
		this.name = new PersonName(firstName, getLastName());
	}

	@Access(AccessType.PROPERTY)
	@Column(length = 30)
	@Size(max = 30)
	@NotBlank
	public String getLastName() {
		return this.name.lastName();
	}

	public void setLastName(String lastName) {
		this.name = new PersonName(getFirstName(), lastName);
	}

}
