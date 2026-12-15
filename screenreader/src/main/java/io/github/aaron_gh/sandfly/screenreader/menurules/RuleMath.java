/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.screenreader.menurules;

import android.content.Context;
import android.view.Menu;
import androidx.annotation.StringRes;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.SandFlyService;
import io.github.aaron_gh.sandfly.screenreader.contextmenu.ContextMenu;
import io.github.aaron_gh.sandfly.screenreader.contextmenu.ContextMenuItem;
import io.github.aaron_gh.sandfly.screenreader.contextmenu.ContextMenuItem.DeferredType;
import io.github.aaron_gh.sandfly.screenreader.math.ChartReading;
import io.github.aaron_gh.sandfly.screenreader.math.MathExplorer;
import io.github.aaron_gh.sandfly.screenreader.math.MathReading;
import io.github.aaron_gh.sandfly.utils.ClipboardHistory;
import io.github.aaron_gh.sandfly.utils.chart.Chart;
import io.github.aaron_gh.sandfly.utils.math.LatexWriter;
import io.github.aaron_gh.sandfly.utils.math.MathNode;
import io.github.aaron_gh.sandfly.utils.math.NemethWriter;
import io.github.aaron_gh.sandfly.utils.math.UnicodeMathWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * Math and science, in the SandFly menu when the focused item has math or a DNA, RNA or protein
 * sequence: Explore math or Explore sequence, and copying the math as LaTeX, Nemeth braille or
 * plain text.
 */
public class RuleMath extends NodeMenuRule {

  public RuleMath() {
    super(
        R.string.pref_show_context_menu_math_setting_key,
        R.bool.pref_show_context_menu_math_default);
  }

  @Override
  public boolean accept(Context context, AccessibilityNodeInfoCompat node) {
    // The SandFly menu asks every rule: a node it can't read leaves this item out, not the menu.
    try {
      return MathReading.mathOf(node) != null
          || MathReading.sequenceOf(node) != null
          || hasChart(node);
    } catch (RuntimeException e) {
      return false;
    }
  }

  /**
   * A chart: data on screen, an image named as a chart, such as "Bar chart of sales", or a chart
   * an app draws, such as "Chart, Blood oxygen" in Samsung Health.
   */
  private static boolean hasChart(AccessibilityNodeInfoCompat node) {
    if (ChartReading.chartOf(node) != null) {
      return true;
    }
    CharSequence label = node.getContentDescription();
    return (ChartReading.isImage(node)
            && label != null
            && Chart.Companion.kindIn(label.toString()) != Chart.Kind.UNKNOWN)
        || ChartReading.isAppChart(node);
  }

  @Override
  public List<ContextMenuItem> getMenuItemsForNode(
      Context context, AccessibilityNodeInfoCompat node, boolean includeAncestors) {
    List<ContextMenuItem> items = new ArrayList<>();
    MathNode math = MathReading.mathOf(node);
    if (hasChart(node)) {
      ContextMenuItem chart =
          ContextMenu.createMenuItem(
              context,
              Menu.NONE,
              R.id.math_explore_chart_menu,
              Menu.NONE,
              context.getString(R.string.math_explore_chart));
      chart.setOnMenuItemClickListener(
          clicked -> {
            SandFlyService service = SandFlyService.getInstance();
            return service != null && MathExplorer.startChart(service, node);
          });
      chart.setDeferredType(DeferredType.WINDOWS_STABLE);
      items.add(chart);
    }
    if (math == null && MathReading.sequenceOf(node) == null) {
      return items;
    }
    ContextMenuItem explore =
        ContextMenu.createMenuItem(
            context,
            Menu.NONE,
            R.id.math_explore_menu,
            Menu.NONE,
            context.getString(math != null ? R.string.math_explore : R.string.math_explore_sequence));
    explore.setOnMenuItemClickListener(
        clicked -> {
          SandFlyService service = SandFlyService.getInstance();
          return service != null && MathExplorer.start(service, node);
        });
    // The explorer speaks once the menu has closed and focus is back on the item.
    explore.setDeferredType(DeferredType.WINDOWS_STABLE);
    items.add(explore);
    if (math == null) {
      return items;
    }
    items.add(
        copyItem(
            context,
            R.id.math_copy_latex_menu,
            R.string.math_copy_latex,
            math,
            LatexWriter.INSTANCE::write));
    items.add(
        copyItem(
            context,
            R.id.math_copy_nemeth_menu,
            R.string.math_copy_nemeth,
            math,
            NemethWriter.INSTANCE::write));
    items.add(
        copyItem(
            context,
            R.id.math_copy_text_menu,
            R.string.math_copy_text,
            math,
            UnicodeMathWriter.INSTANCE::write));
    return items;
  }

  private static ContextMenuItem copyItem(
      Context context,
      int id,
      @StringRes int title,
      MathNode math,
      Function<MathNode, String> writer) {
    ContextMenuItem item =
        ContextMenu.createMenuItem(context, Menu.NONE, id, Menu.NONE, context.getString(title));
    item.setOnMenuItemClickListener(
        clicked -> {
          ClipboardHistory.copy(context, writer.apply(math));
          return true;
        });
    return item;
  }

  @Override
  CharSequence getUserFriendlyMenuName(Context context) {
    return context.getString(R.string.math_menu);
  }

  @Override
  boolean isSubMenu() {
    return true;
  }
}
