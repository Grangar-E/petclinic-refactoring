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
package org.springframework.samples.petclinic.owner;

import java.time.LocalDate;
import java.util.Objects;

import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;

final class PetFormValidation {

	private final Owner owner;

	private final Pet pet;

	private final BindingResult result;

	PetFormValidation(Owner owner, Pet pet, BindingResult result) {
		this.owner = owner;
		this.pet = pet;
		this.result = result;
	}

	void validateCreation() {
		if (isNameTakenOnCreation()) {
			rejectDuplicateName(this.result);
		}
		validateBirthDate();
	}

	void validateUpdate() {
		if (isNameTakenByAnotherPet()) {
			rejectDuplicateName(this.result);
		}
		validateBirthDate();
	}

	private void validateBirthDate() {
		LocalDate birthDate = this.pet.getBirthDate();
		if (birthDate != null && birthDate.isAfter(LocalDate.now())) {
			this.result.rejectValue("birthDate", "typeMismatch.birthDate");
		}
	}

	private boolean isNameTakenOnCreation() {
		String name = this.pet.getName();
		return StringUtils.hasText(name) && this.pet.isNew() && this.owner.getPet(name, true) != null;
	}

	private boolean isNameTakenByAnotherPet() {
		String name = this.pet.getName();
		if (!StringUtils.hasText(name)) {
			return false;
		}
		Pet existingPet = this.owner.getPet(name, false);
		return existingPet != null && !Objects.equals(existingPet.getId(), this.pet.getId());
	}

	static void rejectDuplicateName(BindingResult result) {
		result.rejectValue("name", "duplicate", "already exists");
	}

}
