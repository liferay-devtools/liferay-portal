/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.source.formatter.check;

import com.liferay.petra.string.StringBundler;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author Alan Huang
 */
public class YMLRESTCreatorSchemaCheck extends BaseFileCheck {

	@Override
	protected String doProcess(
		String fileName, String absolutePath, String content) {

		if (absolutePath.endsWith(_HEADLESS_DELIVERY_REST_OPENAPI_YAML)) {
			return content;
		}

		Matcher matcher = _restOpenAPIFileNamePattern.matcher(fileName);

		if (!matcher.find()) {
			return content;
		}

		for (String allowedFileName :
				getAttributeValues(_ALLOWED_FILE_NAMES_KEY, absolutePath)) {

			if (absolutePath.endsWith(allowedFileName)) {
				return content;
			}
		}

		matcher = _creatorSchemaPattern.matcher(content);

		if (matcher.find()) {
			addMessage(
				fileName,
				"Use \"$ref\" to the \"Creator\" schema of headless-delivery " +
					"instead of declaring a local copy, see LPD-120191",
				getLineNumber(content, matcher.start()));
		}

		matcher = _creatorReferencePattern.matcher(content);

		while (matcher.find()) {
			String path = matcher.group(1);

			if (path.isEmpty() ||
				path.endsWith(_HEADLESS_DELIVERY_REST_OPENAPI_YAML)) {

				continue;
			}

			addMessage(
				fileName,
				StringBundler.concat(
					"Use \"$ref\" to the \"Creator\" schema of ",
					"headless-delivery instead of \"", path,
					"\", see LPD-120191"),
				getLineNumber(content, matcher.start()));
		}

		return content;
	}

	private static final String _ALLOWED_FILE_NAMES_KEY = "allowedFileNames";

	private static final String _HEADLESS_DELIVERY_REST_OPENAPI_YAML =
		"/headless-delivery-impl/rest-openapi.yaml";

	private static final Pattern _creatorReferencePattern = Pattern.compile(
		"\\$ref: *\"?([^\"#\\s]*)#(?:/components/schemas/)?Creator\"?$",
		Pattern.MULTILINE);
	private static final Pattern _creatorSchemaPattern = Pattern.compile(
		"^ {8}Creator:$", Pattern.MULTILINE);
	private static final Pattern _restOpenAPIFileNamePattern = Pattern.compile(
		"/rest-openapi[^/]*\\.yaml$");

}