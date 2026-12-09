/*
 * Copyright 2026 Backtalk contributors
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

package io.github.aaron_gh.sandfly.screenreader.gesture

import android.util.Log
import android.view.MotionEvent
import kotlin.math.abs

/**
 * Recognizes one finger sliding in from an edge of the screen, as on iOS: up from the bottom edge,
 * down from the left or right half of the top edge, or in from the top or bottom half of the left
 * or right edge. Also recognizes one finger sliding along an edge: up or down the left or right
 * edge, and left or right along the top or bottom edge.
 *
 * The touch must start within [edgeZonePx] of the edge and slide inward, or along the edge. Stage 1
 * is [stageDistancesPx]`[0]` from the start and stage 2 is [stageDistancesPx]`[1]`, but a slide has
 * only the stages that [edgeStages] gives it, such as those whose gestures have an action, and a
 * slide along an edge has only stage 1. Once the finger has slid, mostly straight, to the slide's
 * first stage, the slide takes over the touch; until then, the touch is still an ordinary swipe.
 * Each change of stage, forward or back, is reported to the listener as it happens, and the stage
 * the finger is at when it lifts is the gesture. Sliding back to the start, or to before the
 * slide's first stage, and lifting cancels it.
 *
 * A touch at an edge may become any of the slides from there that have stages; each is dropped once
 * the finger goes the wrong way for it. A touch whose slides are all dropped, or that takes too
 * long to reach a first stage, is left to the other gestures and touch exploration, and so is a
 * touch at an edge whose slides have no stages, and one that has not gone on toward a first stage
 * for [STILL_MILLIS]. Touch exploration waits while a slide may still start ([isPossible]), and
 * [rejectIfStalled] ends that wait when no further motion event comes.
 *
 * A slide along an edge for which [edgeScrolls] is true scrolls the app instead: once it has moved a
 * slop along the edge, the listener passes the rest of the touch to the app. Slides up and down the
 * left and right edges scroll only away from the corners, which belong to the top and bottom edges.
 *
 * An edge for which [menuItemCount] gives items is a menu instead: once a slide along it has
 * reached the first stage, the slide owns the touch and goes through the menu. The menus of the
 * left and right edges start away from the corners, which belong to the top and bottom edges; those
 * of the top and bottom edges start anywhere along them. Before the first stage, a slide that moves
 * away from the edge more than a slop, and more than [MAX_ALONG_SIDEWAYS_RATIO] for each pixel along
 * it, is not the menu. The items divide the edge's length equally, from the top or from the left,
 * and the item is the one level with the finger. Moving more than [MENU_ZONE_FACTOR] menu zones
 * ([menuZonePx]) away from the edge leaves the menu, where lifting does nothing, and coming back
 * returns to the items.
 * Slides along that edge, and scrolling along it, are not used, including from its corners.
 *
 * A menu for which [menuSlidesIn] is true goes in from its edge instead: the menu along the edge
 * turned a quarter. It replaces the slides in from that edge, including from its corners, and takes
 * over the touch where they would reach their first stage. The items divide the screen's width, or
 * height for the top and bottom edges, beyond the first stage equally, from that edge
 * ([horizontalMenuItem]), so that each item has a fixed place: the first starts at the first stage
 * from the edge, and nearer the edge is the first item too. Moving more than [MENU_ZONE_FACTOR]
 * menu zones across the slide from where the menu took over leaves the menu. Slides along that
 * edge, and scrolling along it, are used as when the edge is no menu.
 *
 * The menu of the left or right edge may be split into a top half and a bottom half
 * ([menuTopHalfItems]), each with its own items. Along the edge, the top half's items divide the top
 * half of the edge equally and the bottom half's the bottom half. A menu that goes in from the edge
 * goes through the items of the half where the touch lands; a touch on a half without items is no
 * menu. The items are counted from the first of the top half to the last of the bottom half.
 *
 * A finger that lands partly off the screen is reported at the screen's edge until enough of it is
 * on the screen, so a slide can stay at the edge, drifting sideways, for its first 100 ms or so.
 */
