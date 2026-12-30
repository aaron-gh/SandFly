/*
 * Copyright 2026 SandFly contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not
 * use this file except in compliance with the License. You may obtain a copy of
 * the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
 * WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the
 * License for the specific language governing permissions and limitations under
 * the License.
 */

package io.github.aaron_gh.sandfly.screenreader.nvdaremote

import io.github.aaron_gh.sandfly.screenreader.nvdaremote.NvdaProtocol.Role
import io.github.aaron_gh.sandfly.screenreader.nvdaremote.NvdaRemotePrefs.Connection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class NvdaRemoteLinkTest {

  @Test
  fun linksOfNvdaAreRead() {
    assertEquals(
      Connection("nvdaremote.com", 6837, "abc123", Role.CONTROLLED),
      NvdaRemoteLink.parse("nvdaremote://nvdaremote.com:6837?key=abc123&mode=follower"),
    )
    assertEquals(
      Connection("nvdaremote.com", 6837, "abc123", Role.CONTROLS),
      NvdaRemoteLink.parse("nvdaremote://nvdaremote.com/?key=abc123&mode=master"),
    )
    assertEquals(
      Connection("relay.example", 6837, "a b/c", Role.CONTROLLED),
      NvdaRemoteLink.parse("NVDARemote://relay.example?mode=SLAVE&key=a+b%2Fc"),
    )
    assertEquals(
      Connection("::1", 7000, "k", Role.CONTROLS),
      NvdaRemoteLink.parse("nvdaremote://[::1]:7000?key=k&mode=leader&insecure=1"),
    )
    assertEquals(
      Connection("h", 1, "ключ", Role.CONTROLS),
      NvdaRemoteLink.parse("nvdaremote://h:1?key=%D0%BA%D0%BB%D1%8E%D1%87&mode=leader"),
    )
  }

  @Test
  fun badLinksAreRefused() {
    val bad =
      listOf(
        "http://nvdaremote.com?key=k&mode=leader",
        "nvdaremote://nvdaremote.com",
        "nvdaremote://nvdaremote.com?mode=leader",
        "nvdaremote://nvdaremote.com?key=&mode=leader",
        "nvdaremote://nvdaremote.com?key=k",
        "nvdaremote://nvdaremote.com?key=k&mode=boss",
        "nvdaremote://nvdaremote.com?key=k&key=j&mode=leader",
        "nvdaremote://nvdaremote.com?key=k&mode=leader#x",
        "nvdaremote://user@nvdaremote.com?key=k&mode=leader",
        "nvdaremote://nvdaremote.com/path?key=k&mode=leader",
        "nvdaremote://nvdaremote.com:0?key=k&mode=leader",
        "nvdaremote://nvdaremote.com:70000?key=k&mode=leader",
        "nvdaremote://nvdaremote.com:+80?key=k&mode=leader",
        "nvdaremote://nvdaremote.com:?key=k&mode=leader",
        "nvdaremote://::1?key=k&mode=leader",
        "nvdaremote://[nvdaremote.com]?key=k&mode=leader",
        "nvdaremote://bad_host?key=k&mode=leader",
        "nvdaremote://?key=k&mode=leader",
        "nvdaremote://h?key=%ZZ&mode=leader",
        "nvdaremote://h?key=%4&mode=leader",
        "nvdaremote://h?key=%C3&mode=leader",
        "nvdaremote://h?key=a%0Ab&mode=leader",
        "nvdaremote://h?key=" + "k".repeat(300) + "&mode=leader",
        "nvdaremote://h?key=" + "k".repeat(1100) + "&mode=leader",
        "nvdaremote://h?" + (1..20).joinToString("&") { "p$it=1" } + "&key=k&mode=leader",
      )
    for (link in bad) assertNull(link, NvdaRemoteLink.parse(link))
  }

  @Test
  fun linksAreFoundInText() {
    val connection = Connection("nvdaremote.com", 6837, "abc", Role.CONTROLLED)
    assertEquals(
      connection,
      NvdaRemoteLink.find("Connect to nvdaremote://nvdaremote.com:6837?key=abc&mode=slave."),
    )
    assertEquals(
      connection,
      NvdaRemoteLink.find("(nvdaremote://bad?mode=x) then <nvdaremote://nvdaremote.com?key=abc&mode=slave>"),
    )
    assertNull(NvdaRemoteLink.find("no link here"))
    assertNull(NvdaRemoteLink.find(null))
    assertNull(NvdaRemoteLink.find("x".repeat(30_000) + " nvdaremote://h?key=k&mode=leader"))
  }
}
