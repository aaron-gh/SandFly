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

package io.github.aaron_gh.sandfly.screenreader.scripting

import java.io.File
import org.json.JSONArray
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

/** Runs the prelude and scripts in real Lua 5.4, with a host that records the calls. */
class LuaEngineTest {
  private val prelude = File("src/phone/assets/scripting/prelude.lua").readText()

  private class Host : LuaEngine.Host {
    val calls = mutableListOf<Pair<String, JSONObject?>>()
    val answers = mutableMapOf<String, (JSONObject?) -> String?>()
    val modules = mutableMapOf<String, String>()
    val errors = mutableListOf<String>()
    var deadline = Long.MAX_VALUE
    /** The fields of the items given to hooks, by handle, and the fields the script read. */
    val items = mutableMapOf<Int, JSONObject>()
    val reads = mutableListOf<String>()
    var fieldError: String? = null

    override fun call(method: String, json: String?): String? {
      val args = json?.let { JSONObject(it) }
      if (method == "error") {
        errors += args!!.optString("message")
        return null
      }
      calls += method to args
      answers[method]?.let { return it(args) }
      return when (method) {
        "apiVersion" -> "2"
        "manifest" -> """{"commands":[]}"""
        else -> null
      }
    }

    override fun loadModule(name: String): ByteArray? = modules[name]?.toByteArray()

    override fun isOvertime(): Boolean = System.nanoTime() / 1_000_000 > deadline

    override fun nodeField(handle: Int, key: String): Any? {
      reads += key
      fieldError?.let { throw LuaEngine.ScriptError(it) }
      return items[handle]?.opt(key)
    }

    override fun nodeFields(handle: Int): JSONObject? {
      reads += "*"
      return items[handle]
    }

    fun spoken(): List<String> =
      calls.filter { it.first == "speak" }.map { it.second!!.getString("text") }
  }

  private val host = Host()
  private var engine: LuaEngine? = null

  private fun start(java: Boolean = false, memoryBytes: Long = 32L * 1024 * 1024): LuaEngine =
    LuaEngine(host, java).also {
      engine = it
      it.start(prelude, memoryBytes)
    }

  private fun run(source: String, java: Boolean = false, memoryBytes: Long = 32L * 1024 * 1024) {
    start(java, memoryBytes).runMain(source, "main.lua")
  }

  private fun withTimeLimit(ms: Long, block: () -> Unit) {
    host.deadline = System.nanoTime() / 1_000_000 + ms
    try {
      block()
    } finally {
      host.deadline = Long.MAX_VALUE
    }
  }

  private fun dispatch(type: String, data: Any?): String? =
    engine!!.dispatch(JSONObject().put("type", type).put("data", data ?: JSONObject.NULL).toString())

  /** Calls a hook given an item, which the script reads from [Host.items], as SandFly gives it. */
  private fun dispatchItem(type: String, node: JSONObject?, data: JSONObject = JSONObject()): String? {
    val handle = node?.takeIf { it.has("handle") }?.getInt("handle")
    handle?.let { host.items[it] = node }
    return engine!!.dispatchWithItem(type, handle, node?.opt("id") as? String, data.toString())
  }

  @After
  fun close() {
    engine?.close()
  }

  @Test
  fun aScriptSeesOnlyTheSandbox() {
    run(
      """
      local seen = {}
      for _, name in ipairs({ 'java', 'debug', 'io', 'package', 'dofile', 'loadfile',
          '__sf_dispatch', '__sf_main', '__jthrowable__' }) do
        if _G[name] ~= nil or _ENV[name] ~= nil then seen[#seen + 1] = name end
      end
      seen[#seen + 1] = tostring(os.execute == nil)
      seen[#seen + 1] = tostring(string.dump == nil)
      seen[#seen + 1] = tostring(getmetatable(''))
      sf.speak(table.concat(seen, ','))
      """
    )
    assertEquals(listOf("true,true,false"), host.spoken())
  }

  @Test
  fun passAllAsksForEveryKeyOrStops() {
    run(
      """
      sf.keys.passAll()
      sf.keys.passAll(true)
      sf.keys.passAll(false)
      """
    )
    assertEquals(
      listOf(true, true, false),
      host.calls.filter { it.first == "keys.passAll" }.map { it.second!!.getBoolean("on") },
    )
  }

  @Test
  fun aMuteNamesWhatItMutesAndItsHandleReleasesIt() {
    host.answers["feedback.mute"] = { "7" }
    run(
      """
      local mute = sf.feedback.mute({ speech = true, sounds = true }, 3000)
      mute:release()
      sf.feedback.unmute()
      local ok = pcall(sf.feedback.mute, 'speech', 3000)
      sf.speak(tostring(ok))
      """
    )
    val muted = host.calls.single { it.first == "feedback.mute" }.second!!
    assertEquals(true, muted.getBoolean("speech"))
    assertEquals(true, muted.getBoolean("sounds"))
    assertEquals(false, muted.getBoolean("vibration"))
    assertEquals(3000, muted.getInt("ms"))
    assertEquals(7, host.calls.single { it.first == "feedback.release" }.second!!.getInt("token"))
    assertEquals(1, host.calls.count { it.first == "feedback.unmute" })
    assertEquals(listOf("false"), host.spoken())
  }

  @Test
  fun shizukuGivesTheStateFromTheHost() {
    host.answers["system.shizuku"] = { "\"not allowed\"" }
    run("sf.speak(sf.system.shizuku())")
    assertEquals(1, host.calls.count { it.first == "system.shizuku" })
    assertEquals(listOf("not allowed"), host.spoken())
  }