class EdgeSwipeTracker(
  private var edgeZonePx: Float,
  private val stageDistancesPx: FloatArray,
  // Movement, in pixels, after which a slide that is not going inward is rejected.
  private val slopPx: Float,
  // The stages, 1 and 2, that a slide from an edge has, in order. None leaves the edge to other
  // gestures.
  private val edgeStages: (Edge) -> List<Int>,
  // Whether a slide along an edge, such as ALONG_LEFT_UP, scrolls the app instead of being a
  // gesture.
  private val edgeScrolls: (Edge) -> Boolean,
  private val listener: Listener,
  // The number of items in the menu of an edge, or 0 when that edge is no menu. Asked once for
  // each edge a touch lands at.
  private val menuItemCount: (MenuEdge) -> Int = { 0 },
  // Whether the menu of an edge goes in from the edge instead of along it. Asked only for an edge
  // that [menuItemCount] gives items.
  private val menuSlidesIn: (MenuEdge) -> Boolean = { false },
  // How many of the items of a left or right edge menu are in its top half, the rest being in its
  // bottom half, or [NOT_SPLIT]. Asked only for an edge that [menuItemCount] gives items.
  private val menuTopHalfItems: (MenuEdge) -> Int = { NOT_SPLIT },
) {
  /** The zone that leaving a menu counts in, [MENU_ZONE_FACTOR] of them from where it is. */
  private var menuZonePx = edgeZonePx

  /** The edges that can be menus. [side] is true for the left and right edges. */
  enum class MenuEdge(val side: Boolean) {
    LEFT(true),
    RIGHT(true),
    TOP(false),
    BOTTOM(false),
  }

  /**
   * The slides: in from an edge, or, when [along] is true, along an edge in the direction the name
   * ends with.
   */
  enum class Edge(val along: Boolean = false) {
    BOTTOM,
    TOP_LEFT,
    TOP_RIGHT,
    LEFT_TOP,
    LEFT_BOTTOM,
    RIGHT_TOP,
    RIGHT_BOTTOM,
    ALONG_LEFT_UP(along = true),
    ALONG_LEFT_DOWN(along = true),
    ALONG_RIGHT_UP(along = true),
    ALONG_RIGHT_DOWN(along = true),
    ALONG_TOP_LEFT(along = true),
    ALONG_TOP_RIGHT(along = true),
    ALONG_BOTTOM_LEFT(along = true),
    ALONG_BOTTOM_RIGHT(along = true),
  }

  /** A slide the touch may still become, with its stages. */
  private class Candidate(
    val edge: Edge,
    val stages: List<Int>,
    val scroll: Boolean = false,
    // The menu that this slide along an edge, or in from it, goes through, with its item count.
    val menu: MenuEdge? = null,
    val menuItems: Int = 0,
    // For a menu that goes in from its edge, the index of its first item among those of the whole
    // menu: that of the first item of the half the touch landed on.
    val menuOffset: Int = 0,
    // For a menu along its edge split into halves, the items of its top half, or [NOT_SPLIT].
    val menuTopItems: Int = NOT_SPLIT,
  )

  /** Receives the stages and the end of a slide. */
  interface Listener {
    /**
     * A finger landed at [edge], where a slide in may start. Not reported when only slides along
     * the edge may start there.
     */
    fun onEdgeTouched(edge: Edge)

    /** The slide took over the touch. No other gesture or touch exploration may use it. */
    fun onEdgeSwipeStarted(edge: Edge)

    /**
     * The slide moved from [previousStage] to [stage]. Stage 0 is back at the edge, where lifting
     * cancels the slide.
     */
    fun onEdgeSwipeStage(edge: Edge, stage: Int, previousStage: Int)

    /**
     * The finger is sliding up or down the left or right edge, which scrolls the app: pass the rest
     * of the touch to the app.
     */
    fun onEdgeScroll(edge: Edge)

    /** The finger lifted at [stage], or at 0 when it was slid back to the edge. */
    fun onEdgeSwipeEnded(edge: Edge, stage: Int)

    /**
     * The finger moved to [item] of the menu along [edge], from [previousItem], counting from 0 at
     * the top or the left, or at [edge] for a menu that goes in from the edge. [NO_ITEM] is away from the menu, where
     * lifting does nothing. The first report, when the menu takes over the touch, has [NO_ITEM] as
     * [previousItem].
     */
    fun onEdgeMenuItem(edge: MenuEdge, item: Int, previousItem: Int)

    /**
     * The finger lifted on [item] of the menu along [edge], or the menu ended with [NO_ITEM] away
     * from the edge or when a second finger landed.
     */
    fun onEdgeMenuEnded(edge: MenuEdge, item: Int)
  }

  private enum class State {
    IDLE,
    // The touch started at an edge, and the slide may still start.
    POSSIBLE,
    // The slide owns the touch.
    ACTIVE,
    // The slide was cancelled after it took over; the rest of the touch is ignored.
    CANCELLED,
    // Not an edge slide.
    REJECTED,
    // The slide scrolls the app; the rest of the touch is the app's.
    SCROLLING,
  }

  private var state = State.IDLE
  private var edge = Edge.BOTTOM
  private var pointerId = INVALID_ID
  private var startX = 0f
  private var startY = 0f
  private var startTime = 0L
  // Where the menu measures movement away from the edge from: where the finger landed, or, for a
  // finger reported at the screen's edge, where it is first reported off it.
  private var menuStartX = 0f
  private var menuStartY = 0f
  // Where a menu that goes in from its edge measures moving across the slide from: the finger's
  // place along the edge when the menu took over.
  private var menuLine = 0f
  // The farthest the finger has gone toward a slide's first stage, and when it last went
  // [STILL_SLOP_DIVISOR] of a slop farther. A finger that stops short of the first stage is left
  // to touch exploration.
  private var progress = 0f
  private var progressTime = 0L
  private var stage = 0
  private var stages = emptyList<Int>()
  // The slides the touch may still become, first the one that wins when two reach their first
  // stage together.
  private val candidates = mutableListOf<Candidate>()
  // The menu the slide goes through, while it owns the touch, with its item count and the item the
  // finger is on.
  private var menuEdge: MenuEdge? = null
  private var menuItems = 0
  private var menuOffset = 0
  private var menuTopItems = NOT_SPLIT
  private var menuItem = NO_ITEM
  private var screenWidth = 0f
  private var screenHeight = 0f

  /** Whether a slide owns the current touch. */
  val isActive: Boolean
    get() = state == State.ACTIVE || state == State.CANCELLED

  /** Whether the touch started at an edge and may still become a slide. */
  val isPossible: Boolean
    get() = state == State.POSSIBLE

  /** Forgets the current touch. */
  fun clear() {
    state = State.IDLE
    pointerId = INVALID_ID
    progress = 0f
    stage = 0
    stages = emptyList()
    candidates.clear()
    menuEdge = null
    menuItems = 0
    menuOffset = 0
    menuTopItems = NOT_SPLIT
    menuItem = NO_ITEM
  }

  /**
   * Processes a motion event. Returns true if the event belongs to an edge slide and must not be
   * handled as anything else.
   *
   * @param screenWidth the width of the screen, in the event's coordinates
   * @param screenHeight the height of the screen, in the event's coordinates
   */
  fun onMotionEvent(event: MotionEvent, screenWidth: Int, screenHeight: Int): Boolean {
    when (event.actionMasked) {
      MotionEvent.ACTION_DOWN -> {
        clear()
        startTracking(event, screenWidth, screenHeight)
      }
      MotionEvent.ACTION_POINTER_DOWN ->
        when (state) {
          State.POSSIBLE -> state = State.REJECTED
          State.ACTIVE -> {
            // A second finger is not part of the slide: cancel it, and keep the rest of the
            // touch from becoming another gesture.
            debugLog("cancelled by a second finger")
            state = State.CANCELLED
            endSlide(lifted = false)
          }
          else -> {}
        }
      MotionEvent.ACTION_MOVE ->
        when (state) {
          State.POSSIBLE -> {
            onPossibleMove(event)
            if (state == State.SCROLLING) {
              return true
            }
          }
          State.ACTIVE -> onActiveMove(event)
          else -> {}
        }
      MotionEvent.ACTION_UP -> {
        val wasActive = state == State.ACTIVE
        val owned = isActive
        if (wasActive) {
          debugLog("ended at stage $stage, menu item $menuItem")
          endSlide(lifted = true)
        }
        clear()
        return owned
      }
      MotionEvent.ACTION_CANCEL -> {
        val owned = isActive
        if (state == State.ACTIVE) {
          endSlide(lifted = false)
        }
        clear()
        return owned
      }
      else -> {}
    }
    return isActive
  }

  /** Reports the end of the active slide: lifted where it is, or cancelled. */
  private fun endSlide(lifted: Boolean) {
    val menu = menuEdge
    if (menu != null) {
      listener.onEdgeMenuEnded(menu, if (lifted) menuItem else NO_ITEM)
    } else {
      listener.onEdgeSwipeEnded(edge, if (lifted) stage else 0)
    }
  }

  private fun startTracking(event: MotionEvent, screenWidth: Int, screenHeight: Int) {
    val x = event.x
    val y = event.y
    val bottom = y >= screenHeight - edgeZonePx
    val top = !bottom && y <= edgeZonePx
    val left = x <= edgeZonePx
    val right = !left && x >= screenWidth - edgeZonePx
    this.screenWidth = screenWidth.toFloat()
    this.screenHeight = screenHeight.toFloat()
    val sideEdge =
      when {
        left -> MenuEdge.LEFT
        right -> MenuEdge.RIGHT
        else -> null
      }
    val endEdge =
      when {
        bottom -> MenuEdge.BOTTOM
        top -> MenuEdge.TOP
        else -> null
      }
    // An edge that is a menu has no slides along it, not even from its corners, or, for a menu that
    // goes in from the edge, no slides in from it.
    var sideMenuItems = sideEdge?.let(menuItemCount) ?: 0
    val sideSlidesIn = sideEdge != null && sideMenuItems > 0 && menuSlidesIn(sideEdge)
    val sideTopItems =
      if (sideEdge != null && sideMenuItems > 0) {
        menuTopHalfItems(sideEdge).takeIf { it in 0..sideMenuItems } ?: NOT_SPLIT
      } else {
        NOT_SPLIT
      }
    // A menu that goes in from a split edge has the items of the half the touch lands on; on a half
    // without items, the edge is no menu for the touch.
    var sideOffset = 0
    var sideAlongTopItems = NOT_SPLIT
    if (sideTopItems != NOT_SPLIT) {
      if (!sideSlidesIn) {
        sideAlongTopItems = sideTopItems
      } else if (y < screenHeight / 2f) {
        sideMenuItems = sideTopItems
      } else {
        sideOffset = sideTopItems
        sideMenuItems -= sideTopItems
      }
    }
    val endMenuItems = endEdge?.let(menuItemCount) ?: 0
    val endSlidesIn = endEdge != null && endMenuItems > 0 && menuSlidesIn(endEdge)
    // In a corner, the top or bottom edge comes first, then slides in before slides along.
    val edges =
      listOfNotNull(
        when {
          bottom -> Edge.BOTTOM
          top -> if (x < screenWidth / 2f) Edge.TOP_LEFT else Edge.TOP_RIGHT
          else -> null
        },
        when {
          left -> if (y < screenHeight / 2f) Edge.LEFT_TOP else Edge.LEFT_BOTTOM
          right -> if (y < screenHeight / 2f) Edge.RIGHT_TOP else Edge.RIGHT_BOTTOM
          else -> null
        },
      ) +
        when {
          bottom -> listOf(Edge.ALONG_BOTTOM_LEFT, Edge.ALONG_BOTTOM_RIGHT)
          top -> listOf(Edge.ALONG_TOP_LEFT, Edge.ALONG_TOP_RIGHT)
          else -> emptyList()
        } +
        when {
          left -> listOf(Edge.ALONG_LEFT_UP, Edge.ALONG_LEFT_DOWN)
          right -> listOf(Edge.ALONG_RIGHT_UP, Edge.ALONG_RIGHT_DOWN)
          else -> emptyList()
        }
    for (candidate in edges) {
      val sideMenuSlide = if (sideSlidesIn) candidate.inFromSideEdge() else candidate.alongSideEdge()
      if (sideMenuItems > 0 && sideMenuSlide) {
        // Like scrolling, the menu along a side edge is only away from the corners, which belong to
        // the top and bottom edges. The menu that goes in starts wherever the slide in does.
        if (sideSlidesIn || (!top && !bottom)) {
          candidates.add(
            Candidate(
              candidate,
              listOf(1),
              menu = sideEdge,
              menuItems = sideMenuItems,
              menuOffset = sideOffset,
              menuTopItems = sideAlongTopItems,
            )
          )
        }
        continue
      }
      val endMenuSlide = if (endSlidesIn) candidate.inFromEndEdge() else candidate.alongEndEdge()
      if (endMenuItems > 0 && endMenuSlide) {
        // Like scrolling, the menu along the top or bottom edge starts from the corners too.
        candidates.add(Candidate(candidate, listOf(1), menu = endEdge, menuItems = endMenuItems))
        continue
      }
      // Slides up and down a side edge scroll only away from the corners, which belong to the top
      // and bottom edges.
      if (
        candidate.along &&
          (!candidate.alongSideEdge() || (!top && !bottom)) &&
          edgeScrolls(candidate)
      ) {
        candidates.add(Candidate(candidate, listOf(1), scroll = true))
        continue
      }
      val lastStage = if (candidate.along) 1 else stageDistancesPx.size
      val candidateStages = edgeStages(candidate).filter { it in 1..lastStage }
      if (candidateStages.isNotEmpty()) {
        candidates.add(Candidate(candidate, candidateStages))
      }
    }
    if (candidates.isEmpty()) {
      state = State.REJECTED
      return
    }
    edge = candidates.first().edge
    pointerId = event.getPointerId(0)
    startX = x
    startY = y
    menuStartX = x
    menuStartY = y
    startTime = event.eventTime
    progressTime = startTime
    state = State.POSSIBLE
    debugLog("possible: start=(${x.toInt()},${y.toInt()}) screen=${screenWidth}x$screenHeight")
    candidates.firstOrNull { !it.edge.along }?.let { listener.onEdgeTouched(it.edge) }
  }

  /**
   * The time, in [MotionEvent.getEventTime] terms, at which [rejectIfStalled] rejects the touch if
   * it is still possible and has not moved on.
   */
  fun stallTime(): Long = minOf(progressTime + STILL_MILLIS, startTime + maxStartMillis())

  /** The time from the touch by which the slide must reach its first stage. */
  private fun maxStartMillis(): Long =
    if (candidates.any { it.stages.first() != 1 }) MAX_LONG_START_MILLIS else MAX_START_MILLIS

  /**
   * Rejects a possible slide that has not gone on toward a first stage for [STILL_MILLIS], or not
   * reached the edge's first stage in time, at [now].
   */
  fun rejectIfStalled(now: Long) {
    if (state != State.POSSIBLE) {
      return
    }
    if (now - startTime > maxStartMillis()) {
      debugLog("rejected, too slow")
      state = State.REJECTED
    } else if (now - progressTime >= STILL_MILLIS) {
      debugLog("rejected, stopped ${now - progressTime} ms at ${progress.toInt()} px")
      state = State.REJECTED
    }
  }

  /**
   * How far the finger has moved from the start in the direction of [slide]: inward for a slide in
   * from an edge, or along the edge. Negative is the opposite way.
   */
  private fun forward(slide: Edge, x: Float, y: Float): Float =
    when (slide) {
      Edge.BOTTOM,
      Edge.ALONG_LEFT_UP,
      Edge.ALONG_RIGHT_UP -> startY - y
      Edge.TOP_LEFT,
      Edge.TOP_RIGHT,
      Edge.ALONG_LEFT_DOWN,
      Edge.ALONG_RIGHT_DOWN -> y - startY
      Edge.LEFT_TOP,
      Edge.LEFT_BOTTOM,
      Edge.ALONG_TOP_RIGHT,
      Edge.ALONG_BOTTOM_RIGHT -> x - startX
      Edge.RIGHT_TOP,
      Edge.RIGHT_BOTTOM,
      Edge.ALONG_TOP_LEFT,
      Edge.ALONG_BOTTOM_LEFT -> startX - x
    }

  /** How far the finger has moved across the direction of [slide]. */
  private fun sideways(slide: Edge, x: Float, y: Float): Float =
    when (slide) {
      Edge.BOTTOM,
      Edge.TOP_LEFT,
      Edge.TOP_RIGHT,
      Edge.ALONG_LEFT_UP,
      Edge.ALONG_LEFT_DOWN,
      Edge.ALONG_RIGHT_UP,
      Edge.ALONG_RIGHT_DOWN -> abs(x - startX)
      Edge.LEFT_TOP,
      Edge.LEFT_BOTTOM,
      Edge.RIGHT_TOP,
      Edge.RIGHT_BOTTOM,
      Edge.ALONG_TOP_LEFT,
      Edge.ALONG_TOP_RIGHT,
      Edge.ALONG_BOTTOM_LEFT,
      Edge.ALONG_BOTTOM_RIGHT -> abs(y - startY)
    }

  private fun onPossibleMove(event: MotionEvent) {
    val index = event.findPointerIndex(pointerId)
    if (event.pointerCount != 1 || index < 0) {
      state = State.REJECTED
      return
    }
    val x = event.getX(index)
    val y = event.getY(index)
    // A finger partly off the screen jumps in from the screen's edge once enough of it is on the
    // screen; that jump is not movement away from the edge.
    if (menuStartX < 1f || menuStartX > screenWidth - 2f) {
      menuStartX = x
    }
    if (menuStartY < 1f || menuStartY > screenHeight - 2f) {
      menuStartY = y
    }
    var started: Candidate? = null
    var farthest = 0f
    val iterator = candidates.iterator()
    while (iterator.hasNext()) {
      val candidate = iterator.next()
      val forward = forward(candidate.edge, x, y)
      val sideways = sideways(candidate.edge, x, y)
      val maxRatio = if (candidate.edge.along) MAX_ALONG_SIDEWAYS_RATIO else MAX_SIDEWAYS_RATIO
      val menu = candidate.menu
      val wrongWay =
        if (menu != null && candidate.edge.along) {
          // Without the allowance for a finger still reported at the edge, so that a slide in at
          // an angle is not the menu. A menu that goes in goes as the slide in it replaces.
          val away = if (menu.side) abs(x - menuStartX) else abs(y - menuStartY)
          forward < -slopPx || (away > slopPx && away > forward * maxRatio)
        } else {
          forward < -slopPx ||
            (sideways > slopPx * SIDEWAYS_SLOP_FACTOR && sideways > forward * maxRatio)
        }
      if (wrongWay) {
        debugLog(
          "${candidate.edge.name} rejected, wrong direction:" +
            " start=(${startX.toInt()},${startY.toInt()})" +
            " forward=${forward.toInt()} sideways=${sideways.toInt()} slop=${slopPx.toInt()}"
        )
        iterator.remove()
        continue
      }
      farthest = maxOf(farthest, forward)
      val firstStage =
        if (candidate.scroll) {
          slopPx
        } else {
          stageDistancesPx[candidate.stages.first() - 1]
        }
      if (started == null && forward >= firstStage) {
        started = candidate
      }
    }
    if (candidates.isEmpty()) {
      state = State.REJECTED
      return
    }
    if (farthest >= progress + slopPx / STILL_SLOP_DIVISOR) {
      progress = farthest
      progressTime = event.eventTime
    }
    rejectIfStalled(event.eventTime)
    if (state != State.POSSIBLE || started == null) {
      return
    }
    if (started.scroll) {
      edge = started.edge
      debugLog("scrolling the app")
      state = State.SCROLLING
      listener.onEdgeScroll(edge)
      return
    }
    edge = started.edge
    stages = started.stages
    menuEdge = started.menu
    menuItems = started.menuItems
    menuOffset = started.menuOffset
    menuTopItems = started.menuTopItems
    menuLine = if (started.menu?.side == false) x else y
    debugLog(if (menuEdge != null) "started the menu" else "started")
    state = State.ACTIVE
    listener.onEdgeSwipeStarted(edge)
    if (menuEdge != null) {
      updateMenuItem(x, y)
    } else {
      updateStage(forward(edge, x, y))
    }
  }

  private fun onActiveMove(event: MotionEvent) {
    val index = event.findPointerIndex(pointerId)
    if (index < 0) {
      return
    }
    if (menuEdge != null) {
      updateMenuItem(event.getX(index), event.getY(index))
    } else {
      updateStage(forward(edge, event.getX(index), event.getY(index)))
    }
  }

  /**
   * Returns the menu item level with ([x], [y]): the edge's length divided equally among the items,
   * from the top or the left. [NO_ITEM] once the finger is more than [MENU_ZONE_FACTOR] menu zones
   * from the edge. A menu that goes in from its edge is the same turned a quarter: the screen's width
   * or height beyond the first stage, from its edge ([horizontalMenuItem]), and across the slide from
   * where it took over.
   */
  private fun menuItemAt(x: Float, y: Float): Int {
    val menu = menuEdge ?: return NO_ITEM
    val fromEdge =
      when (menu) {
        MenuEdge.LEFT -> x
        MenuEdge.RIGHT -> screenWidth - x
        MenuEdge.TOP -> y
        MenuEdge.BOTTOM -> screenHeight - y
      }
    val along = if (menu.side) y else x
    val length = if (menu.side) screenHeight else screenWidth
    if (!edge.along) {
      if (abs(along - menuLine) > menuZonePx * MENU_ZONE_FACTOR) {
        return NO_ITEM
      }
      val across = if (menu.side) screenWidth else screenHeight
      val item = horizontalMenuItem(fromEdge, menuItems, across, stageDistancesPx[0])
      return if (item == NO_ITEM) NO_ITEM else menuOffset + item
    }
    if (fromEdge > menuZonePx * MENU_ZONE_FACTOR) {
      return NO_ITEM
    }
    return alongMenuItem(along, length, menuItems, menuTopItems)
  }

  private fun updateMenuItem(x: Float, y: Float) {
    val menu = menuEdge ?: return
    val item = menuItemAt(x, y)
    if (item == menuItem) {
      return
    }
    val previous = menuItem
    menuItem = item
    listener.onEdgeMenuItem(menu, item, previous)
  }

  /**
   * Sets how far from an edge of the screen a touch starts to be an edge gesture, [px], and the
   * zone the distance for leaving a menu counts in, [menuPx].
   */
  fun setEdgeZone(px: Float, menuPx: Float = px) {
    edgeZonePx = px
    menuZonePx = menuPx
  }

  /** Sets how far a slide goes in to its [first] stage, and on from there to its [second]. */
  fun setStageDistances(first: Float, second: Float) {
    stageDistancesPx[0] = first
    stageDistancesPx[1] = first + second
  }

  private fun updateStage(forward: Float) {
    var reached = 0
    for (s in stages) {
      if (forward >= stageDistancesPx[s - 1]) reached = s
    }
    if (reached == stage) {
      return
    }
    val previous = stage
    stage = reached
    listener.onEdgeSwipeStage(edge, stage, previous)
  }

  private fun debugLog(message: String) {
    if (GestureLog.enabled) {
      Log.d(DEBUG_TAG, "Edge swipe ${edge.name}: $message")
    }
  }

  companion object {
    private const val INVALID_ID = -1

    /** No menu item: the finger is away from the edge. */
    const val NO_ITEM = -1

    /** A menu not split into a top half and a bottom half. */
    const val NOT_SPLIT = -1

    /**
     * The item, of [items], of a menu along an edge [length] long, at [along] from the top or the
     * left. The length is divided equally among the items, or, when [topItems] is not [NOT_SPLIT],
     * its first half among the first [topItems] items and its second half among the rest. [NO_ITEM]
     * on a half without items.
     */
    @JvmStatic
    fun alongMenuItem(along: Float, length: Float, items: Int, topItems: Int): Int {
      if (items <= 0 || length <= 0f) {
        return NO_ITEM
      }
      if (topItems == NOT_SPLIT) {
        return (along * items / length).toInt().coerceIn(0, items - 1)
      }
      val half = length / 2f
      val inTop = along < half
      val halfItems = if (inTop) topItems else items - topItems
      if (halfItems <= 0) {
        return NO_ITEM
      }
      val first = if (inTop) 0 else topItems
      val position = if (inTop) along else along - half
      return first + (position * halfItems / half).toInt().coerceIn(0, halfItems - 1)
    }

    /**
     * How many menu zones from its edge the finger may move and stay in a menu. Further in, lifting
     * does nothing.
     */
    private const val MENU_ZONE_FACTOR = 3f

    /**
     * The narrowest zone, in millimetres, for the distances that follow Edge width: leaving a menu,
     * and corners that are the edge width. A narrower edge would leave too little room for them.
     */
    const val MIN_FOLLOWING_ZONE_MM = 5

    /**
     * The item, of [items], of a menu that goes in [width] across the screen, at [fromEdge] from the menu's
     * edge. The width beyond [firstStagePx], where the menu takes over the touch, is divided equally
     * among the items, from the edge, and nearer the edge than that is the first item. [NO_ITEM]
     * when nothing is left beyond the first stage.
     */
    @JvmStatic
    fun horizontalMenuItem(fromEdge: Float, items: Int, width: Float, firstStagePx: Float): Int {
      val length = width - firstStagePx
      if (items <= 0 || length <= 0f) {
        return NO_ITEM
      }
      return ((fromEdge - firstStagePx) * items / length).toInt().coerceIn(0, items - 1)
    }

    /**
     * Where [item] of a menu of [items] across a screen [width] wide begins, from the menu's edge:
     * the inverse of [horizontalMenuItem]. [items] gives where the last item ends.
     */
    @JvmStatic
    fun horizontalMenuItemStart(item: Int, items: Int, width: Float, firstStagePx: Float): Float =
      firstStagePx + (width - firstStagePx) * item / items

    private fun Edge.alongSideEdge(): Boolean =
      this == Edge.ALONG_LEFT_UP ||
        this == Edge.ALONG_LEFT_DOWN ||
        this == Edge.ALONG_RIGHT_UP ||
        this == Edge.ALONG_RIGHT_DOWN

    private fun Edge.alongEndEdge(): Boolean =
      this == Edge.ALONG_TOP_LEFT ||
        this == Edge.ALONG_TOP_RIGHT ||
        this == Edge.ALONG_BOTTOM_LEFT ||
        this == Edge.ALONG_BOTTOM_RIGHT

    private fun Edge.inFromEndEdge(): Boolean =
      this == Edge.BOTTOM || this == Edge.TOP_LEFT || this == Edge.TOP_RIGHT

    private fun Edge.inFromSideEdge(): Boolean =
      this == Edge.LEFT_TOP ||
        this == Edge.LEFT_BOTTOM ||
        this == Edge.RIGHT_TOP ||
        this == Edge.RIGHT_BOTTOM

    /**
     * Time from the touch to the first stage, in milliseconds. A slower slide is left to touch
     * exploration.
     */
    private const val MAX_START_MILLIS = 500L

    /** Time from the touch to stage 2, in milliseconds, for an edge whose first stage it is. */
    private const val MAX_LONG_START_MILLIS = 1000L

    /**
     * Time, in milliseconds, in which a touch at an edge must go on toward a first stage. A touch
     * that stays put, or stops short of the first stage, longer is touch exploration.
     */
    private const val STILL_MILLIS = 200L

    /** A finger has gone on toward a first stage once it is a third of the slop farther. */
    private const val STILL_SLOP_DIVISOR = 3f

    /**
     * How far a slide may move sideways, in slops, before its direction counts. While the finger is
     * still reported at the edge, it can only move sideways.
     */
    private const val SIDEWAYS_SLOP_FACTOR = 3f

    /** How far a slide may move sideways for each pixel inward before the first stage. */
    private const val MAX_SIDEWAYS_RATIO = 1f

    /**
     * How far a slide along an edge may move away from it for each pixel along it before the first
     * stage.
     */
    private const val MAX_ALONG_SIDEWAYS_RATIO = 0.5f

    private const val DEBUG_TAG = "SandFlyGesture"
  }
}
