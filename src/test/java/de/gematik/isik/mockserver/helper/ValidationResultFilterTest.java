package de.gematik.isik.mockserver.helper;

/*-
 * #%L
 * isik-mock-server
 * %%
 * Copyright (C) 2025 - 2026 gematik GmbH
 * %%
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 * *******
 *
 * For additional notes and disclaimer from gematik and in case of changes
 * by gematik, find details in the "Readme" file.
 * #L%
 */

import ca.uhn.fhir.validation.ResultSeverityEnum;
import ca.uhn.fhir.validation.SingleValidationMessage;
import de.gematik.refv.commons.validation.ValidationResult;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ValidationResultFilterTest {

	@Test
	void filtersKnownIheFormatCodeSystemButKeepsOtherUnknownSystems() {
		var formatCodeIssue = new SingleValidationMessage();
		formatCodeIssue.setMessageId("UNKNOWN_CODESYSTEM");
		formatCodeIssue.setSeverity(ResultSeverityEnum.ERROR);
		formatCodeIssue.setMessage("""
				CodeSystem is unknown and can't be validated: %s for '%s#%s'
				""".formatted(
				ValidationResultFilter.IHE_FORMATCODE_SYSTEM,
				ValidationResultFilter.IHE_FORMATCODE_SYSTEM,
				ValidationResultFilter.IHE_FORMATCODE_MIME_TYPE_SUFFICIENT).strip());

		var otherUnknownSystemIssue = new SingleValidationMessage();
		otherUnknownSystemIssue.setMessageId("UNKNOWN_CODESYSTEM");
		otherUnknownSystemIssue.setSeverity(ResultSeverityEnum.ERROR);
		otherUnknownSystemIssue.setMessage("CodeSystem is unknown: http://example.org/codes#unknown");

		var filtered = ValidationResultFilter.filter(
				new ValidationResult(List.of(formatCodeIssue, otherUnknownSystemIssue)));

		assertThat(filtered.getValidationMessages()).containsExactly(otherUnknownSystemIssue);
	}
}
