package com.anindra.messages.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

/** Google-Messages-like customization store. */
class SettingsStore(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    /**
     * True when this package has never been replaced by an update: a fresh
     * install ships the redesigned UI and DM Sans, while an installation that
     * has been updated keeps the defaults it started with. An update must not
     * restyle the app under someone who never touched the setting.
     */
    private val firstInstall: Boolean =
        runCatching {
            val info = context.packageManager.getPackageInfo(context.packageName, 0)
            info.firstInstallTime == info.lastUpdateTime
        }.getOrDefault(false)

    init {
        // Written once, on a fresh install, so a later update keeps the look the
        // user first saw instead of falling back with the package's age.
        seedFontFor(firstInstall, prefs.getString(KEY_FONT_FAMILY, null))?.let {
            prefs.edit().putString(KEY_FONT_FAMILY, it).apply()
        }
    }

    private val _revision = MutableStateFlow(0)
    val revision: StateFlow<Int> = _revision.asStateFlow()
    private val _templatesRevision = MutableStateFlow(0)
    val templatesRevision: StateFlow<Int> = _templatesRevision.asStateFlow()

    companion object {
        private const val PREFS_NAME = "messages_settings"

        const val THEME_SYSTEM = "system"
        const val THEME_LIGHT = "light"
        const val THEME_DARK = "dark"
        const val THEME_AMOLED = "amoled"
        const val THEME_DYNAMIC = "dynamic"

        const val KEY_THEME = "theme_mode"
        const val KEY_CALENDAR = "calendar_system"
        const val KEY_NOTIFICATIONS = "notifications_enabled"
        const val KEY_SOUNDS = "message_sounds_enabled"
        const val KEY_DELIVERY_REPORTS = "delivery_reports_enabled"
        const val KEY_SIM_SUBSCRIPTION_ID = "sim_subscription_id"
        const val KEY_PINNED_ENABLED = "pinned_enabled"
        const val KEY_ARCHIVING_ENABLED = "archiving_enabled"
        const val KEY_ARCHIVE_INBOUND_CHOICE_ASKED = "archive_inbound_choice_asked"
        const val KEY_KEEP_ARCHIVED_ON_INBOUND = "keep_archived_on_inbound"
        const val KEY_SWIPE_ACTIONS_ENABLED = "swipe_actions_enabled"
        const val KEY_BLOCKING_ENABLED = "blocking_enabled"
        const val KEY_RETENTION_TRASH_DAYS = "retention_trash_days"
        const val KEY_RETENTION_SPAM_DAYS = "retention_spam_days"
        const val KEY_RETENTION_ENABLED = "retention_enabled"
        const val KEY_RETENTION_TRASH = "retention_trash"
        const val KEY_RETENTION_KEYWORD = "retention_keyword_messages"
        const val KEY_RETENTION_BLOCKED = "retention_blocked_senders"
        const val KEY_FORWARDING_ENABLED = "forwarding_enabled"
        const val KEY_UNREAD_AT_TOP_ENABLED = "unread_at_top_enabled"
        const val KEY_INBOX_CATEGORIES_ENABLED = "inbox_categories_enabled"
        const val KEY_SCHEDULED_MESSAGES_ENABLED = "scheduled_messages_enabled"
        const val KEY_PINCH_ZOOM = "pinch_zoom_enabled"
        const val KEY_NOTIF_CLEARED_PREFIX = "notif_cleared_"
        const val KEY_BUBBLE_OFF_PREFIX = "bubble_off_"
        const val KEY_DELAYED_SENDING_ENABLED = "delayed_sending_enabled"
        const val KEY_DELAY_SECONDS = "delay_seconds"
        const val KEY_HIGHLIGHT_LINKS = "highlight_links"
        const val KEY_HIDE_LINKS = "hide_links"
        const val KEY_PRIVACY_MODE = "privacy_mode"
        const val KEY_APP_LOCK = "app_lock_enabled"
        const val KEY_FIRST_IMPORT_DONE = "first_import_done"
        const val KEY_PARTICIPANTS_MIGRATED = "participants_migrated"
        const val KEY_ALPHANUMERIC_REPAIR_DONE = "alphanumeric_repair_done"
        const val KEY_FABRICATED_ADDRESS_REPAIR_DONE = "fabricated_address_repair_done"
        const val KEY_GROUP_THREAD_REPAIR_DONE = "group_thread_repair_done"
        const val KEY_PHONE_REGION = "phone_region"
        const val KEY_SEND_SOUND = "send_sound_enabled"
        const val KEY_RECEIVE_SOUND = "receive_sound_enabled"
        const val KEY_NOTIF_ACTION_REPLY = "notif_action_reply"
        const val KEY_NOTIF_ACTION_MARK_READ = "notif_action_mark_read"
        const val KEY_NOTIF_ACTION_DELETE = "notif_action_delete"
        const val KEY_BUBBLE_BACK_CLOSES = "bubble_back_closes"
        const val KEY_SUGGESTED_REPLIES = "suggested_replies_enabled"
        const val KEY_SHOW_SIM_INDICATOR = "show_sim_indicator"
        const val KEY_DELIVERY_INDICATOR_STYLE = "delivery_indicator_style"
        const val KEY_BUBBLE_META_DISPLAY = "bubble_meta_display"
        const val KEY_CHAT_WALLPAPER_STYLE = "chat_wallpaper_style"
        const val KEY_AUTO_DELETE_OTP = "auto_delete_otp_enabled"
        const val KEY_QUICK_TEMPLATES = "quick_templates"
        const val KEY_LAST_SYNC_COMPLETED_AT = "last_sync_completed_at"
        const val KEY_SMS_STATUS_BACKFILL_DONE = "sms_status_backfill_done"
        const val KEY_SMS_STATUS_STALE_REPAIR_DONE = "sms_status_stale_repair_done"
        const val KEY_LAST_SMS_SYNC_DATE = "last_sms_sync_date"
        const val KEY_REACTION_CLEANUP_DONE = "reaction_cleanup_done"
        const val KEY_NOTIFICATION_DISPLAY_MODE = "notification_display_mode"
        const val KEY_CONVO_NOTIF_MODE_PREFIX = "convo_notif_mode_"
        const val KEY_CHAT_AUTO_DELETE_PREFIX = "convo_auto_delete_"
        const val KEY_CHAT_AUTO_DELETE_IDS = "convo_auto_delete_ids"
        const val KEY_MESSAGE_REMINDERS = "message_reminders"
        const val KEY_CUSTOM_CATEGORIES = "custom_categories"
        const val KEY_EMOJI_BUTTON = "emoji_button_enabled"
        const val KEY_MMS_ENABLED = "mms_enabled"
        const val KEY_PERMANENT_DELETE = "permanent_delete_enabled"
        const val KEY_PERMANENT_DELETE_WARN = "permanent_delete_warn"
        const val KEY_REVERSE_SWIPE = "reverse_swipe_enabled"
        const val KEY_USE_NEW_UI = "use_new_ui"
        const val KEY_DRAFTS_ENABLED = "drafts_enabled"
        const val KEY_SWIPE_LEFT_ACTION = "swipe_left_action"
        const val KEY_SWIPE_RIGHT_ACTION = "swipe_right_action"
        const val KEY_MSG_SWIPE_ENABLED = "msg_swipe_enabled"
        const val KEY_MSG_SWIPE_LEFT_ACTION = "msg_swipe_left_action"
        const val KEY_MSG_SWIPE_RIGHT_ACTION = "msg_swipe_right_action"
        const val KEY_MSG_SWIPE_HAPTICS = "msg_swipe_haptics"
        const val KEY_MSG_SWIPE_TRAY_TRASH = "msg_swipe_tray_trash"
        const val KEY_MSG_SWIPE_TRAY_FOREVER = "msg_swipe_tray_forever"
        const val KEY_MSG_SWIPE_TRAY_NOTE = "msg_swipe_tray_note"
        const val KEY_ONBOARDING_COMPLETED = "onboarding_completed"
        const val KEY_LINK_WARNING = "link_open_warning_enabled"
        const val KEY_FONT_FAMILY = "font_family"
        const val FONT_SYSTEM = "system"

        /**
         * The font a new installation is seeded with, or null to leave whatever
         * is stored alone. Only a fresh install with no stored choice is
         * seeded: an update must not restyle the app under someone who never
         * touched the setting, and an explicit choice always wins.
         */
        internal fun seedFontFor(freshInstall: Boolean, storedFont: String?): String? =
            if (freshInstall && storedFont == null) FONT_CAIRO else null

        const val FONT_DM_SANS = "dm_sans"
        const val FONT_INTER = "inter"
        const val FONT_FIGTREE = "figtree"
        const val FONT_POPPINS = "poppins"
        const val FONT_CAIRO = "cairo"
        const val FONT_IBM_PLEX_ARABIC = "ibm_plex_arabic"
        const val FONT_TAJAWAL = "tajawal"
        internal val REMOVED_ENGLISH_FONTS = setOf(FONT_DM_SANS, FONT_INTER, FONT_FIGTREE, FONT_POPPINS)
        const val KEY_BLOCKED_KEYWORDS = "blocked_keywords"
        const val KEY_CHAT_ZOOM_PREFIX = "chat_zoom_"
        const val KEY_CHAT_STYLE_OUT_PREFIX = "chat_style_out_"
        const val KEY_CHAT_STYLE_IN_PREFIX = "chat_style_in_"
        const val KEY_CHAT_STYLE_ACCENT_PREFIX = "chat_style_accent_"
        const val KEY_CHAT_STYLE_SHAPE_PREFIX = "chat_style_shape_"
        const val KEY_CHAT_STYLE_GRADIENT_PREFIX = "chat_style_grad_"
        const val KEY_CHAT_STYLE_BORDER_ON_PREFIX = "chat_style_border_on_"
        const val KEY_CHAT_STYLE_BORDER_COLOR_PREFIX = "chat_style_border_color_"
        const val KEY_CHAT_STYLE_TEXT_COLOR_PREFIX = "chat_style_text_color_"
        const val KEY_CHAT_NOTIF_ICON_PREFIX = "chat_notif_icon_"
        const val KEY_CHAT_WP_IMAGE_PREFIX = "chat_wp_img_"
        const val KEY_CHAT_WP_PATTERN_PREFIX = "chat_wp_pat_"
        const val KEY_CHAT_WP_DIM_PREFIX = "chat_wp_dim_"
        const val KEY_CHAT_WP_BLUR_PREFIX = "chat_wp_blur_"
        const val KEY_CHAT_WP_OPACITY_PREFIX = "chat_wp_opacity_"
        const val KEY_CHAT_STYLE_EXT_PREFIX = "chat_style_ext_"
        const val KEY_COPIED_CHAT_STYLE_JSON = "copied_chat_style_json"
        const val KEY_SAVED_CHAT_TEMPLATES = "saved_chat_templates"
        const val KEY_LIST_STYLE_JSON = "list_style_json"
        const val KEY_LIST_STYLE_LIGHT_JSON = "list_style_light_json"
        const val KEY_LIST_STYLE_DARK_JSON = "list_style_dark_json"
        const val KEY_LIST_STYLE_SEPARATE_THEMES = "list_style_separate_themes"
        const val KEY_SAVED_LIST_TEMPLATES = "saved_list_templates"
        const val KEY_MESSAGE_NOTE_PREFIX = "msg_note_"
        const val DEFAULT_CHAT_STYLE_ID = 0L
        const val KEY_AVATAR_SHAPE = "avatar_shape"
        const val KEY_LIST_DENSITY = "list_density"
        const val KEY_PREVIEW_LINES = "preview_lines"
        const val KEY_UNREAD_BADGE_STYLE = "unread_badge_style"
        const val KEY_GRADIENT_BUBBLES = "gradient_bubbles"
        const val KEY_FROSTED_BARS = "frosted_bars"
        const val KEY_FLOATING_DATE_PILL = "floating_date_pill"
        const val KEY_APP_ICON_STYLE = "app_icon_style"
        const val KEY_APP_COLOR_PALETTE = "app_color_palette"
        const val KEY_NUMERAL_STYLE = "numeral_style"
        const val NUMERAL_ENGLISH = "english"
        const val NUMERAL_ARABIC = "arabic"
        const val KEY_GLOBAL_WP_IMAGE = "global_wp_img"
        const val KEY_GLOBAL_WP_PATTERN = "global_wp_pat"
        const val KEY_GLOBAL_WP_DIM = "global_wp_dim"
        const val KEY_GLOBAL_WP_BLUR = "global_wp_blur"
        const val KEY_GLOBAL_WP_OPACITY = "global_wp_opacity"
        const val KEY_BACKUP_TREE_URI = "backup_tree_uri"
        const val KEY_PERIODIC_BACKUP = "periodic_backup_enabled"
        const val KEY_PERIODIC_BACKUP_INTERVAL = "periodic_backup_interval"
        const val KEY_LAST_BACKUP_AT = "last_backup_at"
        const val KEY_LAST_BACKUP_OK = "last_backup_ok"
        const val KEY_LAST_BACKUP_DETAIL = "last_backup_detail"
        const val KEY_A11Y_ENABLED = "a11y_enabled"
        const val KEY_A11Y_FONT_SCALE = "a11y_font_scale"
        const val KEY_A11Y_BOLD = "a11y_bold"
        const val KEY_A11Y_HIGH_CONTRAST = "a11y_high_contrast"
        const val KEY_A11Y_REDUCE_MOTION = "a11y_reduce_motion"
        const val KEY_A11Y_LARGE_TOUCH = "a11y_large_touch"
        const val A11Y_FONT_DEFAULT = 100
        const val A11Y_FONT_MIN = 85
        const val A11Y_FONT_MAX = 130
        const val DEFAULTS_NOTIFICATIONS = true
        const val DEFAULTS_SOUNDS = true
        const val DEFAULTS_DELIVERY = true
        const val DEFAULTS_SIM_SUBSCRIPTION_ID = -1
        const val DEFAULTS_EMOJI_BUTTON = false
        const val DEFAULTS_UNREAD_AT_TOP = false

        /** Per-conversation key holding that chat's zoom (#348). */
        fun chatZoomKey(conversationId: Long): String = "$KEY_CHAT_ZOOM_PREFIX$conversationId"

        /**
         * The calendar dates render in. Read straight from preferences rather
         * than through a store, because every timestamp on every screen asks
         * for it and a store re-reads the package manager on construction.
         * [CalendarSystem.resolve] makes the choice, so the setting, the
         * subtitle and Diagnostics cannot drift apart.
         */
        fun calendarSystemOf(context: Context, locale: Locale = Locale.getDefault()): CalendarSystem =
            CalendarSystem.resolve(storedCalendarOf(sharedPrefs(context)), locale)

        private fun sharedPrefs(context: Context): SharedPreferences =
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        private fun storedCalendarOf(prefs: SharedPreferences): String? =
            prefs.getString(KEY_CALENDAR, CalendarSystem.GREGORIAN.storageValue)
    }

    var themeMode: String
        get() = prefs.getString(KEY_THEME, THEME_LIGHT) ?: THEME_LIGHT
        set(v) { prefs.edit().putString(KEY_THEME, v).apply(); _revision.value++ }

    /**
     * The calendar the user picked (#363), which may be [CalendarSystem.AUTO].
     * [calendarSystem] is what that choice actually renders as.
     */
    var calendarChoice: CalendarSystem
        get() = CalendarSystem.fromStorage(storedCalendarOf(prefs))
        set(v) { prefs.edit().putString(KEY_CALENDAR, v.storageValue).apply(); _revision.value++ }

    /** The calendar dates render in; never [CalendarSystem.AUTO]. */
    val calendarSystem: CalendarSystem
        get() = CalendarSystem.resolve(storedCalendarOf(prefs), Locale.getDefault())

    var notificationsEnabled: Boolean
        get() = prefs.getBoolean(KEY_NOTIFICATIONS, DEFAULTS_NOTIFICATIONS)
        set(v) { prefs.edit().putBoolean(KEY_NOTIFICATIONS, v).apply(); _revision.value++ }

    var soundsEnabled: Boolean
        get() = prefs.getBoolean(KEY_SOUNDS, DEFAULTS_SOUNDS)
        set(v) { prefs.edit().putBoolean(KEY_SOUNDS, v).apply(); _revision.value++ }

    var deliveryReportsEnabled: Boolean
        get() = prefs.getBoolean(KEY_DELIVERY_REPORTS, DEFAULTS_DELIVERY)
        set(v) { prefs.edit().putBoolean(KEY_DELIVERY_REPORTS, v).apply(); _revision.value++ }

    var deliveryIndicatorStyle: DeliveryIndicatorStyle
        get() = DeliveryIndicatorStyle.fromStorage(
            prefs.getString(KEY_DELIVERY_INDICATOR_STYLE, DeliveryIndicatorStyle.TEXT.storageValue)
        )
        set(v) { prefs.edit().putString(KEY_DELIVERY_INDICATOR_STYLE, v.storageValue).apply(); _revision.value++ }

    var bubbleMetaDisplay: BubbleMetaDisplay
        get() = BubbleMetaDisplay.fromStorage(
            prefs.getString(KEY_BUBBLE_META_DISPLAY, BubbleMetaDisplay.TIME_AND_STATUS.storageValue)
        )
        set(v) { prefs.edit().putString(KEY_BUBBLE_META_DISPLAY, v.storageValue).apply(); _revision.value++ }

    var chatWallpaperStyle: ChatWallpaperStyle
        get() = ChatWallpaperStyle.fromStorage(
            prefs.getString(KEY_CHAT_WALLPAPER_STYLE, ChatWallpaperStyle.PATTERN.storageValue)
        )
        set(v) { prefs.edit().putString(KEY_CHAT_WALLPAPER_STYLE, v.storageValue).apply(); _revision.value++ }

    var autoDeleteOtpEnabled: Boolean
        get() = prefs.getBoolean(KEY_AUTO_DELETE_OTP, false)
        set(v) { prefs.edit().putBoolean(KEY_AUTO_DELETE_OTP, v).apply(); _revision.value++ }

    var quickTemplates: List<String>
        get() = QuickTemplates.decode(prefs.getString(KEY_QUICK_TEMPLATES, null))
        set(v) { prefs.edit().putString(KEY_QUICK_TEMPLATES, QuickTemplates.encode(v)).apply(); _revision.value++ }

    var lastSyncCompletedAt: Long
        get() = prefs.getLong(KEY_LAST_SYNC_COMPLETED_AT, 0L)
        set(v) { prefs.edit().putLong(KEY_LAST_SYNC_COMPLETED_AT, v).apply(); _revision.value++ }

    var smsStatusBackfillDone: Boolean
        get() = prefs.getBoolean(KEY_SMS_STATUS_BACKFILL_DONE, false)
        set(v) { prefs.edit().putBoolean(KEY_SMS_STATUS_BACKFILL_DONE, v).apply() }

    var staleFailedRepairDone: Boolean
        get() = prefs.getBoolean(KEY_SMS_STATUS_STALE_REPAIR_DONE, false)
        set(v) { prefs.edit().putBoolean(KEY_SMS_STATUS_STALE_REPAIR_DONE, v).apply() }

    var lastSmsSyncDate: Long
        get() = prefs.getLong(KEY_LAST_SMS_SYNC_DATE, 0L)
        set(v) { prefs.edit().putLong(KEY_LAST_SMS_SYNC_DATE, v).apply() }

    var reactionCleanupDone: Boolean
        get() = prefs.getBoolean(KEY_REACTION_CLEANUP_DONE, false)
        set(v) { prefs.edit().putBoolean(KEY_REACTION_CLEANUP_DONE, v).apply() }

    var notificationDisplayMode: NotificationDisplayMode
        get() = NotificationDisplayMode.fromStorage(
            prefs.getString(KEY_NOTIFICATION_DISPLAY_MODE, NotificationDisplayMode.SENDER_AND_BODY.storageValue)
        )
        set(v) {
            prefs.edit().putString(KEY_NOTIFICATION_DISPLAY_MODE, v.storageValue).apply()
            _revision.value++
        }

    fun notificationDisplayModeFor(conversationId: Long): NotificationDisplayMode? =
        prefs.getString(KEY_CONVO_NOTIF_MODE_PREFIX + conversationId, null)
            ?.let { NotificationDisplayMode.fromStorageOrNull(it) }

    fun setNotificationDisplayModeFor(conversationId: Long, mode: NotificationDisplayMode?) {
        val edit = prefs.edit()
        if (mode == null) {
            edit.remove(KEY_CONVO_NOTIF_MODE_PREFIX + conversationId)
        } else {
            edit.putString(KEY_CONVO_NOTIF_MODE_PREFIX + conversationId, mode.storageValue)
        }
        edit.apply()
        _revision.value++
    }

    fun chatAutoDeleteFor(conversationId: Long): ChatAutoDeleteConfig =
        ChatAutoDeleteConfig.decode(prefs.getString(KEY_CHAT_AUTO_DELETE_PREFIX + conversationId, null))

    fun setChatAutoDeleteFor(
        conversationId: Long,
        duration: ChatAutoDeleteDuration,
        action: ChatAutoDeleteAction,
        now: Long = System.currentTimeMillis()
    ) {
        val current = chatAutoDeleteFor(conversationId)
        val updated = ChatAutoDeleteConfig.next(current, duration, action, now)
        val ids = (prefs.getStringSet(KEY_CHAT_AUTO_DELETE_IDS, emptySet()) ?: emptySet()).toMutableSet()
        val edit = prefs.edit()
        if (!updated.isEnabled) {
            edit.remove(KEY_CHAT_AUTO_DELETE_PREFIX + conversationId)
            ids.remove(conversationId.toString())
        } else {
            edit.putString(KEY_CHAT_AUTO_DELETE_PREFIX + conversationId, updated.encode())
            ids.add(conversationId.toString())
        }
        edit.putStringSet(KEY_CHAT_AUTO_DELETE_IDS, ids).apply()
        _revision.value++
    }

    fun activeChatAutoDeleteConfigs(): Map<Long, ChatAutoDeleteConfig> {
        val ids = prefs.getStringSet(KEY_CHAT_AUTO_DELETE_IDS, emptySet()) ?: emptySet()
        if (ids.isEmpty()) return emptyMap()
        val out = LinkedHashMap<Long, ChatAutoDeleteConfig>(ids.size)
        for (rawId in ids) {
            val id = rawId.toLongOrNull() ?: continue
            val config = chatAutoDeleteFor(id)
            if (config.isEnabled) out[id] = config
        }
        return out
    }

    fun hasActiveChatAutoDelete(): Boolean = activeChatAutoDeleteConfigs().isNotEmpty()

    var simSubscriptionId: Int
        get() = prefs.getInt(KEY_SIM_SUBSCRIPTION_ID, DEFAULTS_SIM_SUBSCRIPTION_ID)
        set(v) { prefs.edit().putInt(KEY_SIM_SUBSCRIPTION_ID, v).apply(); _revision.value++ }

    var firstImportDone: Boolean
        get() = prefs.getBoolean(KEY_FIRST_IMPORT_DONE, false)
        set(v) { prefs.edit().putBoolean(KEY_FIRST_IMPORT_DONE, v).apply(); _revision.value++ }

    var participantsMigrated: Boolean
        get() = prefs.getBoolean(KEY_PARTICIPANTS_MIGRATED, false)
        set(v) { prefs.edit().putBoolean(KEY_PARTICIPANTS_MIGRATED, v).apply() }

    var alphanumericRepairDone: Boolean
        get() = prefs.getBoolean(KEY_ALPHANUMERIC_REPAIR_DONE, false)
        set(v) { prefs.edit().putBoolean(KEY_ALPHANUMERIC_REPAIR_DONE, v).apply() }

    var fabricatedAddressRepairDone: Boolean
        get() = prefs.getBoolean(KEY_FABRICATED_ADDRESS_REPAIR_DONE, false)
        set(v) { prefs.edit().putBoolean(KEY_FABRICATED_ADDRESS_REPAIR_DONE, v).apply() }

    /**
     * One-shot: MMS imported before #448 are filed by sender, so a group's
     * messages sit in each member's private chat until they are re-filed.
     */
    var groupThreadRepairDone: Boolean
        get() = prefs.getBoolean(KEY_GROUP_THREAD_REPAIR_DONE, false)
        set(v) { prefs.edit().putBoolean(KEY_GROUP_THREAD_REPAIR_DONE, v).apply() }

    var phoneRegion: String
        get() = prefs.getString(KEY_PHONE_REGION, "") ?: ""
        set(v) { prefs.edit().putString(KEY_PHONE_REGION, v).apply() }

    var pinnedEnabled: Boolean
        get() = prefs.getBoolean(KEY_PINNED_ENABLED, true)
        set(v) { prefs.edit().putBoolean(KEY_PINNED_ENABLED, v).apply(); _revision.value++ }

    var archivingEnabled: Boolean
        get() = prefs.getBoolean(KEY_ARCHIVING_ENABLED, true)
        set(v) { prefs.edit().putBoolean(KEY_ARCHIVING_ENABLED, v).apply(); _revision.value++ }

    var blockingEnabled: Boolean
        get() = prefs.getBoolean(KEY_BLOCKING_ENABLED, true)
        set(v) { prefs.edit().putBoolean(KEY_BLOCKING_ENABLED, v).apply(); _revision.value++ }

    var retentionTrashDays: Int
        get() = RetentionPolicy.normalizedDays(
            prefs.getInt(KEY_RETENTION_TRASH_DAYS, RetentionPolicy.DEFAULT_DAYS)
        )
        set(v) {
            prefs.edit().putInt(KEY_RETENTION_TRASH_DAYS, RetentionPolicy.normalizedDays(v)).apply()
            _revision.value++
        }

    /** Covers both Spam & Blocked buckets, which are one folder. */
    var retentionSpamDays: Int
        get() = RetentionPolicy.normalizedDays(
            prefs.getInt(KEY_RETENTION_SPAM_DAYS, RetentionPolicy.DEFAULT_DAYS)
        )
        set(v) {
            prefs.edit().putInt(KEY_RETENTION_SPAM_DAYS, RetentionPolicy.normalizedDays(v)).apply()
            _revision.value++
        }

    var retentionEnabled: Boolean
        get() = prefs.getBoolean(KEY_RETENTION_ENABLED, false)
        set(v) { prefs.edit().putBoolean(KEY_RETENTION_ENABLED, v).apply(); _revision.value++ }

    var retentionTrash: Boolean
        get() = prefs.getBoolean(KEY_RETENTION_TRASH, false)
        set(v) { prefs.edit().putBoolean(KEY_RETENTION_TRASH, v).apply(); _revision.value++ }

    var retentionKeywordMessages: Boolean
        get() = prefs.getBoolean(KEY_RETENTION_KEYWORD, false)
        set(v) { prefs.edit().putBoolean(KEY_RETENTION_KEYWORD, v).apply(); _revision.value++ }

    var retentionBlockedSenders: Boolean
        get() = prefs.getBoolean(KEY_RETENTION_BLOCKED, false)
        set(v) { prefs.edit().putBoolean(KEY_RETENTION_BLOCKED, v).apply(); _revision.value++ }

    var forwardingEnabled: Boolean
        get() = prefs.getBoolean(KEY_FORWARDING_ENABLED, true)
        set(v) { prefs.edit().putBoolean(KEY_FORWARDING_ENABLED, v).apply(); _revision.value++ }

    /**
     * Which settings/chat surface to render. Fresh installs start on the
     * redesigned screens; the pre-redesign views under `ui/legacy` stay
     * reachable through this switch. Both read the same store, so data stays in
     * sync either way.
     */
    var useNewUi: Boolean
        get() = prefs.getBoolean(KEY_USE_NEW_UI, true)
        set(_) { prefs.edit().putBoolean(KEY_USE_NEW_UI, true).apply(); _revision.value++ }

    /** Legacy chat surfaces still gate on this. */
    var draftsEnabled: Boolean
        get() = prefs.getBoolean(KEY_DRAFTS_ENABLED, true)
        set(v) { prefs.edit().putBoolean(KEY_DRAFTS_ENABLED, v).apply(); _revision.value++ }

    /**
     * The legacy master "swipe actions" switch.
     *
     * It is a view over the per-direction actions — the single source of truth —
     * so the legacy and the new settings cannot disagree. Off turns both
     * directions off; on restores the pre-per-direction pair, honouring the
     * legacy reverse setting.
     */
    var swipeActionsEnabled: Boolean
        get() = SwipeAction.anyEnabled(swipeLeftAction, swipeRightAction)
        set(v) {
            val (left, right) = SwipeAction.legacyPair(v, reverseSwipeEnabled)
            swipeLeftAction = left
            swipeRightAction = right
        }

    var reverseSwipeEnabled: Boolean
        get() = prefs.getBoolean(KEY_REVERSE_SWIPE, false)
        set(v) { prefs.edit().putBoolean(KEY_REVERSE_SWIPE, v).apply(); _revision.value++ }

    var unreadAtTopEnabled: Boolean
        get() = prefs.getBoolean(KEY_UNREAD_AT_TOP_ENABLED, DEFAULTS_UNREAD_AT_TOP)
        set(v) { prefs.edit().putBoolean(KEY_UNREAD_AT_TOP_ENABLED, v).apply(); _revision.value++ }

    /** Whether the main screen may offer its category tabs at all. */
    var inboxCategoriesEnabled: Boolean
        get() = prefs.getBoolean(KEY_INBOX_CATEGORIES_ENABLED, true)
        set(v) { prefs.edit().putBoolean(KEY_INBOX_CATEGORIES_ENABLED, v).apply(); _revision.value++ }

    /**
     * Whether pinching a chat scales its text (#348). On by default, and
     * off means the gesture is not installed at all, so a two-finger drag
     * scrolls like any other drag.
     */
    /**
     * The newest message timestamp the user has already dealt with for this
     * conversation: they either dismissed its notification or read it.
     *
     * A boot or an app update re-posts unread conversations so the launcher
     * badge survives, but without this it also resurrects notifications the user
     * swiped away — the #345 follow-up reported exactly that.
     */
    fun notifClearedUpTo(conversationId: Long): Long =
        prefs.getLong(KEY_NOTIF_CLEARED_PREFIX + conversationId, 0L)

    fun markNotifCleared(conversationId: Long, upTo: Long) {
        if (upTo <= notifClearedUpTo(conversationId)) return
        prefs.edit().putLong(KEY_NOTIF_CLEARED_PREFIX + conversationId, upTo).apply()
    }

    /** Whether this conversation's notifications may float as a bubble. */
    fun bubblesFor(conversationId: Long): Boolean =
        !prefs.getBoolean(KEY_BUBBLE_OFF_PREFIX + conversationId, false)

    fun setBubblesFor(conversationId: Long, enabled: Boolean) {
        prefs.edit().putBoolean(KEY_BUBBLE_OFF_PREFIX + conversationId, !enabled).apply()
        _revision.value++
    }

    var pinchZoomEnabled: Boolean
        get() = prefs.getBoolean(KEY_PINCH_ZOOM, true)
        set(v) { prefs.edit().putBoolean(KEY_PINCH_ZOOM, v).apply(); _revision.value++ }

    var scheduledMessagesEnabled: Boolean
        get() = prefs.getBoolean(KEY_SCHEDULED_MESSAGES_ENABLED, true)
        set(v) { prefs.edit().putBoolean(KEY_SCHEDULED_MESSAGES_ENABLED, v).apply(); _revision.value++ }

    var delayedSendingEnabled: Boolean
        get() = prefs.getBoolean(KEY_DELAYED_SENDING_ENABLED, false)
        set(v) { prefs.edit().putBoolean(KEY_DELAYED_SENDING_ENABLED, v).apply(); _revision.value++ }

    var highlightLinks: Boolean
        get() = prefs.getBoolean(KEY_HIGHLIGHT_LINKS, true)
        set(v) {
            val editor = prefs.edit().putBoolean(KEY_HIGHLIGHT_LINKS, v)
            if (!v) editor.putBoolean(KEY_LINK_WARNING, false)
            editor.apply()
            _revision.value++
        }

    var hideLinks: Boolean
        get() = prefs.getBoolean(KEY_HIDE_LINKS, false)
        set(v) {
            val editor = prefs.edit().putBoolean(KEY_HIDE_LINKS, v)
            if (v) {
                editor.putBoolean(KEY_HIGHLIGHT_LINKS, false)
                editor.putBoolean(KEY_LINK_WARNING, false)
            }
            editor.apply()
            _revision.value++
        }

    var privacyModeEnabled: Boolean
        get() = prefs.getBoolean(KEY_PRIVACY_MODE, false)
        set(v) { prefs.edit().putBoolean(KEY_PRIVACY_MODE, v).apply(); _revision.value++ }

    var appLockEnabled: Boolean
        get() = prefs.getBoolean(KEY_APP_LOCK, false)
        set(v) { prefs.edit().putBoolean(KEY_APP_LOCK, v).apply(); _revision.value++ }

    var delaySeconds: Int
        get() = prefs.getInt(KEY_DELAY_SECONDS, 3)
        set(v) { prefs.edit().putInt(KEY_DELAY_SECONDS, v).apply(); _revision.value++ }

    var sendSoundEnabled: Boolean
        get() = prefs.getBoolean(KEY_SEND_SOUND, DEFAULTS_SOUNDS)
        set(v) { prefs.edit().putBoolean(KEY_SEND_SOUND, v).apply(); _revision.value++ }

    var receiveSoundEnabled: Boolean
        get() = prefs.getBoolean(KEY_RECEIVE_SOUND, DEFAULTS_SOUNDS)
        set(v) { prefs.edit().putBoolean(KEY_RECEIVE_SOUND, v).apply(); _revision.value++ }

    /** Which actions an incoming-message notification offers. All on by default. */
    var notifActionReply: Boolean
        get() = prefs.getBoolean(KEY_NOTIF_ACTION_REPLY, true)
        set(v) { prefs.edit().putBoolean(KEY_NOTIF_ACTION_REPLY, v).apply(); _revision.value++ }

    var notifActionMarkRead: Boolean
        get() = prefs.getBoolean(KEY_NOTIF_ACTION_MARK_READ, true)
        set(v) { prefs.edit().putBoolean(KEY_NOTIF_ACTION_MARK_READ, v).apply(); _revision.value++ }

    var notifActionDelete: Boolean
        get() = prefs.getBoolean(KEY_NOTIF_ACTION_DELETE, true)
        set(v) { prefs.edit().putBoolean(KEY_NOTIF_ACTION_DELETE, v).apply(); _revision.value++ }

    /**
     * Whether Back closes a conversation bubble (#354 follow-up). Off by
     * default: Back inside a bubble returns to the conversation list and leaves
     * the bubble on screen, because closing the chat is what the bubble exists
     * to avoid. Turning it on restores the plain "Back dismisses it" behaviour.
     */
    var bubbleBackCloses: Boolean
        get() = prefs.getBoolean(KEY_BUBBLE_BACK_CLOSES, false)
        set(v) { prefs.edit().putBoolean(KEY_BUBBLE_BACK_CLOSES, v).apply(); _revision.value++ }

    /**
     * One-tap replies above the composer and on the notification (#483). Off by
     * default: a wrong suggestion is worse than none, so the chips are opt-in
     * from Notifications settings, and off removes both places at once.
     */
    var suggestedRepliesEnabled: Boolean
        get() = false
        set(_) { prefs.edit().putBoolean(KEY_SUGGESTED_REPLIES, false).apply(); _revision.value++ }

    var showSimIndicator: Boolean
        get() = prefs.getBoolean(KEY_SHOW_SIM_INDICATOR, true)
        set(v) { prefs.edit().putBoolean(KEY_SHOW_SIM_INDICATOR, v).apply(); _revision.value++ }

    var emojiButtonEnabled: Boolean
        get() = prefs.getBoolean(KEY_EMOJI_BUTTON, DEFAULTS_EMOJI_BUTTON)
        set(v) { prefs.edit().putBoolean(KEY_EMOJI_BUTTON, v).apply(); _revision.value++ }

    /** SMS-only app: MMS sending and background polling stay off. */
    var mmsEnabled: Boolean
        get() = false
        set(_) { prefs.edit().putBoolean(KEY_MMS_ENABLED, false).apply(); _revision.value++ }

    var permanentDeleteEnabled: Boolean
        get() = prefs.getBoolean(KEY_PERMANENT_DELETE, false)
        set(v) { prefs.edit().putBoolean(KEY_PERMANENT_DELETE, v).apply(); _revision.value++ }

    var permanentDeleteWarn: Boolean
        get() = prefs.getBoolean(KEY_PERMANENT_DELETE_WARN, true)
        set(v) { prefs.edit().putBoolean(KEY_PERMANENT_DELETE_WARN, v).apply(); _revision.value++ }

    val archiveInboundChoiceAsked: Boolean
        get() = prefs.getBoolean(KEY_ARCHIVE_INBOUND_CHOICE_ASKED, false)

    val keepArchivedOnInbound: Boolean
        get() = prefs.getBoolean(KEY_KEEP_ARCHIVED_ON_INBOUND, false)

    fun saveArchiveInboundChoice(keepArchived: Boolean) {
        prefs.edit()
            .putBoolean(KEY_ARCHIVE_INBOUND_CHOICE_ASKED, true)
            .putBoolean(KEY_KEEP_ARCHIVED_ON_INBOUND, keepArchived)
            .apply()
        _revision.value++
    }

    /**
     * Left/right swipe actions. The first read on an install that predates these
     * keys derives them from `swipe_actions_enabled` + `reverse_swipe_enabled`,
     * so upgrading users keep the behaviour they had.
     */
    var swipeLeftAction: SwipeAction
        get() = prefs.getInt(KEY_SWIPE_LEFT_ACTION, -1).takeIf { it >= 0 }?.let(SwipeAction::fromStorage)
            ?: migrateSwipeActions().first
        set(v) { prefs.edit().putInt(KEY_SWIPE_LEFT_ACTION, v.storageValue).apply(); _revision.value++ }

    var swipeRightAction: SwipeAction
        get() = prefs.getInt(KEY_SWIPE_RIGHT_ACTION, -1).takeIf { it >= 0 }?.let(SwipeAction::fromStorage)
            ?: migrateSwipeActions().second
        set(v) { prefs.edit().putInt(KEY_SWIPE_RIGHT_ACTION, v.storageValue).apply(); _revision.value++ }

    /** Writes the derived pair once, then the getters read the new keys. */
    private fun migrateSwipeActions(): Pair<SwipeAction, SwipeAction> {
        val (left, right) = SwipeAction.legacyPair(
            enabled = prefs.getBoolean(KEY_SWIPE_ACTIONS_ENABLED, false),
            reverse = prefs.getBoolean(KEY_REVERSE_SWIPE, false)
        )
        prefs.edit()
            .putInt(KEY_SWIPE_LEFT_ACTION, left.storageValue)
            .putInt(KEY_SWIPE_RIGHT_ACTION, right.storageValue)
            .apply()
        return left to right
    }

    /** Master toggle for swipe gestures inside a conversation. Enabled by default. */
    var messageSwipeEnabled: Boolean
        get() = prefs.getBoolean(KEY_MSG_SWIPE_ENABLED, true)
        set(v) { prefs.edit().putBoolean(KEY_MSG_SWIPE_ENABLED, v).apply(); _revision.value++ }

    /** Physical left swipe inside chat; defaults to Note / Trash / Delete forever tray. */
    var messageSwipeLeftAction: MessageSwipeAction
        get() = MessageSwipeAction.fromStorage(
            prefs.getInt(KEY_MSG_SWIPE_LEFT_ACTION, MessageSwipeAction.DEFAULT_LEFT.storageValue),
            MessageSwipeAction.DEFAULT_LEFT
        )
        set(v) { prefs.edit().putInt(KEY_MSG_SWIPE_LEFT_ACTION, v.storageValue).apply(); _revision.value++ }

    /** Physical right swipe inside chat; defaults to Reply. */
    var messageSwipeRightAction: MessageSwipeAction
        get() = MessageSwipeAction.fromStorage(
            prefs.getInt(KEY_MSG_SWIPE_RIGHT_ACTION, MessageSwipeAction.DEFAULT_RIGHT.storageValue),
            MessageSwipeAction.DEFAULT_RIGHT
        )
        set(v) { prefs.edit().putInt(KEY_MSG_SWIPE_RIGHT_ACTION, v.storageValue).apply(); _revision.value++ }

    /** Haptic tick when a message swipe passes the action threshold. */
    var messageSwipeHapticsEnabled: Boolean
        get() = prefs.getBoolean(KEY_MSG_SWIPE_HAPTICS, true)
        set(v) { prefs.edit().putBoolean(KEY_MSG_SWIPE_HAPTICS, v).apply(); _revision.value++ }

    var messageSwipeTrayTrash: Boolean
        get() = prefs.getBoolean(KEY_MSG_SWIPE_TRAY_TRASH, true)
        set(v) { prefs.edit().putBoolean(KEY_MSG_SWIPE_TRAY_TRASH, v).apply(); _revision.value++ }

    var messageSwipeTrayDeleteForever: Boolean
        get() = prefs.getBoolean(KEY_MSG_SWIPE_TRAY_FOREVER, true)
        set(v) { prefs.edit().putBoolean(KEY_MSG_SWIPE_TRAY_FOREVER, v).apply(); _revision.value++ }

    var messageSwipeTrayNote: Boolean
        get() = prefs.getBoolean(KEY_MSG_SWIPE_TRAY_NOTE, true)
        set(v) { prefs.edit().putBoolean(KEY_MSG_SWIPE_TRAY_NOTE, v).apply(); _revision.value++ }

    fun resetMessageSwipeDefaults() {
        prefs.edit()
            .putBoolean(KEY_MSG_SWIPE_ENABLED, true)
            .putInt(KEY_MSG_SWIPE_LEFT_ACTION, MessageSwipeAction.DEFAULT_LEFT.storageValue)
            .putInt(KEY_MSG_SWIPE_RIGHT_ACTION, MessageSwipeAction.DEFAULT_RIGHT.storageValue)
            .putBoolean(KEY_MSG_SWIPE_HAPTICS, true)
            .putBoolean(KEY_MSG_SWIPE_TRAY_TRASH, true)
            .putBoolean(KEY_MSG_SWIPE_TRAY_FOREVER, true)
            .putBoolean(KEY_MSG_SWIPE_TRAY_NOTE, true)
            .apply()
        _revision.value++
    }

    /** False on a fresh install so the first-launch setup wizard is shown once. */
    var onboardingCompleted: Boolean
        get() = prefs.getBoolean(KEY_ONBOARDING_COMPLETED, false)
        set(v) { prefs.edit().putBoolean(KEY_ONBOARDING_COMPLETED, v).apply(); _revision.value++ }

    var linkOpenWarningEnabled: Boolean
        get() = prefs.getBoolean(KEY_LINK_WARNING, true)
        set(v) {
            val enabled = v && highlightLinks && !hideLinks
            prefs.edit().putBoolean(KEY_LINK_WARNING, enabled).apply()
            _revision.value++
        }

    var fontFamily: String
        get() {
            val stored = prefs.getString(KEY_FONT_FAMILY, FONT_CAIRO) ?: FONT_CAIRO
            return if (stored in REMOVED_ENGLISH_FONTS) FONT_CAIRO else stored
        }
        set(v) { prefs.edit().putString(KEY_FONT_FAMILY, v).apply(); _revision.value++ }

    var numeralStyle: String
        get() = prefs.getString(KEY_NUMERAL_STYLE, NUMERAL_ENGLISH) ?: NUMERAL_ENGLISH
        set(v) {
            val normalized = if (v == NUMERAL_ARABIC) NUMERAL_ARABIC else NUMERAL_ENGLISH
            prefs.edit().putString(KEY_NUMERAL_STYLE, normalized).apply()
            _revision.value++
        }

    var blockedKeywords: Set<String>
        get() = prefs.getStringSet(KEY_BLOCKED_KEYWORDS, emptySet()) ?: emptySet()
        set(v) { prefs.edit().putStringSet(KEY_BLOCKED_KEYWORDS, v).apply(); _revision.value++ }

    /** Master switch for accessibility mode; when off every a11y option is ignored. */
    var a11yEnabled: Boolean
        get() = prefs.getBoolean(KEY_A11Y_ENABLED, false)
        set(v) { prefs.edit().putBoolean(KEY_A11Y_ENABLED, v).apply(); _revision.value++ }

    /** App-level text scale as a percentage applied on top of the system font scale. */
    var a11yFontScalePercent: Int
        get() = prefs.getInt(KEY_A11Y_FONT_SCALE, A11Y_FONT_DEFAULT)
        set(v) {
            prefs.edit().putInt(KEY_A11Y_FONT_SCALE, v.coerceIn(A11Y_FONT_MIN, A11Y_FONT_MAX)).apply()
            _revision.value++
        }

    var a11yBold: Boolean
        get() = prefs.getBoolean(KEY_A11Y_BOLD, false)
        set(v) { prefs.edit().putBoolean(KEY_A11Y_BOLD, v).apply(); _revision.value++ }

    var a11yHighContrast: Boolean
        get() = prefs.getBoolean(KEY_A11Y_HIGH_CONTRAST, false)
        set(v) { prefs.edit().putBoolean(KEY_A11Y_HIGH_CONTRAST, v).apply(); _revision.value++ }

    var a11yReduceMotion: Boolean
        get() = prefs.getBoolean(KEY_A11Y_REDUCE_MOTION, false)
        set(v) { prefs.edit().putBoolean(KEY_A11Y_REDUCE_MOTION, v).apply(); _revision.value++ }

    var a11yLargeTouch: Boolean
        get() = prefs.getBoolean(KEY_A11Y_LARGE_TOUCH, false)
        set(v) { prefs.edit().putBoolean(KEY_A11Y_LARGE_TOUCH, v).apply(); _revision.value++ }

    /** Persisted SAF tree URI for backups; empty means the default Documents/Messages. */
    var backupTreeUri: String
        get() = prefs.getString(KEY_BACKUP_TREE_URI, "") ?: ""
        set(v) { prefs.edit().putString(KEY_BACKUP_TREE_URI, v).apply(); _revision.value++ }

    /** Automatic backup on a schedule (issue #290). Off until the user opts in. */
    var periodicBackupEnabled: Boolean
        get() = prefs.getBoolean(KEY_PERIODIC_BACKUP, false)
        set(v) { prefs.edit().putBoolean(KEY_PERIODIC_BACKUP, v).apply(); _revision.value++ }

    /** [PeriodicBackupScheduler.INTERVAL_DAILY] or `weekly`. */
    var periodicBackupInterval: String
        get() = prefs.getString(KEY_PERIODIC_BACKUP_INTERVAL, PeriodicBackupScheduler.DEFAULT_INTERVAL)
            ?: PeriodicBackupScheduler.DEFAULT_INTERVAL
        set(v) { prefs.edit().putString(KEY_PERIODIC_BACKUP_INTERVAL, v).apply(); _revision.value++ }

    /** Last completed automatic backup attempt, in epoch millis; 0 if none. */
    var lastBackupAt: Long
        get() = prefs.getLong(KEY_LAST_BACKUP_AT, 0L)
        set(v) { prefs.edit().putLong(KEY_LAST_BACKUP_AT, v).apply(); _revision.value++ }

    /** Whether the last automatic backup attempt succeeded. */
    var lastBackupOk: Boolean
        get() = prefs.getBoolean(KEY_LAST_BACKUP_OK, true)
        set(v) { prefs.edit().putBoolean(KEY_LAST_BACKUP_OK, v).apply(); _revision.value++ }

    /** Outcome detail of the last automatic backup, for diagnostics. */
    var lastBackupDetail: String
        get() = prefs.getString(KEY_LAST_BACKUP_DETAIL, "") ?: ""
        set(v) { prefs.edit().putString(KEY_LAST_BACKUP_DETAIL, v).apply(); _revision.value++ }

    /** The zoom the chat with [conversationId] was last left at (#348), so a
     *  pinch survives leaving the chat and an app restart. */
    fun chatZoomFor(conversationId: Long): Float =
        prefs.getFloat(chatZoomKey(conversationId), 1f)

    fun setChatZoomFor(conversationId: Long, zoom: Float) {
        prefs.edit().putFloat(chatZoomKey(conversationId), zoom).apply()
    }

    /** Global appearance preferences. */
    var avatarShape: AvatarShapeStyle
        get() = AvatarShapeStyle.fromKey(prefs.getString(KEY_AVATAR_SHAPE, AvatarShapeStyle.CIRCLE.key))
        set(v) { prefs.edit().putString(KEY_AVATAR_SHAPE, v.key).apply(); _revision.value++ }

    var listDensity: ListDensity
        get() = ListDensity.fromKey(prefs.getString(KEY_LIST_DENSITY, ListDensity.DEFAULT.key))
        set(v) { prefs.edit().putString(KEY_LIST_DENSITY, v.key).apply(); _revision.value++ }

    var previewLines: Int
        get() = prefs.getInt(KEY_PREVIEW_LINES, 1).coerceIn(1, 2)
        set(v) { prefs.edit().putInt(KEY_PREVIEW_LINES, v.coerceIn(1, 2)).apply(); _revision.value++ }

    var unreadBadgeStyle: UnreadBadgeStyle
        get() = UnreadBadgeStyle.fromKey(prefs.getString(KEY_UNREAD_BADGE_STYLE, UnreadBadgeStyle.CIRCLE.key))
        set(v) { prefs.edit().putString(KEY_UNREAD_BADGE_STYLE, v.key).apply(); _revision.value++ }

    var gradientBubblesEnabled: Boolean
        get() = prefs.getBoolean(KEY_GRADIENT_BUBBLES, true)
        set(v) { prefs.edit().putBoolean(KEY_GRADIENT_BUBBLES, v).apply(); _revision.value++ }

    var frostedBarsEnabled: Boolean
        get() = prefs.getBoolean(KEY_FROSTED_BARS, false)
        set(v) { prefs.edit().putBoolean(KEY_FROSTED_BARS, v).apply(); _revision.value++ }

    var floatingDatePillEnabled: Boolean
        get() = prefs.getBoolean(KEY_FLOATING_DATE_PILL, true)
        set(v) { prefs.edit().putBoolean(KEY_FLOATING_DATE_PILL, v).apply(); _revision.value++ }

    var appIconStyle: AppIconStyle
        get() = AppIconStyle.fromKey(prefs.getString(KEY_APP_ICON_STYLE, AppIconStyle.DEFAULT.key))
        set(v) { prefs.edit().putString(KEY_APP_ICON_STYLE, v.key).apply(); _revision.value++ }

    var appColorPalette: String
        get() = prefs.getString(KEY_APP_COLOR_PALETTE, "blue") ?: "blue"
        set(v) { prefs.edit().putString(KEY_APP_COLOR_PALETTE, v).apply(); _revision.value++ }

    var globalWallpaper: WallpaperConfig
        get() = WallpaperConfig(
            imagePath = prefs.getString(KEY_GLOBAL_WP_IMAGE, "") ?: "",
            pattern = WallpaperPattern.fromKey(prefs.getString(KEY_GLOBAL_WP_PATTERN, WallpaperPattern.NONE.key)),
            dimPercent = prefs.getInt(KEY_GLOBAL_WP_DIM, 30).coerceIn(0, 85),
            blurDp = prefs.getInt(KEY_GLOBAL_WP_BLUR, 0).coerceIn(0, 24),
            patternOpacityPercent = prefs.getInt(KEY_GLOBAL_WP_OPACITY, 100).coerceIn(20, 100)
        )
        set(v) {
            prefs.edit()
                .putString(KEY_GLOBAL_WP_IMAGE, v.imagePath)
                .putString(KEY_GLOBAL_WP_PATTERN, v.pattern.key)
                .putInt(KEY_GLOBAL_WP_DIM, v.dimPercent.coerceIn(0, 85))
                .putInt(KEY_GLOBAL_WP_BLUR, v.blurDp.coerceIn(0, 24))
                .putInt(KEY_GLOBAL_WP_OPACITY, v.patternOpacityPercent.coerceIn(20, 100))
                .apply()
            _revision.value++
        }

    /** Global default chat style applied to conversations without a custom override. */
    var defaultChatStyle: ChatStyle
        get() = chatStyleFor(DEFAULT_CHAT_STYLE_ID)
        set(v) = setChatStyle(DEFAULT_CHAT_STYLE_ID, v)

    fun hasCustomChatStyle(conversationId: Long): Boolean =
        prefs.contains(KEY_CHAT_STYLE_OUT_PREFIX + conversationId) ||
            prefs.contains(KEY_CHAT_STYLE_IN_PREFIX + conversationId) ||
            prefs.contains(KEY_CHAT_STYLE_ACCENT_PREFIX + conversationId) ||
            prefs.contains(KEY_CHAT_STYLE_SHAPE_PREFIX + conversationId) ||
            prefs.contains(KEY_CHAT_STYLE_GRADIENT_PREFIX + conversationId) ||
            prefs.contains(KEY_CHAT_STYLE_BORDER_ON_PREFIX + conversationId) ||
            prefs.contains(KEY_CHAT_STYLE_BORDER_COLOR_PREFIX + conversationId) ||
            prefs.contains(KEY_CHAT_STYLE_TEXT_COLOR_PREFIX + conversationId) ||
            prefs.contains(KEY_CHAT_NOTIF_ICON_PREFIX + conversationId) ||
            prefs.contains(KEY_CHAT_WP_IMAGE_PREFIX + conversationId) ||
            prefs.contains(KEY_CHAT_WP_PATTERN_PREFIX + conversationId) ||
            prefs.contains(KEY_CHAT_STYLE_EXT_PREFIX + conversationId)

    /** Effective chat style: per-conversation override if customized, otherwise global default. */
    fun effectiveChatStyleFor(conversationId: Long): ChatStyle {
        val own = chatStyleFor(conversationId)
        if (hasCustomChatStyle(conversationId) && !own.isDefault) return own
        return defaultChatStyle
    }

    /** Status-bar small icon for [conversationId], falling back to the default chat style. */
    fun notificationIconFor(conversationId: Long?): NotificationIconStyle {
        if (conversationId != null && conversationId > 0L) {
            val own = NotificationIconStyle.fromKey(
                prefs.getString(KEY_CHAT_NOTIF_ICON_PREFIX + conversationId, NotificationIconStyle.DEFAULT.key)
            )
            if (own != NotificationIconStyle.DEFAULT) return own
        }
        return defaultChatStyle.notificationIcon
    }

    /** Per-conversation bubble colors, accent, border, text color, notification icon, shape, gradient, and wallpaper overrides. */
    fun chatStyleFor(conversationId: Long): ChatStyle = ChatStyle(
        outgoingKey = prefs.getString(KEY_CHAT_STYLE_OUT_PREFIX + conversationId, ChatStyle.DEFAULT_KEY)
            ?: ChatStyle.DEFAULT_KEY,
        incomingKey = prefs.getString(KEY_CHAT_STYLE_IN_PREFIX + conversationId, ChatStyle.DEFAULT_KEY)
            ?: ChatStyle.DEFAULT_KEY,
        accentKey = prefs.getString(KEY_CHAT_STYLE_ACCENT_PREFIX + conversationId, ChatStyle.DEFAULT_KEY)
            ?: ChatStyle.DEFAULT_KEY,
        shape = BubbleShapeStyle.fromKey(
            prefs.getString(KEY_CHAT_STYLE_SHAPE_PREFIX + conversationId, BubbleShapeStyle.ROUNDED.key)
        ),
        gradientBubbles = prefs.getBoolean(KEY_CHAT_STYLE_GRADIENT_PREFIX + conversationId, false),
        borderEnabled = prefs.getBoolean(KEY_CHAT_STYLE_BORDER_ON_PREFIX + conversationId, false),
        borderKey = prefs.getString(KEY_CHAT_STYLE_BORDER_COLOR_PREFIX + conversationId, ChatStyle.DEFAULT_KEY)
            ?: ChatStyle.DEFAULT_KEY,
        textKey = prefs.getString(KEY_CHAT_STYLE_TEXT_COLOR_PREFIX + conversationId, ChatStyle.DEFAULT_KEY)
            ?: ChatStyle.DEFAULT_KEY,
        notificationIcon = NotificationIconStyle.fromKey(
            prefs.getString(KEY_CHAT_NOTIF_ICON_PREFIX + conversationId, NotificationIconStyle.DEFAULT.key)
        ),
        wallpaper = WallpaperConfig(
            imagePath = prefs.getString(KEY_CHAT_WP_IMAGE_PREFIX + conversationId, "") ?: "",
            pattern = WallpaperPattern.fromKey(
                prefs.getString(KEY_CHAT_WP_PATTERN_PREFIX + conversationId, WallpaperPattern.NONE.key)
            ),
            dimPercent = prefs.getInt(KEY_CHAT_WP_DIM_PREFIX + conversationId, 30).coerceIn(0, 85),
            blurDp = prefs.getInt(KEY_CHAT_WP_BLUR_PREFIX + conversationId, 0).coerceIn(0, 24),
            patternOpacityPercent = prefs.getInt(KEY_CHAT_WP_OPACITY_PREFIX + conversationId, 100).coerceIn(20, 100)
        )
    ).mergeExtendedJson(prefs.getString(KEY_CHAT_STYLE_EXT_PREFIX + conversationId, null))

    fun setChatStyle(conversationId: Long, style: ChatStyle) {
        prefs.edit()
            .putString(KEY_CHAT_STYLE_OUT_PREFIX + conversationId, style.outgoingKey)
            .putString(KEY_CHAT_STYLE_IN_PREFIX + conversationId, style.incomingKey)
            .putString(KEY_CHAT_STYLE_ACCENT_PREFIX + conversationId, style.accentKey)
            .putString(KEY_CHAT_STYLE_SHAPE_PREFIX + conversationId, style.shape.key)
            .putBoolean(KEY_CHAT_STYLE_GRADIENT_PREFIX + conversationId, style.gradientBubbles)
            .putBoolean(KEY_CHAT_STYLE_BORDER_ON_PREFIX + conversationId, style.borderEnabled)
            .putString(KEY_CHAT_STYLE_BORDER_COLOR_PREFIX + conversationId, style.borderKey)
            .putString(KEY_CHAT_STYLE_TEXT_COLOR_PREFIX + conversationId, style.textKey)
            .putString(KEY_CHAT_NOTIF_ICON_PREFIX + conversationId, style.notificationIcon.key)
            .putString(KEY_CHAT_WP_IMAGE_PREFIX + conversationId, style.wallpaper.imagePath)
            .putString(KEY_CHAT_WP_PATTERN_PREFIX + conversationId, style.wallpaper.pattern.key)
            .putInt(KEY_CHAT_WP_DIM_PREFIX + conversationId, style.wallpaper.dimPercent.coerceIn(0, 85))
            .putInt(KEY_CHAT_WP_BLUR_PREFIX + conversationId, style.wallpaper.blurDp.coerceIn(0, 24))
            .putInt(KEY_CHAT_WP_OPACITY_PREFIX + conversationId, style.wallpaper.patternOpacityPercent.coerceIn(20, 100))
            .apply {
                if (style.hasExtendedOverrides) {
                    putString(KEY_CHAT_STYLE_EXT_PREFIX + conversationId, style.toExtendedJson())
                } else {
                    remove(KEY_CHAT_STYLE_EXT_PREFIX + conversationId)
                }
            }
            .apply()
        _revision.value++
    }

    fun clearChatStyle(conversationId: Long) {
        prefs.edit()
            .remove(KEY_CHAT_STYLE_OUT_PREFIX + conversationId)
            .remove(KEY_CHAT_STYLE_IN_PREFIX + conversationId)
            .remove(KEY_CHAT_STYLE_ACCENT_PREFIX + conversationId)
            .remove(KEY_CHAT_STYLE_SHAPE_PREFIX + conversationId)
            .remove(KEY_CHAT_STYLE_GRADIENT_PREFIX + conversationId)
            .remove(KEY_CHAT_STYLE_BORDER_ON_PREFIX + conversationId)
            .remove(KEY_CHAT_STYLE_BORDER_COLOR_PREFIX + conversationId)
            .remove(KEY_CHAT_STYLE_TEXT_COLOR_PREFIX + conversationId)
            .remove(KEY_CHAT_NOTIF_ICON_PREFIX + conversationId)
            .remove(KEY_CHAT_WP_IMAGE_PREFIX + conversationId)
            .remove(KEY_CHAT_WP_PATTERN_PREFIX + conversationId)
            .remove(KEY_CHAT_WP_DIM_PREFIX + conversationId)
            .remove(KEY_CHAT_WP_BLUR_PREFIX + conversationId)
            .remove(KEY_CHAT_WP_OPACITY_PREFIX + conversationId)
            .remove(KEY_CHAT_STYLE_EXT_PREFIX + conversationId)
            .apply()
        _revision.value++
    }

    var copiedChatStyleJson: String
        get() = prefs.getString(KEY_COPIED_CHAT_STYLE_JSON, "") ?: ""
        set(v) {
            prefs.edit().putString(KEY_COPIED_CHAT_STYLE_JSON, v).apply()
            _templatesRevision.value++
        }

    var savedChatTemplates: List<SavedStyleTemplate>
        get() = StyleCodec.decodeList(prefs.getString(KEY_SAVED_CHAT_TEMPLATES, null))
        set(v) {
            prefs.edit().putString(KEY_SAVED_CHAT_TEMPLATES, StyleCodec.encodeList(v)).apply()
            _templatesRevision.value++
        }

    var listStyleSeparateThemes: Boolean
        get() = prefs.getBoolean(KEY_LIST_STYLE_SEPARATE_THEMES, false)
        set(v) {
            prefs.edit().putBoolean(KEY_LIST_STYLE_SEPARATE_THEMES, v).apply()
            _revision.value++
        }

    var listStyle: ListStyle
        get() = ListStyle.fromJson(prefs.getString(KEY_LIST_STYLE_JSON, null))
        set(v) {
            prefs.edit().putString(KEY_LIST_STYLE_JSON, v.toJson()).apply()
            _revision.value++
        }

    fun listStyleFor(isDark: Boolean): ListStyle {
        if (!listStyleSeparateThemes) return listStyle
        val key = if (isDark) KEY_LIST_STYLE_DARK_JSON else KEY_LIST_STYLE_LIGHT_JSON
        val raw = prefs.getString(key, null)
        return if (raw.isNullOrBlank()) listStyle else ListStyle.fromJson(raw)
    }

    fun setListStyleFor(isDark: Boolean, style: ListStyle, separate: Boolean = listStyleSeparateThemes) {
        val editor = prefs.edit().putBoolean(KEY_LIST_STYLE_SEPARATE_THEMES, separate)
        if (separate) {
            val key = if (isDark) KEY_LIST_STYLE_DARK_JSON else KEY_LIST_STYLE_LIGHT_JSON
            editor.putString(key, style.toJson())
        } else {
            editor.putString(KEY_LIST_STYLE_JSON, style.toJson())
        }
        editor.apply()
        _revision.value++
    }

    var savedListTemplates: List<SavedStyleTemplate>
        get() = StyleCodec.decodeList(prefs.getString(KEY_SAVED_LIST_TEMPLATES, null))
        set(v) {
            prefs.edit().putString(KEY_SAVED_LIST_TEMPLATES, StyleCodec.encodeList(v)).apply()
            _templatesRevision.value++
        }

    /** Personal local note attached to a single message (never sent over SMS/MMS). */
    fun messageNoteFor(messageId: Long): String =
        prefs.getString(KEY_MESSAGE_NOTE_PREFIX + messageId, "") ?: ""

    fun setMessageNote(messageId: Long, note: String) {
        val trimmed = note.trim()
        prefs.edit().apply {
            if (trimmed.isEmpty()) remove(KEY_MESSAGE_NOTE_PREFIX + messageId)
            else putString(KEY_MESSAGE_NOTE_PREFIX + messageId, trimmed)
        }.apply()
        _revision.value++
    }

    fun clearMessageNote(messageId: Long) {
        prefs.edit().remove(KEY_MESSAGE_NOTE_PREFIX + messageId).apply()
        _revision.value++
    }

    /** True when [body] contains any blocked keyword (case-insensitive). */
    fun isKeywordBlocked(body: String): Boolean = KeywordFilter.isBlocked(body, blockedKeywords)

    val messageReminders: List<MessageReminder>
        get() = MessageRemindersCodec.decode(prefs.getString(KEY_MESSAGE_REMINDERS, null))

    fun setMessageReminders(items: List<MessageReminder>) {
        prefs.edit().putString(KEY_MESSAGE_REMINDERS, MessageRemindersCodec.encode(items)).apply()
        _revision.value++
    }

    fun upsertMessageReminder(reminder: MessageReminder) {
        val next = messageReminders.filterNot { it.messageId == reminder.messageId } + reminder
        setMessageReminders(next)
    }

    fun removeMessageReminder(id: Long) {
        setMessageReminders(messageReminders.filterNot { it.id == id })
    }

    fun reminderForMessage(messageId: Long): MessageReminder? =
        messageReminders.firstOrNull { it.messageId == messageId && it.triggerAtMillis > System.currentTimeMillis() }

    val customCategories: List<CustomCategory>
        get() = CustomCategoriesCodec.decode(prefs.getString(KEY_CUSTOM_CATEGORIES, null))

    fun setCustomCategories(items: List<CustomCategory>) {
        prefs.edit().putString(KEY_CUSTOM_CATEGORIES, CustomCategoriesCodec.encode(items)).apply()
        _revision.value++
    }

    fun saveCustomCategory(category: CustomCategory) {
        val existing = customCategories
        val updated = if (existing.any { it.id == category.id }) {
            existing.map { if (it.id == category.id) category else it }
        } else {
            existing + category
        }
        setCustomCategories(updated)
    }

    fun deleteCustomCategory(id: String) {
        setCustomCategories(customCategories.filterNot { it.id == id })
    }

    fun toggleConversationInCustomCategory(categoryId: String, conversationId: Long) {
        toggleConversationsInCustomCategory(categoryId, setOf(conversationId))
    }

    fun toggleConversationsInCustomCategory(categoryId: String, conversationIds: Set<Long>) {
        if (conversationIds.isEmpty()) return
        val updated = customCategories.map { cat ->
            if (cat.id != categoryId) cat
            else {
                val allPresent = conversationIds.all { it in cat.convoIds }
                val nextIds = if (allPresent) cat.convoIds - conversationIds
                else cat.convoIds + conversationIds
                cat.copy(convoIds = nextIds)
            }
        }
        setCustomCategories(updated)
    }
}

enum class NotificationDisplayMode(val storageValue: String) {
    MUTE_ALL("mute_all"),
    HAVE_MESSAGE("have_message"),
    SENDER_ONLY("sender_only"),
    SENDER_AND_BODY("sender_and_body");

    companion object {
        fun fromStorage(raw: String?): NotificationDisplayMode =
            entries.firstOrNull { it.storageValue == raw } ?: SENDER_AND_BODY

        fun fromStorageOrNull(raw: String?): NotificationDisplayMode? =
            entries.firstOrNull { it.storageValue == raw }
    }
}