  @Test
  fun aSavedClipboardGoesBackAsItWasGiven() {
    host.answers["clipboard.save"] = { """{"text":"answer","html":"<b>answer</b>"}""" }
    host.answers["clipboard.restore"] = { "true" }
    run("sf.speak(tostring(sf.clipboard.restore(sf.clipboard.save())))")
    val restore = host.calls.single { it.first == "clipboard.restore" }.second!!
    val saved = restore.getJSONObject("saved")
    assertEquals("answer", saved.getString("text"))
    assertEquals("<b>answer</b>", saved.getString("html"))
    assertEquals(listOf("true"), host.spoken())
  }

  @Test
  fun widgetsAreListedAndTheirTextWaitedFor() {
    host.answers["widgets.list"] = { """[{"id":7,"name":"Bus","package":"com.example.bus","available":true}]""" }
    host.answers["widgets.text"] = { """{"promise":4}""" }
    run(
      """
      local widget = sf.widgets.list()[1]
      sf.speak(widget.name .. ' ' .. tostring(widget.available))
      sf.speak(sf.widgets.text(widget.id) or 'nothing')
      """
    )
    assertEquals(7, host.calls.single { it.first == "widgets.text" }.second!!.getInt("id"))
    assertEquals(listOf("Bus true"), host.spoken())
    dispatch("settle", JSONObject().put("id", 4).put("ok", true).put("value", "12:05\nLine 4"))
    assertEquals(listOf("Bus true", "12:05\nLine 4"), host.spoken())
  }

  @Test
  fun noWidgetsIsAnEmptyList() {
    run("sf.speak(tostring(#sf.widgets.list()))")
    assertEquals(listOf("0"), host.spoken())
  }

  @Test
  fun aClipboardThatCouldNotBeSavedIsNotPutBack() {
    host.answers["clipboard.restore"] = { "false" }
    run("sf.speak(tostring(sf.clipboard.restore(sf.clipboard.save())))")
    assertEquals(1, host.calls.count { it.first == "clipboard.save" })
    // nil goes to SandFly as no saved clipboard at all, which it leaves as it is.
    val restore = host.calls.single { it.first == "clipboard.restore" }.second
    assertTrue(restore == null || !restore.has("saved"))
    assertEquals(listOf("false"), host.spoken())
  }

  @Test
  fun mathAndScienceGoThroughTheHost() {
    host.answers["math.parse"] = { args ->
      """{"latex":"x^2","speech":"x squared","nemeth":"\u282d\u2818\u2806","ueb":"","text":"x\u00b2"}"""
        .takeIf { args!!.getString("text") == "x squared" }
    }
    host.answers["science.protein"] = { "\"MA\"" }
    run(
      """
      sf.speak(sf.math.latex('x squared'))
      sf.speak(sf.math.speak('x squared'))
      sf.speak(tostring(sf.math.latex('nothing')))
      sf.speak(sf.science.protein('ATGGCCTAA'))
      """
    )
    assertEquals(listOf("x^2", "x squared", "nil", "MA"), host.spoken())
  }

  @Test
  fun aTouchLockHasATimeAndItsHandleReleasesIt() {
    host.answers["touch.lock"] = { "4" }
    run(
      """
      local lock = sf.touch.lock(2500)
      lock:release()
      sf.touch.unlock()
      """
    )
    assertEquals(2500, host.calls.single { it.first == "touch.lock" }.second!!.getInt("ms"))
    assertEquals(4, host.calls.single { it.first == "touch.release" }.second!!.getInt("token"))
    assertEquals(1, host.calls.count { it.first == "touch.unlock" })
  }

  @Test
  fun compiledLuaIsRefused() {
    run(
      """
      local ok, err = load('\27Lua garbage')
      sf.speak(tostring(ok) .. ' ' .. tostring(err ~= nil))
      """
    )
    assertEquals(listOf("nil true"), host.spoken())
  }

  @Test
  fun aLoopEndsWhenTheTimeIsUp() {
    assertInterrupted { withTimeLimit(100) { run("while true do end") } }
  }

  @Test
  fun pcallCannotCatchTheTimeLimit() {
    assertInterrupted {
      withTimeLimit(100) {
        run("while true do pcall(function() while true do end end) end")
      }
    }
  }

  @Test
  fun aCoroutineHasTheTimeLimitToo() {
    assertInterrupted {
      withTimeLimit(100) {
        run(
          """
          local co = coroutine.create(function() while true do end end)
          while true do coroutine.resume(co) end
          """
        )
      }
    }
  }

  @Test
  fun memoryIsLimited() {
    assertInterrupted {
      run(
        "local t = {} for i = 1, 1e9 do t[i] = tostring(i) .. 'xxxxxxxxxxxxxxxx' end",
        memoryBytes = 8L * 1024 * 1024,
      )
    }
  }

  @Test
  fun stringRepIsLimited() {
    run(
      """
      local ok, err = pcall(string.rep, 'x', 1e9)
      sf.speak(tostring(ok))
      local ok2 = pcall(function() return ('x'):rep(1e9) end)
      sf.speak(tostring(ok2))
      """
    )
    assertEquals(listOf("false", "false"), host.spoken())
  }

  @Test
  fun textOutsideTheBasicPlaneSurvives() {
    run("sf.speak('Smile 😀, café')")
    assertEquals(listOf("Smile 😀, café"), host.spoken())
  }

  @Test
  fun controlCharactersSurvive() {
    run("sf.speak('a\\1b\\127c')")
    assertEquals(listOf("a\u0001b\u007Fc"), host.spoken())
  }

  @Test
  fun aScriptWaitsForAnAnswer() {
    host.answers["ui.confirm"] = { """{"promise":7}""" }
    run("local yes = sf.ui.confirm('Go?') sf.speak('answer ' .. tostring(yes))")
    assertEquals(emptyList<String>(), host.spoken())
    dispatch("settle", JSONObject().put("id", 7).put("ok", true).put("value", true))
    assertEquals(listOf("answer true"), host.spoken())
  }

