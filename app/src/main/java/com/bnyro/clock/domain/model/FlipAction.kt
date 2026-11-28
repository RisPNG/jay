package com.bnyro.clock.domain.model

import androidx.annotation.StringRes
import com.bnyro.clock.R

enum class FlipAction(@StringRes val resId: Int) {
    DO_NOTHING(R.string.do_nothing),
    SNOOZE(R.string.snooze),
    DISMISS(R.string.dismiss)
}
