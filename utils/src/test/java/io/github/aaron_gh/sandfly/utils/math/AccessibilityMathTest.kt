/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.utils.math

import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** MathML as Chrome describes it to accessibility services. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class AccessibilityMathTest {
  /** A node with a MathML [tag], as MathInfo or as Chrome's older role, and [nodes] inside. */
  private class Node(
    tag: String?,
    private val label: String? = null,
    vararg nodes: Node,
    chromeRole: String? = null,
  ) : AccessibilityNodeInfoCompat(AccessibilityNodeInfo.obtain()) {
    val nodes = nodes.toList()

    init {
      // As newer androidx versions store MathInfo below Android 17.
      if (tag != null) {
        extras.putString(
          "androidx.view.accessibility.AccessibilityNodeInfoCompat.STRUCTURED_DATA_TYPE_KEY",
          "math",
        )
        extras.putString(
          "androidx.view.accessibility.AccessibilityNodeInfoCompat.STRUCTURED_DATA_TAG_KEY",
          tag,
        )
      }
      if (chromeRole != null) extras.putCharSequence("AccessibilityNodeInfo.chromeRole", chromeRole)
      if (tag == "math") contentDescription = "x 2 + 1"
    }

    override fun getChildCount(): Int = nodes.size

    override fun getChild(index: Int): AccessibilityNodeInfoCompat = nodes[index]

    override fun getText(): CharSequence? = label

    override fun equals(other: Any?): Boolean = this === other

    override fun hashCode(): Int = System.identityHashCode(this)
  }

  @Test
  fun readsMathInfo() {
    val root =
      Node(
        "math",
        null,
        Node(
          "mrow",
          null,
          Node("msup", null, Node("mi", "x"), Node("mn", "2")),
          Node("mo", "+"),
          Node(null, null, Node(null, "1")),
        ),
      )
    assertTrue(AccessibilityMath.isMathRoot(root))
    assertEquals("x^2 + 1", LatexWriter.write(AccessibilityMath.read(root)!!))
  }

  @Test
  fun readsChromeRoles() {
    val root =
      Node(
        null,
        null,
        Node(
          null,
          null,
          Node(null, "1", chromeRole = "mathMLNumber"),
          Node(null, "x", chromeRole = "mathMLIdentifier"),
          chromeRole = "mathMLFraction",
        ),
        chromeRole = "mathMLMath",
      )
    assertTrue(AccessibilityMath.isMathRoot(root))
    assertEquals("\\frac{1}{x}", LatexWriter.write(AccessibilityMath.read(root)!!))
  }

  @Test
  fun leavesOtherNodes() {
    val node = Node(null, "Hello")
    assertFalse(AccessibilityMath.isMathRoot(node))
    assertNull(AccessibilityMath.mathRootOf(node))
  }

  @Test
  fun readsMathInText() {
    assertEquals("x^2", LatexWriter.write(AccessibilityMath.readText("Let \$x^2\$ be")!!))
    assertNull(AccessibilityMath.readText("Nothing to see"))
  }
}
