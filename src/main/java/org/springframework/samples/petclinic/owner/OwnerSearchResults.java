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

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.samples.petclinic.model.Pagination;

record OwnerSearchResults(String lastName, Pagination pagination, List<Owner> owners, long total) {

	static OwnerSearchResults find(OwnerRepository repository, String query, int page) {
		String lastName = query == null ? "" : query.strip();
		Page<Owner> results = repository.findByLastNameStartingWith(lastName, Pagination.requestFor(page));
		return new OwnerSearchResults(lastName, new Pagination(page, results), results.getContent(),
				results.getTotalElements());
	}

	boolean isEmpty() {
		return this.owners.isEmpty();
	}

	boolean hasSingleOwner() {
		return this.total == 1 && !isEmpty();
	}

	Integer singleOwnerId() {
		if (!hasSingleOwner()) {
			throw new IllegalStateException("Expected a single owner");
		}
		Owner owner = this.owners.get(0);
		return owner.getId();
	}

}