  @Test
  fun aFailedAnswerIsAnError() {
    host.answers["ui.confirm"] = { """{"promise":3}""" }
    run(
      """
      local ok, err = pcall(sf.ui.confirm, 'Go?')
      sf.speak(tostring(ok) .. ': ' .. tostring(err))
      """
    )
    dispatch("settle", JSONObject().put("id", 3).put("ok", false).put("error", "No dialog"))
    assertEquals(1, host.spoken().size)
    assertTrue(host.spoken()[0], host.spoken()[0].startsWith("false: ") && "No dialog" in host.spoken()[0])
  }

  @Test
  fun waitingWorksInTheScriptsOwnCoroutines() {
    host.answers["ui.prompt"] = { """{"promise":1}""" }
    run(
      """
      local co = coroutine.wrap(function() return sf.ui.prompt('Name') end)
      sf.speak('got ' .. co())
      """
    )
    dispatch("settle", JSONObject().put("id", 1).put("ok", true).put("value", "Sam"))
    assertEquals(listOf("got Sam"), host.spoken())
  }

  @Test
  fun aSpeechHookCannotWait() {
    host.answers["ui.confirm"] = { """{"promise":1}""" }
    run("sf.onSpeech(function(text) sf.ui.confirm('x') return 'never' end)")
    val answer = dispatch("speech", JSONObject().put("text", "hello"))
    assertNull(answer)
    assertTrue(host.errors.single(), "waits for an answer" in host.errors.single())
  }

  @Test
  fun textOfAnyLengthCrossesIntact() {
    run("sf.onSpeech(function(text) return text .. '!' end)")
    for (length in listOf(10, 3_000, 20_000, 70_000, 5, 40_000)) {
      val text = "plain ascii " + "\u00e9\ud83d\ude00".repeat(length / 3) + "\u0000end"
      val answer = dispatch("speech", JSONObject().put("text", text))
      assertEquals(text + "!", JSONObject(answer!!).getString("text"))
    }
    assertEquals("ascii!", JSONObject(dispatch("speech", JSONObject().put("text", "ascii"))!!).getString("text"))
  }

  @Test
  fun aFocusHookChangesSpeech() {
    run("sf.onFocus(function(item, text) return { before = item.text .. ':' } end)")
    val answer =
      dispatchItem("focus", JSONObject().put("handle", 1).put("text", "Row"), JSONObject().put("text", "hello"))
    assertEquals("Row: hello", JSONObject(answer!!).getString("text"))
    val hooks = host.calls.last { it.first == "hooks" }.second!!
    assertEquals("focus", hooks.getJSONArray("names").getString(0))
  }

  @Test
  fun anItemReadsAFieldWhenItIsUsed() {
    run(
      """
      sf.onFocus(function(item, text)
        local before = rawget(item, 'text')
        return tostring(before) .. ' ' .. item.text .. ' ' .. item.text .. ' ' .. tostring(item.hint)
          .. ' ' .. tostring(item.hint) .. ' ' .. item.id .. ' ' .. type(item.click)
      end)
      """
    )
    val node = JSONObject().put("handle", 3).put("id", "app:id/row").put("text", "Row")
    val answer = dispatchItem("focus", node, JSONObject().put("text", "x"))
    assertEquals("nil Row Row nil nil app:id/row function", JSONObject(answer!!).getString("text"))
    assertEquals(listOf("text", "hint"), host.reads)
  }

  @Test
  fun pairsAndJsonGiveEveryFieldOfAnItem() {
    run(
      """
      sf.onFocus(function(item)
        item.note = 'kept'
        local text = item.text
        local current = math.type(item.range.current) .. ' ' .. math.type(item.range.max)
        local keys = {}
        for k in pairs(item) do keys[#keys + 1] = k end
        table.sort(keys)
        local decoded = json.decode(json.encode(item))
        return table.concat(keys, ',') .. ' ' .. decoded.bounds.right .. ' ' .. current
      end)
      """
    )
    val node =
      JSONObject()
        .put("handle", 4)
        .put("id", "app:id/seek")
        .put("text", "Seek")
        .put("bounds", JSONObject().put("left", 0).put("top", 0).put("right", 100).put("bottom", 20))
        .put("range", JSONObject().put("current", 50.0).put("max", 99.5))
    val answer = dispatchItem("focus", node, JSONObject().put("text", "x"))
    // A whole number is an integer, as it was through JSON.
    assertEquals("bounds,handle,id,note,range,text 100 integer float", JSONObject(answer!!).getString("text"))
    assertEquals(listOf("text", "range", "*"), host.reads)
  }

  @Test
  fun anItemNoLongerKeptHasNoFieldsAndAnErrorEndsOnlyTheHook() {
    run(
      """
      sf.onActions(function(item)
        return { { title = 'Read', run = function(row) sf.speak(tostring(row.text)) end } }
      end)
      sf.onFocus(function(item) return item.text end)
      """
    )
    val node = JSONObject().put("handle", 5).put("text", "Row")
    val offer = JSONObject(dispatchItem("actions", node)!!).getInt("offer")
    host.items.clear()
    dispatch("runAction", JSONObject().put("offer", offer).put("title", "Read"))
    assertEquals(listOf("nil"), host.spoken())
    host.fieldError = "This script needs the screen permission"
    assertNull(dispatchItem("focus", node, JSONObject().put("text", "x")))
    assertTrue(host.errors.single(), "screen permission" in host.errors.single())
  }

