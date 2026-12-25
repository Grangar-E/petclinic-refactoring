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

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.same;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

class PetUpdateDetailsTests {

	private final OwnerRepository owners = mock(OwnerRepository.class);

	private final PetController controller = new PetController(this.owners, mock(PetTypeRepository.class));

	private final Owner owner = new Owner();

	private final Pet stored = pet(7, "Fox", 2018);

	private final Pet form = pet(7, "Luna", 2020);

	private final BeanPropertyBindingResult errors = new BeanPropertyBindingResult(this.form, "pet");

	private final RedirectAttributesModelMap flash = new RedirectAttributesModelMap();

	@BeforeEach
	void registerPet() {
		this.owner.addPet(this.stored);
	}

	@Test
	void copiesNameBirthDateAndTypeToStoredPet() {
		submitSuccessfully();
		assertThat(this.stored.getName()).isEqualTo("Luna");
		assertThat(this.stored.getBirthDate()).isEqualTo(LocalDate.of(2020, 1, 1));
		assertThat(this.stored.getType()).isSameAs(this.form.getType());
	}

	@Test
	void acceptsOwnNameWhileUpdatingOtherFields() {
		this.form.setName("Fox");
		submitSuccessfully();
		assertThat(this.stored.getBirthDate()).isEqualTo(LocalDate.of(2020, 1, 1));
		assertThat(this.stored.getType()).isSameAs(this.form.getType());
	}

	@Test
	void preservesIdentityAndVisitHistory() {
		Visit visit = new Visit();
		this.stored.addVisit(visit);
		this.form.addVisit(new Visit());
		submitSuccessfully();
		assertThat(this.owner.getPets()).containsExactly(this.stored);
		assertThat(this.owner.getPet(7)).isSameAs(this.stored);
		assertThat(this.stored.getVisits()).containsExactly(visit);
		assertThat(this.stored.getName()).isEqualTo("Luna");
	}

	@Test
	void editsOnlyThePetMatchingTheSubmittedId() {
		Pet second = pet(8, "Max", 2019);
		this.owner.addPet(second);
		this.form.setId(8);
		submitSuccessfully();
		assertThat(second.getName()).isEqualTo("Luna");
		assertThat(this.stored.getName()).isEqualTo("Fox");
		assertThat(this.stored.getBirthDate()).isEqualTo(LocalDate.of(2018, 1, 1));
		assertThat(this.owner.getPets()).hasSize(2);
	}

	@Test
	void addsSubmittedPetWhenIdIsAbsentFromCollection() {
		this.form.setId(9);
		submitSuccessfully();
		assertThat(this.owner.getPets()).containsExactly(this.stored, this.form);
		assertThat(this.owner.getPet(9)).isSameAs(this.form);
	}

	@Test
	void rejectsMissingIdBeforeSaving() {
		this.form.setId(null);
		assertThatThrownBy(this::submit).isInstanceOf(IllegalStateException.class).hasMessageContaining("pet.getId()");
		verifyNoInteractions(this.owners);
		assertThat(this.owner.getPets()).containsExactly(this.stored);
	}

	@Test
	void rejectsAnotherPetsNameIgnoringCaseBeforeCopyingFields() {
		this.owner.addPet(pet(8, "LUNA", 2019));
		PetType originalType = this.stored.getType();
		assertDuplicateName();
		verifyNoInteractions(this.owners);
		assertThat(this.stored.getName()).isEqualTo("Fox");
		assertThat(this.stored.getBirthDate()).isEqualTo(LocalDate.of(2018, 1, 1));
		assertThat(this.stored.getType()).isSameAs(originalType);
	}

	@Test
	void reportsDuplicateNameWithoutRetryWhenRepositoryRejectsSave() {
		when(this.owners.saveAndFlush(this.owner))
			.thenThrow(new DataIntegrityViolationException("unique_owner_pet_name"));
		assertDuplicateName();
		verifySingleSaveAttempt();
	}

	private void assertDuplicateName() {
		assertThat(submit()).isEqualTo("pets/createOrUpdatePetForm");
		assertThat(this.errors.getFieldError("name").getCode()).isEqualTo("duplicate");
		assertThat(this.flash.getFlashAttributes()).doesNotContainKey("message");
	}

	private void submitSuccessfully() {
		assertThat(submit()).isEqualTo("redirect:/owners/{ownerId}");
		assertThat(this.errors.hasErrors()).isFalse();
		verifySingleSaveAttempt();
	}

	private void verifySingleSaveAttempt() {
		verify(this.owners, times(1)).saveAndFlush(same(this.owner));
		verifyNoMoreInteractions(this.owners);
	}

	private String submit() {
		return this.controller.processUpdateForm(this.owner, this.form, this.errors, this.flash);
	}

	private static Pet pet(int id, String name, int year) {
		Pet pet = new Pet();
		pet.setId(id);
		pet.setName(name);
		pet.setBirthDate(LocalDate.of(year, 1, 1));
		pet.setType(new PetType());
		return pet;
	}

}
