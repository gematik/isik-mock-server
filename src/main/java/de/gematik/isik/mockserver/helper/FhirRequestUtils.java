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

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.mock.web.MockHttpServletRequest;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

public final class FhirRequestUtils {

	private FhirRequestUtils() {}

	public static String getPathInfo(HttpServletRequest request) {
		String pathInfo = request.getPathInfo();
		if (pathInfo != null) {
			return pathInfo;
		}

		String path = request.getRequestURI();
		String contextPath = request.getContextPath();
		String servletPath = request.getServletPath();
		if (contextPath != null && !contextPath.isEmpty() && path.startsWith(contextPath)) {
			path = path.substring(contextPath.length());
		}
		if (servletPath != null && !servletPath.isEmpty() && path.startsWith(servletPath)) {
			path = path.substring(servletPath.length());
		}
		return path;
	}

	public static String readBody(HttpServletRequest request) throws IOException {
		if (request instanceof ReusableRequestWrapper reusableRequest) {
			return reusableRequest.getBody();
		}
		if (request instanceof MockHttpServletRequest mockRequest) {
			return new String(mockRequest.getContentAsByteArray(), StandardCharsets.UTF_8);
		}
		throw new IOException("FHIR request body is not buffered for interceptor processing");
	}
}
