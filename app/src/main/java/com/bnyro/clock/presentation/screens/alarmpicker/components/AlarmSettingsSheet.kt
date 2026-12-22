package com.bnyro.clock.presentation.screens.alarmpicker.components
import com.bnyro.clock.ui.theme.resolveLabelColor
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Label
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Snooze
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.bnyro.clock.R
import com.bnyro.clock.domain.model.Alarm
import com.bnyro.clock.domain.model.PickerStyle
import com.bnyro.clock.domain.model.RepeatUnit
import com.bnyro.clock.presentation.components.LabelColorPreference
import com.bnyro.clock.presentation.components.DialogButton
import com.bnyro.clock.presentation.components.DialogButtonStyle
import com.bnyro.clock.presentation.components.InfoButton
import com.bnyro.clock.presentation.components.ScrollPickerDialog
import com.bnyro.clock.presentation.components.SwitchItem
import com.bnyro.clock.presentation.components.SwitchWithDivider
import com.bnyro.clock.presentation.features.RingtonePickerDialog
import com.bnyro.clock.presentation.features.VibrationPatternPickerDialog
import com.bnyro.clock.presentation.screens.alarm.components.AlarmPickerSelector
import com.bnyro.clock.util.Preferences
import com.bnyro.clock.util.TimeHelper
import com.bnyro.clock.social.domain.SharedSoundProgress
import com.bnyro.clock.social.domain.SocialGroup
import com.bnyro.clock.social.domain.AlarmTimeBasis
import java.time.ZoneId

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlarmPicker(
    currentAlarm: Alarm,
    advanced: Boolean,
    groups: List<SocialGroup>,
    currentGroupId: String?,
    canSave: Boolean = true,
    canUploadSharedSounds: Boolean = false,
    canUseAdvancedGroupTiming: Boolean = false,
    canUseHourlyGroupRecurrence: Boolean = false,
    busy: Boolean = false,
    soundProgress: SharedSoundProgress? = null,
    onSave: (Alarm, String?) -> Unit,
    onDelete: ((Alarm) -> Unit)? = null,
    onCancel: () -> Unit
) {
    var showRingtoneDialog by remember { mutableStateOf(false) }
    var showSnoozeDialog by remember { mutableStateOf(false) }
    var showSnoozeLimitDialog by remember { mutableStateOf(false) }
    var showAutoSnoozeDialog by remember { mutableStateOf(false) }
    var showAutoSnoozeLimitDialog by remember { mutableStateOf(false) }
    var showTimeoutDialog by remember { mutableStateOf(false) }
    var showVibrationDialog by remember { mutableStateOf(false) }
    var wannadeletequestion by remember { mutableStateOf(false) }

    var labelColor by remember { mutableIntStateOf(currentAlarm.labelColor) }
    var label by remember { mutableStateOf(currentAlarm.label ?: "") }

    val isNewAlarm = currentAlarm.id == 0L
    val chosenDays = remember {
        (if (isNewAlarm) listOf(0, 1, 2, 3, 4, 5, 6) else currentAlarm.days).toMutableStateList()
    }
    var vibrationEnabled by remember {
        mutableStateOf(currentAlarm.vibrate)
    }
    var vibrationPattern by remember {
        mutableStateOf(currentAlarm.vibrationPattern)
    }
    var vibrationPatternName by remember {
        mutableStateOf(currentAlarm.vibrationPatternName)
    }
    val defaultSoundUri = remember {
        Preferences.instance.getString(Preferences.defaultAlarmSoundUriKey, null)
    }
    val defaultSoundName = remember {
        Preferences.instance.getString(Preferences.defaultAlarmSoundNameKey, null)
    }
    var soundName by remember {
        mutableStateOf(currentAlarm.soundName ?: if (isNewAlarm) defaultSoundName else null)
    }
    var soundUri by remember {
        mutableStateOf(currentAlarm.soundUri ?: if (isNewAlarm) defaultSoundUri else null)
    }
    val displaySoundName = soundName ?: defaultSoundName ?: stringResource(R.string.default_sound)

    var startDate by remember { mutableLongStateOf(currentAlarm.startDate) }
    var startWithLaterOffset by remember { mutableStateOf(currentAlarm.startWithLaterOffset) }
    var repeatDuration by remember { mutableStateOf(currentAlarm.repeatDuration) }
    var repeatDurationUnit by remember { mutableStateOf(currentAlarm.repeatDurationUnit) }
    var repeatInterval by remember { mutableIntStateOf(currentAlarm.repeatInterval) }
    var repeatUnit by remember { mutableStateOf(currentAlarm.repeatUnit) }
    var repeatAnchor by remember { mutableStateOf(currentAlarm.repeatAnchor) }
    var endDate by remember { mutableStateOf(currentAlarm.endDate) }
    var endOccurrences by remember { mutableStateOf(currentAlarm.endOccurrences) }

    var snoozeMinutes by remember { mutableIntStateOf(currentAlarm.snoozeMinutes) }
    var snoozeEnabled by remember { mutableStateOf(currentAlarm.snoozeEnabled) }
    var snoozeLimitEnabled by remember { mutableStateOf(currentAlarm.snoozeLimit > 0) }
    var snoozeLimit by remember { mutableIntStateOf(currentAlarm.snoozeLimit.coerceAtLeast(1)) }
    var timeoutMinutes by remember { mutableIntStateOf(currentAlarm.timeoutMinutes) }
    var soundEnabled by remember { mutableStateOf(currentAlarm.soundEnabled) }
    var selectedGroupId by remember { mutableStateOf(currentGroupId) }
    var groupMenuExpanded by remember { mutableStateOf(false) }
    val timingEditable = selectedGroupId == null || canUseAdvancedGroupTiming
    val availableRepeatUnits = if (selectedGroupId == null || canUseHourlyGroupRecurrence) {
        RepeatUnit.entries
    } else {
        RepeatUnit.entries.filter { it != RepeatUnit.HOUR }
    }
    val repetitionTimeZone = groups.firstOrNull {
        it.id == selectedGroupId && it.alarmTimeBasis == AlarmTimeBasis.GROUP_TIME_ZONE
    }?.alarmTimeZone?.let(ZoneId::of) ?: ZoneId.systemDefault()
    var autoSnoozeEnabled by remember { mutableStateOf(currentAlarm.autoSnoozeEnabled) }
    var autoSnoozeMinutes by remember { mutableIntStateOf(currentAlarm.autoSnoozeMinutes) }
    var autoSnoozeLimitEnabled by remember { mutableStateOf(currentAlarm.autoSnoozeLimit > 0) }
    var autoSnoozeLimit by remember { mutableIntStateOf(currentAlarm.autoSnoozeLimit.coerceAtLeast(1)) }

    val initialTime = remember { TimeHelper.millisToTime(currentAlarm.time) }
    var hours by remember { mutableIntStateOf(initialTime.hours) }
    var minutes by remember { mutableIntStateOf(initialTime.minutes) }

    val scrollState = rememberScrollState()

    val pickerStyle = remember {
        PickerStyle.valueOf(
            Preferences.instance.getString(
                Preferences.alarmPickerStyleKey,
                PickerStyle.WHEEL.name
            ) ?: PickerStyle.WHEEL.name
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(horizontal = 8.dp, vertical = 16.dp)
    ) {
        Column(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            AlarmPickerSelector(
                pickerStyle = pickerStyle,
                initialHours = hours,
                initialMinutes = minutes,
                isEditing = currentAlarm.id != 0L,
                enabled = canSave,
                onHoursChanged = {
                    if (hours != it) {
                        hours = it
                        startWithLaterOffset = false
                    }
                },
                onMinutesChanged = {
                    if (minutes != it) {
                        minutes = it
                        startWithLaterOffset = false
                    }
                }
            )
            Spacer(modifier = Modifier.height(16.dp))

            ExposedDropdownMenuBox(
                expanded = groupMenuExpanded,
                onExpandedChange = {
                    if (isNewAlarm && canSave) groupMenuExpanded = !groupMenuExpanded
                }
            ) {
                OutlinedTextField(
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                    value = groups.firstOrNull { it.id == selectedGroupId }?.name
                        ?: stringResource(R.string.personal_alarm),
                    onValueChange = {},
                    readOnly = true,
                    enabled = isNewAlarm && canSave,
                    label = { Text(stringResource(R.string.alarm_group)) },
                    trailingIcon = {
                        if (isNewAlarm) ExposedDropdownMenuDefaults.TrailingIcon(groupMenuExpanded)
                    }
                )
                ExposedDropdownMenu(
                    expanded = groupMenuExpanded,
                    onDismissRequest = { groupMenuExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.personal_alarm)) },
                        onClick = {
                            selectedGroupId = null
                            groupMenuExpanded = false
                        }
                    )
                    groups.forEach { group ->
                        DropdownMenuItem(
                            text = { Text(group.name) },
                            onClick = {
                                selectedGroupId = group.id
                                if (!canUploadSharedSounds) {
                                    soundName = null
                                    soundUri = null
                                }
                                groupMenuExpanded = false
                            }
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))

            Column {
                RecurrencePicker(
                    advanced = advanced,
                    time = (hours * 60 + minutes) * 60_000L,
                    startDate = startDate,
                    startWithLaterOffset = startWithLaterOffset,
                    repeatDuration = repeatDuration,
                    repeatDurationUnit = repeatDurationUnit,
                    repeatInterval = repeatInterval,
                    repeatUnit = repeatUnit,
                    repeatAnchor = repeatAnchor,
                    chosenDays = chosenDays,
                    endDate = endDate,
                    endOccurrences = endOccurrences,
                    enabled = canSave,
                    timeZone = repetitionTimeZone,
                    repeatUnits = availableRepeatUnits,
                    onStartDateChange = {
                        if (startDate != it) {
                            startDate = it
                            startWithLaterOffset = false
                        }
                    },
                    onRepeatDurationChange = { duration, unit ->
                        repeatDuration = duration
                        repeatDurationUnit = unit
                    },
                    onRepeatIntervalChange = { repeatInterval = it },
                    onRepeatUnitChange = {
                        if (repeatUnit != it) {
                            repeatUnit = it
                            startWithLaterOffset = false
                        }
                        if (it == RepeatUnit.HOUR) repeatDuration = null
                    },
                    onRepeatAnchorChange = { repeatAnchor = it },
                    onEndChange = { newEndDate, newEndOccurrences ->
                        endDate = newEndDate
                        endOccurrences = newEndOccurrences
                    }
                )
                if (selectedGroupId != null && repeatUnit == RepeatUnit.HOUR) {
                    Text(
                        text = stringResource(
                            if (canUseHourlyGroupRecurrence) R.string.shared_hourly_alarm_info
                            else R.string.shared_hourly_alarm_unavailable
                        ),
                        modifier = Modifier.padding(horizontal = 8.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(
                    modifier = Modifier.padding(8.dp, 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        modifier = Modifier.fillMaxWidth(),
                        value = label,
                        enabled = canSave,
                        onValueChange = {
                            label = it
                        },
                        label = {
                            Text(text = stringResource(id = R.string.alarm_name))
                        },
                        singleLine = false,
                        maxLines = 3,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Default
                        ),
                        leadingIcon = {
                            Icon(imageVector = Icons.AutoMirrored.Outlined.Label, contentDescription = null, tint = resolveLabelColor(labelColor))
                        }
                    )
                }
                LabelColorPreference(color = labelColor, onColorSelected = { labelColor = it })
                if (timingEditable) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = canSave) { showTimeoutDialog = true }
                            .padding(8.dp, 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Timer,
                            contentDescription = null,
                            modifier = Modifier.padding(start = 8.dp, end = 16.dp).size(24.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = stringResource(R.string.timeout_after),
                                    style = MaterialTheme.typography.titleLarge,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                InfoButton(
                                    title = stringResource(R.string.timeout_after),
                                    modifier = Modifier.height(with(LocalDensity.current) {
                                        MaterialTheme.typography.titleLarge.lineHeight.toDp()
                                    })
                                ) {
                                    Text(text = stringResource(R.string.alarm_timeout_info))
                                }
                            }
                            Text(
                                text = pluralStringResource(
                                    R.plurals.duration_minutes,
                                    timeoutMinutes,
                                    timeoutMinutes
                                ),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
                SwitchWithDivider(
                    title = stringResource(R.string.sound),
                    description = displaySoundName,
                    isChecked = soundEnabled,
                    enabled = canSave,
                    selectionEnabled = canSave &&
                        (selectedGroupId == null || canUploadSharedSounds),
                    icon = Icons.Rounded.Alarm,
                    onClick = {
                        showRingtoneDialog = true
                    },
                    onChecked = {
                        soundEnabled = it
                        if (it && selectedGroupId != null && !canUploadSharedSounds) {
                            soundName = null
                            soundUri = null
                        }
                    }
                )
                val vibrationPatternNameDisplay =
                    if (vibrationPatternName == "Default") {
                        stringResource(R.string.default_vibration_pattern)
                    } else {
                        vibrationPatternName
                    }

                SwitchWithDivider(
                    title = stringResource(R.string.vibrate),
                    description = stringResource(
                        id = R.string.vibration_pattern,
                        vibrationPatternNameDisplay
                    ),
                    isChecked = vibrationEnabled,
                    enabled = canSave,
                    icon = Icons.Rounded.Vibration,
                    onClick = {
                        showVibrationDialog = true
                    },
                    onChecked = { newValue ->
                        vibrationEnabled = newValue
                    }
                )
                SwitchWithDivider(
                    title = stringResource(R.string.snooze),
                    description = with(snoozeMinutes) {
                        pluralStringResource(
                            id = R.plurals.duration_minutes,
                            count = this,
                            this
                        )
                    },
                    isChecked = snoozeEnabled,
                    enabled = canSave,
                    icon = Icons.Rounded.Snooze,
                    onClick = {
                        showSnoozeDialog = true
                    },
                    onChecked = {
                        snoozeEnabled = it
                    }
                )
                SwitchWithDivider(
                    title = stringResource(R.string.snooze_limit),
                    info = stringResource(R.string.snooze_limit_info),
                    description = if (snoozeLimitEnabled) {
                        pluralStringResource(R.plurals.snooze_limit_count, snoozeLimit, snoozeLimit)
                    } else {
                        stringResource(R.string.snooze_unlimited)
                    },
                    isChecked = snoozeLimitEnabled,
                    enabled = canSave && snoozeEnabled,
                    selectionEnabled = canSave && snoozeEnabled && snoozeLimitEnabled,
                    icon = Icons.Rounded.Snooze,
                    onClick = { showSnoozeLimitDialog = true },
                    onChecked = { snoozeLimitEnabled = it }
                )
                if (timingEditable) {
                    SwitchWithDivider(
                        title = stringResource(R.string.auto_snooze),
                        enabled = canSave,
                        description = pluralStringResource(
                            R.plurals.duration_minutes,
                            autoSnoozeMinutes,
                            autoSnoozeMinutes
                        ),
                        info = stringResource(R.string.auto_snooze_info),
                        isChecked = autoSnoozeEnabled,
                        icon = Icons.Rounded.Replay,
                        onClick = { showAutoSnoozeDialog = true },
                        onChecked = { autoSnoozeEnabled = it }
                    )
                }
                if (timingEditable && autoSnoozeEnabled && selectedGroupId == null) {
                    SwitchWithDivider(
                        title = stringResource(R.string.auto_snooze_limit_title),
                        enabled = canSave,
                        description = if (autoSnoozeLimitEnabled) {
                            pluralStringResource(R.plurals.auto_snooze_limit, autoSnoozeLimit, autoSnoozeLimit)
                        } else {
                            stringResource(R.string.auto_snooze_unlimited)
                        },
                        isChecked = autoSnoozeLimitEnabled,
                        icon = Icons.Rounded.Replay,
                        onClick = { showAutoSnoozeLimitDialog = true },
                        onChecked = { autoSnoozeLimitEnabled = it }
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!isNewAlarm && onDelete != null) {
                FilledTonalButton(
                    onClick = { wannadeletequestion = true },
                    enabled = canSave && !busy,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text(text = stringResource(R.string.delete))
                }
            }
            Spacer(modifier = Modifier.weight(1f))
            OutlinedButton(onClick = { onCancel.invoke() }, enabled = !busy) {
                Text(text = stringResource(id = android.R.string.cancel))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Button(
                enabled = canSave && !busy && repeatUnit in availableRepeatUnits,
                onClick = {
                val isOneTimeScheduled = !advanced && chosenDays.isNotEmpty() && repeatInterval == 0

                val alarm =
                    currentAlarm.copy(
                        time = (hours * 60 + minutes) * 60 * 1000L,
                        labelColor = labelColor,
                        label = label.takeIf { l -> l.isNotBlank() },
                        days = chosenDays.sorted(),
                        vibrate = vibrationEnabled,
                        soundName = soundName,
                        soundUri = soundUri,
                        snoozeEnabled = snoozeEnabled,
                        snoozeMinutes = snoozeMinutes,
                        snoozeLimit = if (snoozeLimitEnabled) snoozeLimit else 0,
                        timeoutMinutes = if (timingEditable) timeoutMinutes else 10,
                        soundEnabled = soundEnabled,
                        autoSnoozeEnabled = timingEditable && autoSnoozeEnabled,
                        autoSnoozeMinutes = autoSnoozeMinutes,
                        autoSnoozeLimit = if (selectedGroupId == null && autoSnoozeLimitEnabled) autoSnoozeLimit else 0,
                        vibrationPattern = vibrationPattern,
                        vibrationPatternName = vibrationPatternName,
                        startDate = startDate,
                        startWithLaterOffset = startWithLaterOffset,
                        repeatDuration = repeatDuration,
                        repeatDurationUnit = repeatDurationUnit,
                        repeatInterval = if (isOneTimeScheduled) 0 else repeatInterval,
                        repeatUnit = repeatUnit,
                        repeatAnchor = repeatAnchor,
                        endDate = if (isOneTimeScheduled) null else endDate,
                        endOccurrences = if (isOneTimeScheduled) 1 else endOccurrences,
                        advanced = advanced
                    )
                    onSave(alarm, selectedGroupId)
                }
            ) {
                if (busy) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(text = stringResource(R.string.save))
                }
            }
        }

        soundProgress?.let { progress ->
            Spacer(modifier = Modifier.height(16.dp))
            val fraction = when (progress) {
                is SharedSoundProgress.Processing -> progress.fraction
                is SharedSoundProgress.Uploading -> progress.fraction
                SharedSoundProgress.Preparing, SharedSoundProgress.Finalizing -> null
            }
            if (fraction != null) {
                LinearProgressIndicator(
                    progress = { fraction },
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
        }
    }
    if (showRingtoneDialog) {
        RingtonePickerDialog(onDismissRequest = {
            showRingtoneDialog = false
        }) { title, uri ->
            soundUri = uri?.toString()
            soundName = title
        }
    }
    if (showSnoozeDialog) {
        ScrollPickerDialog(
            onDismissRequest = { showSnoozeDialog = false },
            title = stringResource(R.string.select_snooze_time),
            unit = stringResource(R.string.minutes),
            value = snoozeMinutes,
            maxValue = 120,
            offset = 1,
            label = { it.toString() },
            onValueSet = {
                snoozeMinutes = it
                showSnoozeDialog = false
            }
        )
    }
    if (showSnoozeLimitDialog) {
        ScrollPickerDialog(
            onDismissRequest = { showSnoozeLimitDialog = false },
            title = stringResource(R.string.snooze_limit),
            unit = stringResource(R.string.snoozes_unit),
            value = snoozeLimit,
            maxValue = 100,
            offset = 1,
            label = { it.toString() },
            onValueSet = {
                snoozeLimit = it
                showSnoozeLimitDialog = false
            }
        )
    }
    if (showAutoSnoozeDialog && timingEditable) {
        ScrollPickerDialog(
            onDismissRequest = { showAutoSnoozeDialog = false },
            title = stringResource(R.string.select_auto_snooze_time),
            unit = stringResource(R.string.minutes),
            value = autoSnoozeMinutes,
            maxValue = 120,
            offset = 1,
            label = { it.toString() },
            onValueSet = {
                autoSnoozeMinutes = it
                showAutoSnoozeDialog = false
            }
        )
    }
    if (showAutoSnoozeLimitDialog) {
        ScrollPickerDialog(
            onDismissRequest = { showAutoSnoozeLimitDialog = false },
            title = stringResource(R.string.auto_snooze_limit_title),
            unit = stringResource(R.string.auto_snooze_limit_unit),
            value = autoSnoozeLimit,
            maxValue = 100,
            offset = 1,
            label = { it.toString() },
            onValueSet = {
                autoSnoozeLimit = it
                autoSnoozeLimitEnabled = true
                showAutoSnoozeLimitDialog = false
            }
        )
    }
    if (showTimeoutDialog && timingEditable) {
        ScrollPickerDialog(
            onDismissRequest = { showTimeoutDialog = false },
            title = stringResource(R.string.select_alarm_timeout),
            unit = stringResource(R.string.minutes),
            value = timeoutMinutes,
            maxValue = 120,
            offset = 1,
            label = { it.toString() },
            onValueSet = {
                timeoutMinutes = it
                showTimeoutDialog = false
            }
        )
    }
    if (showVibrationDialog) {
        VibrationPatternPickerDialog(
            onDismissRequest = { showVibrationDialog = false },
            onSelectPattern = {
                vibrationPattern = it.pattern
                vibrationPatternName = it.name
                showVibrationDialog = false
            },
            selectedPattern = vibrationPatternName
        )
    }
    if (wannadeletequestion) {
        AlertDialog(
            onDismissRequest = { wannadeletequestion = false },
            title = {
                Text(text = stringResource(R.string.delete_alarms))
            },
            text = {
                Text(text = stringResource(R.string.irreversible))
            },
            confirmButton = {
                DialogButton(label = R.string.delete, style = DialogButtonStyle.DESTRUCTIVE) {
                    onDelete?.invoke(currentAlarm)
                    wannadeletequestion = false
                }
            },
            dismissButton = {
                DialogButton(label = android.R.string.cancel, style = DialogButtonStyle.SECONDARY) {
                    wannadeletequestion = false
                }
            }
        )
    }
}
