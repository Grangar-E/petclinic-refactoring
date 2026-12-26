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

final class OwnerRoutes {

	private static final String OWNER_ID = "{ownerId}";

	static final String DETAILS = "/owners/" + OWNER_ID;

	static final String EDIT = DETAILS + "/edit";

	static final String NEW_VISIT = DETAILS + "/pets/{petId}/visits/new";

	static final String REDIRECT_TO_DETAILS = "redirect:" + DETAILS;

	static final String REDIRECT_TO_EDIT = "redirect:" + EDIT;

	private OwnerRoutes() {
	}

	static String redirectToOwner(Integer ownerId) {
		return REDIRECT_TO_DETAILS.replace(OWNER_ID, String.valueOf(ownerId));
	}

}
