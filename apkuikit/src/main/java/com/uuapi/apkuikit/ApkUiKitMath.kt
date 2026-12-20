package com.uuapi.apkuikit

/**
 * Clamps a unit-range public API argument to [0, 1].
 *
 * `Float.coerceIn` keeps NaN unchanged because both boundary comparisons are false. Public
 * composables therefore normalise non-finite values to [fallback] before clamping so a single
 * bad argument cannot leak NaN into alpha, gradients or shader parameters.
 */
internal fun Float.safeUnit(fallback: Float): Float =
    (if (isFinite()) this else fallback).coerceIn(0f, 1f)