  @Test
  fun anItemReadLazilyIsTheItemThroughJson() {
    val snapshot = JSONObject()
    NodeBridge.FIELDS.forEach { snapshot.put(it, "v-$it") }
    snapshot
      .put("handle", 7)
      .put("id", "app:id/x")
      .put("text", "Caf\u00e9 \ud83d\ude00 \"q\"\n")
      .put("hint", JSONObject.NULL)
      .put("windowId", 12)
      .put("checked", true)
      .put("enabled", false)
      .put("maxTextLength", Int.MAX_VALUE)
      .put("bounds", JSONObject().put("left", -5).put("top", 0).put("right", 1080).put("bottom", 2400))
      .put(
        "actions",
        JSONArray()
          .put(JSONObject().put("id", 16).put("label", "click"))
          .put(JSONObject().put("id", 99).put("label", "Reply")),
      )
      .put("range", JSONObject().put("min", 0.0).put("max", 1.5).put("current", -0.0).put("type", "float"))
      .put("collection", JSONObject().put("rows", JSONObject.NULL).put("columns", 3).put("hierarchical", false))
    // The item as scripts got it before: the snapshot through JSON.
    host.answers["screen.focused"] = { snapshot.toString() }
    val fields = NodeBridge.FIELDS.joinToString(",") { "'$it'" }
    run(
      """
      local fields = { $fields }
      local function same(a, b)
        if type(a) ~= type(b) then return false end
        if type(a) == 'number' then return math.type(a) == math.type(b) and a == b end
        if type(a) ~= 'table' then return a == b end
        for k, v in pairs(a) do if not same(v, b[k]) then return false end end
        for k in pairs(b) do if a[k] == nil then return false end end
        return true
      end
      local calls = 0
      sf.onFocus(function(item)
        calls = calls + 1
        local old = sf.screen.focused()
        local wrong, methods = {}, {}
        if calls == 1 then
          for _, k in ipairs(fields) do
            local v = item[k]
            if type(v) == 'function' then
              methods[#methods + 1] = k
            elseif not same(v, rawget(old, k)) then
              wrong[#wrong + 1] = k
            end
          end
        else
          local all, before = {}, {}
          for k, v in pairs(item) do all[k] = v end
          for k, v in pairs(old) do before[k] = v end
          if not same(all, before) then wrong[1] = 'pairs' end
        end
        return 'wrong:' .. table.concat(wrong, ',') .. ' methods:' .. table.concat(methods, ',')
      end)
      """
    )
    repeat(2) {
      val answer = dispatchItem("focus", snapshot, JSONObject().put("text", "x"))
      assertEquals("wrong: methods:", JSONObject(answer!!).getString("text"))
    }
  }

  @Test
  fun aFilteredFocusHookRunsOnlyForTheIdsItTakes() {
    run(
      """
      sf.onFocus({ id = 'timestamp' }, function(item, text) return { before = 'Sent' } end)
      sf.onFocus({ idContains = { 'badge', 'count' } }, function(item, text) return { after = 'new' } end)
      """
    )
    fun focus(id: String?): String? =
      dispatchItem("focus", JSONObject().put("handle", 1).put("id", id ?: JSONObject.NULL), JSONObject().put("text", "x"))
        ?.let { JSONObject(it).getString("text") }
    assertEquals("Sent x", focus("com.app:id/timestamp"))
    assertEquals("x new", focus("com.app:id/unread_count"))
    assertNull(focus("com.app:id/timestamp_old"))
    assertNull(focus(null))
    val filters = host.calls.last { it.first == "hooks" }.second!!.getJSONObject("filters")
    val filter = filters.getJSONObject("focus")
    assertEquals("""["timestamp"]""", filter.getJSONArray("id").toString())
    assertEquals("""["badge","count"]""", filter.getJSONArray("idContains").toString())
    val parsed = HookNodeFilter.parseAll(filters).getValue("focus")
    assertTrue(parsed.matches("com.app:id/timestamp"))
    assertTrue(parsed.matches("com.app:id/unread_count"))
    assertFalse(parsed.matches("com.app:id/title"))
  }

  @Test
  fun aHookWithAFunctionWithoutAFilterIsCalledForEveryItem() {
    run(
      """
      sf.onActions({ id = 'row' }, function(item) return { { title = 'Reply', run = function() end } } end)
      sf.onActions(function(item) return { { title = 'Copy', run = function() end } } end)
      local stop = sf.onFocus({ id = 'com.app:id/row' }, function() end)
      stop()
      """
    )
    val hooks = host.calls.last { it.first == "hooks" }.second!!
    // An empty Lua table is encoded as [].
    assertEquals(0, hooks.optJSONObject("filters")?.length() ?: 0)
    val node = JSONObject().put("handle", 1).put("id", "com.app:id/other")
    val answer = JSONObject(dispatchItem("actions", node)!!)
    val titles = answer.getJSONArray("titles")
    assertEquals(listOf("Copy"), List(titles.length()) { titles.getString(it) })
  }

  @Test
  fun aFilterNeedsIdOrIdContainsWithTexts() {
    run(
      """
      local results = {}
      for _, filter in ipairs({ {}, { ids = 'x' }, { id = 5 }, { idContains = '' } }) do
        results[#results + 1] = tostring(pcall(sf.onFocus, filter, function() end))
      end
      local many = {}
      for i = 1, 101 do many[i] = 'id' .. i end
      results[#results + 1] = tostring(pcall(sf.onActions, { id = many }, function() end))
      results[#results + 1] = tostring(pcall(sf.onSpeech, { id = 'x' }, function() end))
      results[#results + 1] = tostring(pcall(sf.onFocus, { id = { 'a', 'b' }, idContains = 'c' }, function() end))
      sf.speak(table.concat(results, ','))
      """
    )
    assertEquals(listOf("false,false,false,false,false,false,true"), host.spoken())
  }

  @Test
  fun actionsMarkedFirstAreListedAsFirst() {
    run(
      """
      sf.onActions(function(item)
        return {
          { title = 'Copy', run = function() end },
          { title = 'Reply', first = true, run = function() end },
        }
      end)
      """
    )
    val answer =
      JSONObject(dispatchItem("actions", JSONObject().put("handle", 1))!!)
    val titles = answer.getJSONArray("titles")
    assertEquals(listOf("Copy", "Reply"), List(titles.length()) { titles.getString(it) })
    val first = answer.getJSONArray("first")
    assertEquals(listOf("Reply"), List(first.length()) { first.getString(it) })
  }

