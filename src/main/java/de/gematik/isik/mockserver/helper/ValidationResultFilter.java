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

import ca.uhn.fhir.validation.SingleValidationMessage;
import de.gematik.refv.commons.validation.ValidationResult;
import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;

@UtilityClass
@Slf4j
public class ValidationResultFilter {

	// The ISiK plugin omits this standard terminology; only the format code used by the document
	// profile is exempted.
	static final String IHE_FORMATCODE_SYSTEM = "http://ihe.net/fhir/ihe.formatcode.fhir/CodeSystem/formatcode";
	static final String IHE_FORMATCODE_MIME_TYPE_SUFFICIENT = "urn:ihe:iti:xds:2017:mimeTypeSufficient";

	public ValidationResult filter(ValidationResult result) {
		log.info("Filtering validation result...");
		final var filteredList = result.getValidationMessages().stream()
				.filter(message -> !isUnavailableIheFormatCode(message))
				.filter(message -> !"Extension_EXT_Version_Invalid".equals(message.getMessageId()))
				.filter(message -> !message.getMessage()
						.contains("http://hl7.org/fhir/5.0/StructureDefinition/extension-Appointment.replaces"))
				.toList();
		return new ValidationResult(filteredList);
	}

	boolean isUnavailableIheFormatCode(SingleValidationMessage message) {
		return "UNKNOWN_CODESYSTEM".equals(message.getMessageId())
				&& message.getMessage().contains(IHE_FORMATCODE_SYSTEM)
				&& message.getMessage().contains(IHE_FORMATCODE_MIME_TYPE_SUFFICIENT);
	}
}
