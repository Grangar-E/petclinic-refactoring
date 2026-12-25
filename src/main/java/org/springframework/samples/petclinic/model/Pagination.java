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

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

/** Page numbers in URLs start at one, while Spring Data starts at zero. */
public record Pagination(int currentPage, int totalPages, long totalItems) {

	private static final int PAGE_SIZE = 5;

	public Pagination(int requestedPage, Page<?> results) {
		this(requestedPage, results.getTotalPages(), results.getTotalElements());
	}

	public static PageRequest requestFor(int page) {
		return PageRequest.of(Math.max(page, 1) - 1, PAGE_SIZE);
	}

	public boolean isOutOfRange() {
		// Keep page one valid for an empty search result.
		return currentPage < 1 || currentPage > Math.max(totalPages, 1);
	}

}