  @Test
  fun aReadingControlListsActionsThatRunWhenChosen() {
    host.answers["manifest"] = { """{"commands":[],"readingControls":[{"id":"audio","title":"Audio"}]}""" }
    run(
      """
      sf.onReadingControl('audio', function(item)
        return {
          { title = ' Seek forward ', run = function(row) sf.speak('forward ' .. row.text) end },
          { title = 'Seek forward', run = function() sf.speak('again') end },
          { title = 'Speed' },
          { title = 'Speed 2x', run = function() sf.speak('2x') end },
        }
      end)
      """
    )
    val hooks = host.calls.last { it.first == "hooks" }.second!!
    assertEquals("audio", hooks.getJSONArray("controls").getString(0))
    val node = JSONObject().put("handle", 1).put("text", "Voice message")
    val answer = JSONObject(dispatchItem("controlActions", node, JSONObject().put("id", "audio"))!!)
    val titles = answer.getJSONArray("titles")
    assertEquals(listOf("Seek forward", "Speed 2x"), List(titles.length()) { titles.getString(it) })
    dispatch("runAction", JSONObject().put("offer", answer.getInt("offer")).put("title", "Seek forward"))
    assertEquals(listOf("forward Voice message"), host.spoken())
  }

  @Test
  fun aReadingControlsLastListRunsAfterManyOtherOffers() {
    host.answers["manifest"] = {
      """{"commands":[],"readingControls":[{"id":"audio","title":"Audio"},{"id":"other","title":"Other"}]}"""
    }
    run(
      """
      sf.onReadingControl('audio', function(item)
        return { { title = 'Play', run = function(row) sf.speak('play ' .. row.text) end } }
      end)
      sf.onReadingControl('other', function() return { { title = 'Go', run = function() end } } end)
      sf.onActions(function() return { { title = 'Copy', run = function() end } } end)
      """
    )
    val first = JSONObject().put("handle", 1).put("text", "first")
    val older = JSONObject(dispatchItem("controlActions", first, JSONObject().put("id", "audio"))!!)
    val node = JSONObject().put("handle", 2).put("text", "Voice message")
    val audio = JSONObject(dispatchItem("controlActions", node, JSONObject().put("id", "audio"))!!)
    repeat(30) {
      dispatchItem("controlActions", node, JSONObject().put("id", "other"))
      dispatchItem("actions", node)
    }
    dispatch("runAction", JSONObject().put("offer", audio.getInt("offer")).put("title", "Play"))
    // The control's earlier list is replaced, so it runs nothing rather than the wrong item.
    dispatch("runAction", JSONObject().put("offer", older.getInt("offer")).put("title", "Play"))
    assertEquals(listOf("play Voice message"), host.spoken())
  }

  @Test
  fun aReadingControlWithoutAHandlerListsNothing() {
    host.answers["manifest"] = { """{"commands":[],"readingControls":[{"id":"audio","title":"Audio"}]}""" }
    run(
      """
      local stop = sf.onReadingControl('audio', function() return { { title = 'Play', run = function() end } } end)
      stop()
      """
    )
    val hooks = host.calls.last { it.first == "hooks" }.second!!
    assertEquals(0, hooks.optJSONArray("controls")?.length() ?: 0)
    val answer = JSONObject(dispatchItem("controlActions", null, JSONObject().put("id", "audio"))!!)
    assertEquals(0, answer.optJSONArray("titles")?.length() ?: 0)
  }

  @Test
  fun onReadingControlNeedsAControlOfTheManifest() {
    run("local ok, err = pcall(sf.onReadingControl, 'audio', function() end) sf.speak(tostring(ok) .. ' ' .. err)")
    assertTrue(host.spoken().single(), host.spoken().single().startsWith("false "))
    assertTrue(host.spoken().single(), "declares no reading control audio" in host.spoken().single())
  }

  @Test
  fun sleepGoesOnAfterTheTimer() {
    run("sf.speak('before') sf.sleep(50) sf.speak('after')")
    val timer = host.calls.single { it.first == "timer.set" }.second!!
    assertEquals(listOf("before"), host.spoken())
    dispatch("timer", JSONObject().put("id", timer.getInt("id")))
    assertEquals(listOf("before", "after"), host.spoken())
  }

  @Test
  fun aCommandCanFallBack() {
    host.answers["manifest"] = { """{"commands":[{"id":"go"}]}""" }
    run("sf.onCommand('go', function(event) return event.via ~= 'keys' end)")
    assertNull(dispatch("command", JSONObject().put("id", "go").put("via", "gesture")))
    assertEquals(
      true,
      JSONObject(dispatch("command", JSONObject().put("id", "go").put("via", "keys"))!!)
        .getBoolean("fallback"),
    )
  }

  @Test
  fun requireLoadsAFileFromThePackage() {
    host.modules["lib/words.lua"] = "return { hello = function() return 'hi' end }"
    run("sf.speak(require('lib.words').hello()) sf.speak(tostring(require('lib.words') == require('lib.words')))")
    assertEquals(listOf("hi", "true"), host.spoken())
  }

  @Test
  fun hostErrorsBecomeLuaErrors() {
    host.answers["storage.set"] = { throw IllegalArgumentException("Storage is full") }
    run("local ok, err = pcall(sf.storage.set, 'k', 'v') sf.speak(tostring(ok) .. ' ' .. err)")
    assertTrue(host.spoken().single(), host.spoken().single().endsWith("Storage is full"))
  }

  @Test
  fun jsonRoundTrips() {
    host.answers["storage.get"] = { """{"value":{"list":[1,2.5,"três"],"flag":false}}""" }
    run(
      """
      local v = sf.storage.get('k')
      sf.speak(v.list[3] .. ' ' .. math.type(v.list[1]) .. ' ' .. tostring(v.flag))
      sf.storage.set('k', { a = { 1, 2 }, b = 'x' })
      """
    )
    assertEquals(listOf("três integer false"), host.spoken())
    val stored = host.calls.last { it.first == "storage.set" }.second!!.getJSONObject("value")
    assertEquals("[1,2]", stored.getJSONArray("a").toString())
  }

