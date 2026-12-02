package io.github.aaron_gh.sandfly.screenreader.trainingcommon.content;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.trainingcommon.TrainingIpcClient.ServiceData;

/** A line as a divider. */
public class Divider extends PageContentConfig {

  @Override
  public View createView(
      LayoutInflater inflater, ViewGroup container, Context context, ServiceData data) {
    return inflater.inflate(R.layout.training_divider, container, false);
  }
}
