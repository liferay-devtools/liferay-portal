/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.source.formatter.processor;

import org.junit.Test;

/**
 * @author Alan Huang
 */
public class YMLSourceProcessorTest extends BaseSourceProcessorTestCase {

	@Test
	public void testBooleanValues() throws Exception {
		test("BooleanValues.testyaml");
	}

	@Test
	public void testFormatDescriptions() throws Exception {
		test("FormatDescriptions.testyaml");
	}

	@Test
	public void testFormatFlowSequences() throws Exception {
		test("FormatFlowSequences.testyaml");
	}

	@Test
	public void testFormatIndentations() throws Exception {
		test("FormatIndentation1.testyaml");
		test("FormatIndentation2.testyaml");
		test("FormatIndentation3.testyaml");
		test("FormatIndentation4.testyaml");
	}

	@Test
	public void testFormatQuotes() throws Exception {
		test("FormatQuotes.testyaml");
	}

	@Test
	public void testFormatReviewComments() throws Exception {
		test("FormatReviewComments.testyaml");
	}

	@Test
	public void testIncorrectTemplateDirectiveIndentation() throws Exception {
		test(
			SourceProcessorTestParameters.create(
				"IncorrectTemplateDirectiveIndentation.testyaml"
			).addExpectedMessage(
				"Template directive should be aligned with the content it " +
					"wraps",
				3
			).addExpectedMessage(
				"Template directive should be aligned with the content it " +
					"wraps",
				9
			).addExpectedMessage(
				"Template directive should be aligned with the content it " +
					"wraps",
				21
			).addExpectedMessage(
				"Template directive should be aligned with its opening " +
					"directive",
				27
			).addExpectedMessage(
				"Template directive should be aligned with its opening " +
					"directive",
				29
			));
	}

	@Test
	public void testIncorrectWhitespace() throws Exception {
		test("IncorrectWhitespace.testyaml");
	}

	@Test
	public void testNullValues() throws Exception {
		test("NullValues.testyaml");
	}

	@Test
	public void testRESTCreatorSchema() throws Exception {
		test(
			"restcreatorschema/headless-delivery/headless-delivery-impl" +
				"/rest-openapi.testyaml");
		test(
			SourceProcessorTestParameters.create(
				"restcreatorschema/headless-foo-impl/rest-openapi.testyaml"
			).addExpectedMessage(
				"Use \"$ref\" to the \"Creator\" schema of headless-delivery " +
					"instead of \"../../headless-admin-user/headless-admin-" +
						"user-impl/rest-openapi.yaml\", see LPD-120191",
				6
			).addExpectedMessage(
				"Use \"$ref\" to the \"Creator\" schema of headless-delivery " +
					"instead of declaring a local copy, see LPD-120191",
				12
			).addExpectedMessage(
				"Use \"$ref\" to the \"Creator\" schema of headless-delivery " +
					"instead of \"../../headless-admin-user/headless-admin-" +
						"user-impl/rest-openapi.yaml\", see LPD-120191",
				30
			));
		test(
			SourceProcessorTestParameters.create(
				"restcreatorschema/headless-foo-impl/rest-openapi-v2.0.testyaml"
			).addExpectedMessage(
				"Use \"$ref\" to the \"Creator\" schema of headless-delivery " +
					"instead of \"../../headless-admin-user/headless-admin-" +
						"user-impl/rest-openapi.yaml\", see LPD-120191",
				8
			).addExpectedMessage(
				"Use \"$ref\" to the \"Creator\" schema of headless-delivery " +
					"instead of declaring a local copy, see LPD-120191",
				11
			));
	}

	@Test
	public void testSortDefinitions() throws Exception {
		test("SortDefinitions.testyaml");
	}

	@Test
	public void testSortDefinitionsOnHelmYaml() throws Exception {
		test("SortDefinitionsOnHelmYaml.testyaml");
	}

	@Test
	public void testSortFeatureFlags() throws Exception {
		test("SortFeatureFlags.testyaml");
	}

	@Test
	public void testSortInPaths() throws Exception {
		test("SortInPaths.testyaml");
	}

	@Test
	public void testSortMountPaths() throws Exception {
		test("SortMountPaths.testyaml");
	}

	@Test
	public void testSortParameters() throws Exception {
		test("SortParameters.testyaml");
	}

}