  @Test
  fun withoutTheJavaPermissionThereIsNoJava() {
    run("sf.speak(tostring(java))")
    assertEquals(listOf("nil"), host.spoken())
  }

  private fun runOnDemand(source: String) {
    host.answers["manifest"] = { """{"commands":[],"onDemand":true}""" }
    host.answers["proxy.watch"] = { "7" }
    run(source, java = true)
  }

  private fun proxyCalls(name: String) = host.calls.filter { it.first == name }

  @Test
  fun anOnDemandProxyIsWatchedUntilItsFirstCallEnds() {
    runOnDemand(
      """
      local proxy = java.proxy('java.lang.Runnable', { run = function() sf.speak('ran') end })
      sf.speak('made')
      proxy:run()
      proxy:run()
      """
    )
    assertEquals(listOf("made", "ran", "ran"), host.spoken())
    assertEquals(1, proxyCalls("proxy.watch").size)
    assertEquals(7, proxyCalls("proxy.done").single().second!!.getInt("id"))
    val names = host.calls.map { it.first }.filter { it == "speak" || it == "proxy.done" }
    assertEquals(listOf("speak", "speak", "proxy.done", "speak"), names)
  }

  @Test
  fun aFailingOnDemandProxyCallStillEndsTheWatch() {
    runOnDemand(
      """
      local proxy = java.proxy('java.lang.Runnable', { run = function() error('broken') end })
      sf.speak(tostring(pcall(function() proxy:run() end)))
      """
    )
    assertEquals(listOf("false"), host.spoken())
    assertEquals(1, proxyCalls("proxy.done").size)
  }

  @Test
  fun anOnDemandProxyDoesNothingOnceTheScriptIsClosed() {
    runOnDemand(
      """
      local holder = java.import('${ProxyHolder::class.java.name}')
      holder:put(java.proxy('java.util.function.Supplier', { get = function() return 'x' end }))
      holder:put(java.proxy('java.lang.Runnable', { run = function() end }))
      holder:put(java.proxy('java.util.function.BooleanSupplier', { getAsBoolean = function() return true end }))
      """
    )
    engine!!.close()
    (ProxyHolder.values[1] as Runnable).run()
    assertEquals(false, (ProxyHolder.values[2] as java.util.function.BooleanSupplier).asBoolean)
    assertEquals(null, (ProxyHolder.values[0] as java.util.function.Supplier<*>).get())
    ProxyHolder.values.clear()
  }

  @Test
  fun aProxyOfAnotherScriptDoesNothingOnceTheScriptIsClosed() {
    run(
      """
      local holder = java.import('${ProxyHolder::class.java.name}')
      holder:put(java.proxy('java.lang.Runnable', { run = function() end }))
      """,
      java = true,
    )
    engine!!.close()
    (ProxyHolder.values.single() as Runnable).run()
    ProxyHolder.values.clear()
  }

  @Test
  fun aGuardedProxyCanBeUnwrapped() {
    run(
      """
      local proxy = java.proxy('java.lang.Runnable', { name = 'handler', run = function() end })
      sf.speak(java.unwrap(proxy).name)
      """,
      java = true,
    )
    assertEquals(listOf("handler"), host.spoken())
  }

  @Test
  fun proxiesOfOtherScriptsAreNotWatched() {
    run(
      """
      java.proxy('java.lang.Runnable', { run = function() end }):run()
      sf.speak('done')
      """,
      java = true,
    )
    assertEquals(listOf("done"), host.spoken())
    assertEquals(0, proxyCalls("proxy.watch").size)
  }

  @Test
  fun withTheJavaPermissionTheScriptHasJava() {
    run("sf.speak(java.import('java.lang.Integer'):toString(42))", java = true)
    assertEquals(listOf("42"), host.spoken())
  }

  @Test
  fun aBrokenScriptFailsToLoad() {
    try {
      run("this is not lua")
      fail()
    } catch (e: LuaEngine.ScriptError) {
      assertFalse(e.interrupted)
    }
  }

  @Test
  fun theExampleScriptReadsAndRuns() {
    val source = File("src/phone/assets/scripting/example-plugin.lua").readText()
    val manifest = ScriptManifest.parse(ManifestReader.read(source))
    assertEquals("example-plugin", manifest.id)
    host.answers["settings.get"] = { "true" }
    host.answers["storage.get"] = { null }
    run(source)
    dispatch("appEnter", JSONObject().put("package", "com.example.mail"))
    assertEquals(listOf("mail, opened 1 time"), host.spoken())
  }

  @Test
  fun anItemTapsItsMiddle() {
    host.answers["screen.focused"] = {
      """{"handle":4,"bounds":{"left":100,"top":200,"right":300,"bottom":400}}"""
    }
    host.answers["touch.gesture"] = { """{"promise":2}""" }
    run("sf.run(function() sf.speak(tostring(sf.screen.focused():tap())) end)")
    val stroke = host.calls.single { it.first == "touch.gesture" }.second!!
      .getJSONArray("strokes").getJSONObject(0)
    val point = stroke.getJSONArray("points").getJSONObject(0)
    assertEquals(200, point.getInt("x"))
    assertEquals(300, point.getInt("y"))
    dispatch("settle", JSONObject().put("id", 2).put("ok", true).put("value", true))
    assertEquals(listOf("true"), host.spoken())
  }

  @Test
  fun aSwipeIsOneStrokeThroughTwoPoints() {
    host.answers["touch.gesture"] = { """{"promise":1}""" }
    run("sf.run(function() sf.touch.swipe(10, 20, 30, 40, 500) end)")
    val stroke = host.calls.single { it.first == "touch.gesture" }.second!!
      .getJSONArray("strokes").getJSONObject(0)
    assertEquals(2, stroke.getJSONArray("points").length())
    assertEquals(500, stroke.getInt("duration"))
  }

