/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.source.formatter.check;

import com.liferay.petra.string.CharPool;
import com.liferay.petra.string.StringBundler;
import com.liferay.portal.kernel.util.StringUtil;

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

		String[] lines = content.split("\n");

		for (int i = 0; i < lines.length; i++) {
			String trimmedLine = StringUtil.trim(lines[i]);

			if (trimmedLine.equals("Creator:")) {
				addMessage(
					fileName,
					"Use \"$ref\" to the \"Creator\" schema of " +
						"headless-delivery instead of declaring a local " +
							"copy, see LPD-120191",
					i + 1);

				continue;
			}

			if (!trimmedLine.startsWith("$ref:")) {
				continue;
			}

			String value = StringUtil.unquote(
				StringUtil.trim(trimmedLine.substring(5)));

			int index = value.indexOf(CharPool.POUND);

			if (index <= 0) {
				continue;
			}

			String name = value.substring(index + 1);
			String path = value.substring(0, index);

			if ((!name.equals("Creator") &&
				 !name.equals("/components/schemas/Creator")) ||
				path.endsWith(_HEADLESS_DELIVERY_REST_OPENAPI_YAML)) {

				continue;
			}

			addMessage(
				fileName,
				StringBundler.concat(
					"Use \"$ref\" to the \"Creator\" schema of ",
					"headless-delivery instead of \"", path,
					"\", see LPD-120191"),
				i + 1);
		}

		return content;
	}

	private static final String _ALLOWED_FILE_NAMES_KEY = "allowedFileNames";

	private static final String _HEADLESS_DELIVERY_REST_OPENAPI_YAML =
		"/headless-delivery/headless-delivery-impl/rest-openapi.yaml";

	private static final Pattern _restOpenAPIFileNamePattern = Pattern.compile(
		"/rest-openapi[^/]*\\.yaml$");

}