package ml.docilealligator.infinityforreddit.postfilter

import android.content.SharedPreferences
import ml.docilealligator.infinityforreddit.account.AccountScope
import ml.docilealligator.infinityforreddit.utils.SharedPreferencesUtils

/**
 * Per-account storage and rule helpers for the default post filter used by the
 * "Filter this subreddit" long-press action on posts.
 */
object DefaultPostFilterPreferences {

    @JvmStatic
    fun getDefaultFilterName(sharedPreferences: SharedPreferences, accountName: String?): String? {
        val key = AccountScope.key(accountName, SharedPreferencesUtils.DEFAULT_POST_FILTER_NAME_BASE)
        val value = sharedPreferences.getString(key, null)?.trim()
        return if (value.isNullOrEmpty()) null else value
    }

    @JvmStatic
    fun setDefaultFilterName(
        sharedPreferences: SharedPreferences,
        accountName: String?,
        filterName: String?,
    ) {
        val key = AccountScope.key(accountName, SharedPreferencesUtils.DEFAULT_POST_FILTER_NAME_BASE)
        val trimmed = filterName?.trim()
        if (trimmed.isNullOrEmpty()) {
            sharedPreferences.edit().remove(key).apply()
        } else {
            sharedPreferences.edit().putString(key, trimmed).apply()
        }
    }

    @JvmStatic
    fun isDefaultFilter(
        sharedPreferences: SharedPreferences,
        accountName: String?,
        filterName: String?,
    ): Boolean {
        val current = getDefaultFilterName(sharedPreferences, accountName) ?: return false
        return current == filterName?.trim()
    }

    @JvmStatic
    fun onFilterRenamed(
        sharedPreferences: SharedPreferences,
        accountName: String?,
        oldName: String?,
        newName: String?,
    ) {
        if (oldName.isNullOrEmpty() || newName.isNullOrBlank() || oldName == newName) {
            return
        }
        if (isDefaultFilter(sharedPreferences, accountName, oldName)) {
            setDefaultFilterName(sharedPreferences, accountName, newName)
        }
    }

    @JvmStatic
    fun onFilterDeleted(
        sharedPreferences: SharedPreferences,
        accountName: String?,
        deletedName: String?,
    ) {
        if (isDefaultFilter(sharedPreferences, accountName, deletedName)) {
            setDefaultFilterName(sharedPreferences, accountName, null)
        }
    }

    /**
     * Exact subreddit rules cannot be added to a wildcard-only filter (issue #426), so only
     * filters without wildcard rules can serve as the default filter for "Filter this subreddit".
     */
    @JvmStatic
    fun canBeDefaultFilter(postFilter: PostFilter): Boolean {
        val rules = PostFilterRules.toRules(postFilter)
        return !PostFilterRuleKinds.hasWildcard(rules)
    }

    /**
     * Adds an exact subreddit-exclusion rule for [subredditName] to [postFilter] in place.
     *
     * @return `true` if the subreddit was newly added, `false` if it was already present or blank.
     */
    @JvmStatic
    fun addSubredditExclusion(postFilter: PostFilter, subredditName: String?): Boolean {
        val trimmed = subredditName?.trim().orEmpty()
        if (trimmed.isEmpty()) {
            return false
        }
        val rules = ArrayList(PostFilterRules.toRules(postFilter))
        val rule = FilterRule(RuleField.SUBREDDIT, true, trimmed)
        val added = PostFilterRules.addRule(rules, rule)
        if (added) {
            PostFilterRules.applyRules(postFilter, rules)
        }
        return added
    }

    /**
     * Builds the default "All feeds" usages for a brand-new default filter created inline from a feed.
     */
    @JvmStatic
    fun createDefaultUsages(filterName: String, accountName: String): ArrayList<PostFilterUsage> {
        val usages = ArrayList<PostFilterUsage>(PostFilterUsageGroups.ALL_FEEDS_TYPES.size)
        for (usageType in PostFilterUsageGroups.ALL_FEEDS_TYPES) {
            usages.add(PostFilterUsage(filterName, accountName, usageType, PostFilterUsage.NO_USAGE))
        }
        return usages
    }
}