  @Test
  fun keysAreSplitIntoNames() {
    host.answers["keys.press"] = { """{"promise":1}""" }
    run("sf.run(function() sf.keys.press('ctrl_left enter') end)")
    assertEquals(
      "[\"ctrl_left\",\"enter\"]",
      host.calls.single { it.first == "keys.press" }.second!!.getJSONArray("keys").toString(),
    )
  }

  @Test
  fun speakCanWaitUntilSpoken() {
    host.answers["speak"] = { args -> if (args!!.optBoolean("wait")) """{"promise":5}""" else null }
    run(
      """
      sf.run(function()
        local spoken = sf.speak('one', { wait = true })
        sf.speak('after ' .. tostring(spoken))
      end)
      """
    )
    assertEquals(listOf("one"), host.spoken())
    dispatch("settle", JSONObject().put("id", 5).put("ok", true).put("value", true))
    assertEquals(listOf("one", "after true"), host.spoken())
  }

  @Test
  fun messageSpeaksAndShowsBraille() {
    run("sf.message('Saved')")
    assertEquals(listOf("Saved"), host.spoken())
    assertEquals("Saved", host.calls.single { it.first == "braille.show" }.second!!.getString("text"))
  }

  @Test
  fun waitForLooksAgainUntilTheItemAppears() {
    var finds = 0
    var clock = 0
    host.answers["screen.find"] = { if (++finds < 3) "[]" else """[{"handle":9,"text":"Done"}]""" }
    host.answers["clock"] = { (clock++ * 100).toString() }
    host.answers["timer.set"] = { null }
    run(
      """
      sf.run(function()
        local item = sf.screen.waitFor({ text = 'Done' }, 5000, 100)
        sf.speak(item and item.text or 'none')
      end)
      """
    )
    repeat(2) {
      val timer = host.calls.last { it.first == "timer.set" }.second!!.getInt("id")
      dispatch("timer", JSONObject().put("id", timer))
    }
    assertEquals(listOf("Done"), host.spoken())
  }

  @Test
  fun waitForGivesNilAfterTheTimeout() {
    var clock = 0
    host.answers["screen.find"] = { "[]" }
    host.answers["clock"] = { (clock++ * 1000).toString() }
    run(
      """
      sf.run(function()
        sf.speak(tostring(sf.screen.waitFor('missing', 1500, 100)))
      end)
      """
    )
    val timer = host.calls.last { it.first == "timer.set" }.second!!.getInt("id")
    dispatch("timer", JSONObject().put("id", timer))
    assertEquals(listOf("nil"), host.spoken())
  }

  @Test
  fun screenClickTapsAnItemThatCannotBeClicked() {
    host.answers["screen.find"] = {
      """[{"handle":3,"bounds":{"left":0,"top":0,"right":10,"bottom":10}}]"""
    }
    host.answers["node.action"] = { """{"promise":1}""" }
    host.answers["touch.gesture"] = { """{"promise":2}""" }
    run("sf.run(function() sf.speak(tostring(sf.screen.click('send'))) end)")
    dispatch("settle", JSONObject().put("id", 1).put("ok", true).put("value", false))
    assertTrue(host.calls.any { it.first == "touch.gesture" })
    dispatch("settle", JSONObject().put("id", 2).put("ok", true).put("value", true))
    assertEquals(listOf("true"), host.spoken())
  }

  @Test
  fun newHooksReachTheScript() {
    run(
      """
      sf.onScroll(function(e) sf.speak('scroll ' .. e.from .. ' ' .. e.node.text) end)
      sf.onSelectionChange(function(e) sf.speak('cursor ' .. e.start) end)
      sf.onClick(function(e) sf.speak('click ' .. e.package) end)
      """
    )
    val hooks = host.calls.last { it.first == "hooks" }.second!!.getJSONArray("names").toString()
    assertTrue(hooks, "scroll" in hooks && "selectionChange" in hooks && "click" in hooks)
    dispatch("scroll", JSONObject().put("from", 3).put("node", JSONObject().put("handle", 1).put("text", "List")))
    dispatch("selectionChange", JSONObject().put("start", 5))
    dispatch("click", JSONObject().put("package", "com.example"))
    assertEquals(listOf("scroll 3 List", "cursor 5", "click com.example"), host.spoken())
  }

  @Test
  fun itemActionsPassTheirArguments() {
    host.answers["screen.focused"] = { """{"handle":4}""" }
    host.answers["node.action"] = { """{"promise":1}""" }
    run(
      """
      sf.run(function()
        local item = sf.screen.focused()
        item:setSelection(2, 5)
        item:moveCursor('word', 'previous', true)
      end)
      """
    )
    val actions = host.calls.filter { it.first == "node.action" }.map { it.second!! }
    assertEquals("setSelection", actions[0].getString("action"))
    assertEquals(5, actions[0].getJSONObject("args").getInt("end"))
    dispatch("settle", JSONObject().put("id", 1).put("ok", true).put("value", true))
    val move = host.calls.filter { it.first == "node.action" }.map { it.second!! }[1]
    assertEquals("previousAtGranularity", move.getString("action"))
    assertEquals("word", move.getJSONObject("args").getString("unit"))
    assertTrue(move.getJSONObject("args").getBoolean("extend"))
  }

