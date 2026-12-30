// GigaAM v3 and v4 speech recognition on ggml, for Dictate.
//
// Adapted from src/gigaam.h and src/gigaam.cpp of CrispASR
// (https://github.com/CrispStrobe/CrispASR, commits f5f0e210 and fe9de1e0), MIT License, in
// LICENSE beside this file. Reads the GGUF files of https://huggingface.co/cstr/gigaam-v3-GGUF
// and https://huggingface.co/cstr/gigaam-v4-GGUF: a rotary Conformer (v3) or Zapformer (v4)
// encoder with a CTC or RNN-T head, and a character or SentencePiece vocabulary.

#pragma once

#include <stdbool.h>

#ifdef __cplusplus
extern "C" {
#endif

struct gigaam_context;

/** Returns true to stop a transcription. */
typedef bool (*gigaam_abort_callback)(void* data);

/** Loads the model in the GGUF file at [path], or returns NULL. */
struct gigaam_context* gigaam_init_from_file(const char* path);

void gigaam_free(struct gigaam_context* ctx);

/**
 * The text spoken in [samples], 16 kHz mono audio from -1 to 1, as malloc'd UTF-8, or NULL when it
 * failed, was stopped by [abort], or [n_samples] is more than 30 seconds: the encoder attends to
 * all of it at once.
 */
char* gigaam_transcribe(struct gigaam_context* ctx, const float* samples, int n_samples,
                        int n_threads, gigaam_abort_callback abort, void* abort_data);

#ifdef __cplusplus
}
#endif
