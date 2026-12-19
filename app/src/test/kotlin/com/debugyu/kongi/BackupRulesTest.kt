/*
 * Copyright 2026 MinGyu
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.debugyu.kongi

import assertk.assertThat
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isNotEmpty
import org.junit.jupiter.api.Test
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/**
 * The backup rules exist twice, once for Android 11 and earlier and once for Android 12 and
 * later. A file added to one list but not the other is backed up on some devices only, so these
 * tests keep the lists identical.
 */
internal class BackupRulesTest {

    private val legacyRules = parse(File(RES_XML, "backup_rules.xml"))
    private val extractionRules = parse(File(RES_XML, "data_extraction_rules.xml"))

    @Test
    fun cloudBackup_includes_matchLegacyRules() {
        val cloud = extractionRules.section("cloud-backup")

        assertThat(cloud.rules("include")).isNotEmpty()
        assertThat(cloud.rules("include")).isEqualTo(legacyRules.rules("include"))
    }

    @Test
    fun deviceTransfer_includes_matchCloudBackup() {
        val cloud = extractionRules.section("cloud-backup")
        val transfer = extractionRules.section("device-transfer")

        assertThat(transfer.rules("include")).isEqualTo(cloud.rules("include"))
    }

    @Test
    fun allRules_useIncludeListOnly_haveNoExcludes() {
        assertThat(legacyRules.rules("exclude")).isEmpty()
        assertThat(extractionRules.section("cloud-backup").rules("exclude")).isEmpty()
        assertThat(extractionRules.section("device-transfer").rules("exclude")).isEmpty()
    }

    private fun parse(file: File): Element = DocumentBuilderFactory.newInstance()
        .newDocumentBuilder()
        .parse(file)
        .documentElement

    private fun Element.section(name: String): Element =
        getElementsByTagName(name).item(0) as Element

    /** Returns each rule as "domain:path", so the two files compare as plain sets. */
    private fun Element.rules(tag: String): Set<String> {
        val nodes = getElementsByTagName(tag)
        return (0 until nodes.length)
            .map { nodes.item(it) as Element }
            .map { "${it.getAttribute("domain")}:${it.getAttribute("path")}" }
            .toSet()
    }

    private companion object {
        /** Unit tests run with the module directory as the working directory. */
        const val RES_XML = "src/main/res/xml"
    }
}
