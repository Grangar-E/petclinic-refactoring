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

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

class PetBirthDateTests {

	@ParameterizedTest(name = "{0}, смещение в днях {1}, ошибка {2}")
	@CsvSource({ "create,-1,ok", "create,0,ok", "create,1,typeMismatch.birthDate", "create,,required", "edit,-1,ok",
			"edit,0,ok", "edit,1,typeMismatch.birthDate", "edit,,required" })
	void checksBirthDateBeforeSaving(String action, Integer offset, String expected) {
		OwnerRepository owners = mock(OwnerRepository.class);
		PetController controller = new PetController(owners, mock(PetTypeRepository.class));
		Owner owner = new Owner();
		Pet pet = new Pet();
		pet.setName("Fox");
		pet.setType(new PetType());
		if (offset != null) {
			pet.setBirthDate(LocalDate.now().plusDays(offset));
		}
		boolean edit = action.equals("edit");
		if (edit) {
			owner.addPet(pet);
			pet.setId(7);
		}
		var errors = new BeanPropertyBindingResult(pet, "pet");
		new PetValidator().validate(pet, errors);
		var flash = new RedirectAttributesModelMap();

		String view = edit ? controller.processUpdateForm(owner, pet, errors, flash)
				: controller.processCreationForm(owner, pet, errors, flash);

		boolean valid = expected.equals("ok");
		verify(owners, times(valid ? 1 : 0)).saveAndFlush(owner);
		assertThat(errors.getErrorCount()).isEqualTo(valid ? 0 : 1);
		if (valid) {
			assertThat(view).isEqualTo("redirect:/owners/{ownerId}");
		}
		else {
			assertThat(view).isEqualTo("pets/createOrUpdatePetForm");
			assertThat(errors.getFieldError("birthDate").getCode()).isEqualTo(expected);
		}
	}

}