  @Test
  fun aWindowsRowsAndActionsReachTheScript() {
    run(
      """
      sf.ui.window({
        title = 'Notes',
        items = {
          { type = 'items', id = 'notes', items = { { value = '7', label = 'Shopping' } },
            actions = { 'Delete' },
            onSelect = function(id) sf.speak('open ' .. id) end,
            onAction = function(action, id) sf.speak(action .. ' ' .. id) end },
          { type = 'edit', id = 'text', onSubmit = function(text) sf.speak('submit ' .. text) end },
        },
      })
      """
    )
    val dialog = host.calls.single { it.first == "ui.dialog" }.second!!
    assertTrue(dialog.getBoolean("fullScreen"))
    assertTrue(dialog.getJSONArray("items").getJSONObject(1).getBoolean("submit"))
    val id = dialog.getInt("dialog")
    fun event(item: String, name: String, value: Any) =
      dispatch(
        "dialogEvent",
        JSONObject().put("dialog", id).put("item", item).put("event", name).put("value", value),
      )
    event("notes", "select", "7")
    event("notes", "action", JSONObject().put("action", "Delete").put("value", "7"))
    event("text", "submit", "milk")
    assertEquals(listOf("open 7", "Delete 7", "submit milk"), host.spoken())
  }

  @Test
  fun aFormSaysWhetherTheUserOpenedIt() {
    host.answers["manifest"] = { """{"commands":[{"id":"go"}]}""" }
    run(
      """
      local function open(name) return function() sf.ui.window({ title = name, activity = true }) end end
      open('load')()
      sf.onCommand('go', function()
        open('command')()
        sf.run(open('run'))
        sf.setTimeout(open('timer'), 0)
        sf.ui.window({ title = 'form', items = {
          { type = 'button', id = 'b', label = 'B', onClick = open('click') } } })
      end)
      sf.onAppEnter(open('hook'))
      """
    )
    dispatch("command", JSONObject().put("id", "go").put("user", true))
    dispatch("appEnter", JSONObject())
    dispatch("timer", JSONObject().put("id", host.calls.single { it.first == "timer.set" }.second!!.getInt("id")))
    val form = host.calls.single { it.second?.optString("title") == "form" }.second!!.getInt("dialog")
    dispatch("dialogEvent", JSONObject().put("dialog", form).put("item", "b").put("event", "click"))
    // A command that a macro of the script runs.
    dispatch("command", JSONObject().put("id", "go").put("user", false))

    val opened =
      host.calls.filter { it.first == "ui.dialog" && it.second!!.getBoolean("activity") }
        .map { it.second!!.getString("title") to it.second!!.getBoolean("user") }
    assertEquals(
      listOf(
        "load" to false, "command" to true, "run" to true, "hook" to false, "timer" to false,
        "click" to true, "command" to false, "run" to false,
      ),
      opened,
    )
  }

  @Test
  fun aFormAddsRemovesAndFocusesItems() {
    run(
      """
      local form = sf.ui.dialog({ items = { { type = 'label', id = 'a', label = 'A' } } })
      local added = form:add({ type = 'button', label = 'B', onClick = function() sf.speak('b') end },
        { after = 'a' })
      form:focus(added)
      form:remove('a')
      sf.speak(added)
      """
    )
    val add = host.calls.single { it.first == "ui.add" }.second!!
    assertEquals("a", add.getString("after"))
    val added = add.getJSONObject("item").getString("id")
    assertEquals(added, host.calls.single { it.first == "ui.focus" }.second!!.getString("item"))
    assertEquals("a", host.calls.single { it.first == "ui.remove" }.second!!.getString("item"))
    val id = host.calls.single { it.first == "ui.dialog" }.second!!.getInt("dialog")
    dispatch(
      "dialogEvent",
      JSONObject().put("dialog", id).put("item", added).put("event", "click"),
    )
    assertEquals(listOf(added, "b"), host.spoken())
  }

  @Test
  fun theItemsOfARowReachTheScriptByTheirIds() {
    run(
      """
      local function open()
        return sf.ui.dialog({ items = {
          { type = 'row', id = 'controls', items = {
            { type = 'button', id = 'play', label = 'Play', onClick = function() sf.speak('play') end },
            { type = 'switch', label = 'Loop', value = true },
          } },
        } })
      end
      local kept, removed = open(), open()
      sf.speak(tostring(kept:get('controls_2')))
      removed:remove('controls')
      sf.speak(tostring(removed:get('controls_2')))
      """
    )
    val dialogs = host.calls.filter { it.first == "ui.dialog" }.map { it.second!! }
    val children = dialogs[0].getJSONArray("items").getJSONObject(0).getJSONArray("items")
    assertEquals("play", children.getJSONObject(0).getString("id"))
    assertEquals("controls_2", children.getJSONObject(1).getString("id"))
    fun click(dialog: JSONObject) =
      dispatch(
        "dialogEvent",
        JSONObject().put("dialog", dialog.getInt("dialog")).put("item", "play").put("event", "click"),
      )
    click(dialogs[0])
    click(dialogs[1])
    assertEquals(listOf("true", "nil", "play"), host.spoken())
  }

  @Test
  fun theNotepadExampleReadsAndOpens() {
    val source = File("../docs/scripting/examples/notepad.lua").readText()
    // Parsing the keys needs Android, so the manifest goes to the script as read.
    val manifest = ManifestReader.read(source)
    assertEquals("notepad", JSONObject(manifest).getString("id"))
    host.answers["manifest"] = { manifest }
    host.answers["storage.get"] = { """{"value":[{"id":1,"text":"Milk\nEggs","time":0}]}""" }
    run(source)
    dispatch("command", JSONObject().put("id", "open").put("via", "menu"))
    val rows =
      host.calls.single { it.first == "ui.dialog" }.second!!.getJSONArray("items")
        .getJSONObject(2).getJSONArray("items")
    assertTrue(rows.getJSONObject(0).getString("label").startsWith("Milk, "))
  }

  private fun assertInterrupted(block: () -> Unit) {
    try {
      block()
      fail("The script was not stopped")
    } catch (e: LuaEngine.ScriptError) {
      assertTrue(e.message, e.interrupted)
    }
  }
}

/** Takes proxies from test scripts, so that a test can call them after the script has closed. */
object ProxyHolder {
  val values = mutableListOf<Any>()

  @JvmStatic
  fun put(value: Any) {
    values += value
  }
}
