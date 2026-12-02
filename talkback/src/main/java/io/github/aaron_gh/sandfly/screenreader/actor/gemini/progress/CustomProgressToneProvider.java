package io.github.aaron_gh.sandfly.screenreader.actor.gemini.progress;

import io.github.aaron_gh.sandfly.screenreader.Feedback;

/**
 * Provides sounds for a progress indication. Replace the implementation with your own sound files.
 */
public class CustomProgressToneProvider implements ProgressToneProvider {

  @Override
  public InfiniteIterator<Tone> getNextToneGroup() {
    // TODO: You should replace this with your own earcon sound file
    return () -> new Tone(Feedback.speech("Working..."), 1000);
  }
}
