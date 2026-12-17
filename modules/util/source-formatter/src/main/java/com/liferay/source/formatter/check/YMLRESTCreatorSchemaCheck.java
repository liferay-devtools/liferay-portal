/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.source.formatter.check;

import com.liferay.petra.string.CharPool;
import com.liferay.petra.string.StringBundler;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.source.formatter.check.util.SourceUtil;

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

		String shortFileName = SourceUtil.getShortFileName(fileName);

		if (!shortFileName.startsWith("rest-openapi") ||
			!shortFileName.endsWith(".yaml")) {

			return content;
		}

		for (String allowedFileName :
				getAttributeValues(_ALLOWED_FILE_NAMES_KEY, absolutePath)) {

			if (absolutePath.endsWith(allowedFileName)) {
				return content;
			}
		}

		int lineNumber = 0;

		for (String line : content.split("\n")) {
			lineNumber++;

			String trimmedLine = StringUtil.trim(line);

			if (trimmedLine.equals("Creator:")) {
				addMessage(
					fileName,
					"Use \"$ref\" to the \"Creator\" schema of " +
						"headless-delivery instead of declaring a local " +
							"copy, see LPD-120191",
					lineNumber);

				continue;
			}

			if (!trimmedLine.startsWith("$ref:")) {
				continue;
			}

			String value = StringUtil.unquote(
				StringUtil.trim(trimmedLine.substring(5)));

			int index = value.indexOf(CharPool.POUND);

			if (index < 0) {
				continue;
			}

			String name = value.substring(index + 1);

			if (!name.equals("Creator") &&
				!name.equals("/components/schemas/Creator")) {

				continue;
			}

			if (index == 0) {
				addMessage(
					fileName,
					"Use \"$ref\" to the \"Creator\" schema of " +
						"headless-delivery instead of the local copy, see " +
							"LPD-120191",
					lineNumber);

				continue;
			}

			String path = value.substring(0, index);

			if (path.endsWith(_HEADLESS_DELIVERY_REST_OPENAPI_YAML)) {
				continue;
			}

			addMessage(
				fileName,
				StringBundler.concat(
					"Use \"$ref\" to the \"Creator\" schema of ",
					"headless-delivery instead of \"", path,
					"\", see LPD-120191"),
				lineNumber);
		}

		return content;
	}

	private static final String _ALLOWED_FILE_NAMES_KEY = "allowedFileNames";

	private static final String _HEADLESS_DELIVERY_REST_OPENAPI_YAML =
		"/headless-delivery/headless-delivery-impl/rest-openapi.yaml";

}