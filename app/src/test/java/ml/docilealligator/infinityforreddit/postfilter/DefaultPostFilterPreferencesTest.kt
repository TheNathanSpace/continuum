package ml.docilealligator.infinityforreddit.postfilter

import android.content.SharedPreferences
import ml.docilealligator.infinityforreddit.account.Account
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DefaultPostFilterPreferencesTest {

    private class InMemorySharedPreferences : SharedPreferences {
        private val data = LinkedHashMap<String, Any?>()

        override fun getAll(): MutableMap<String, *> = LinkedHashMap(data)
        override fun getString(key: String?, defValue: String?): String? =
            (data[key] as? String) ?: defValue
        override fun getStringSet(key: String?, defValues: MutableSet<String>?): MutableSet<String>? = defValues
        override fun getInt(key: String?, defValue: Int): Int = (data[key] as? Int) ?: defValue
        override fun getLong(key: String?, defValue: Long): Long = (data[key] as? Long) ?: defValue
        override fun getFloat(key: String?, defValue: Float): Float = (data[key] as? Float) ?: defValue
        override fun getBoolean(key: String?, defValue: Boolean): Boolean = (data[key] as? Boolean) ?: defValue
        override fun contains(key: String?): Boolean = data.containsKey(key)
        override fun registerOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) {}
        override fun unregisterOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) {}

        override fun edit(): SharedPreferences.Editor = object : SharedPreferences.Editor {
            private val pending = LinkedHashMap<String, Any?>()
            private val removals = HashSet<String>()
            private var clearAll = false

            override fun putString(key: String?, value: String?): SharedPreferences.Editor = apply {
                if (key != null) {
                    removals.remove(key)
                    pending[key] = value
                }
            }
            override fun putStringSet(key: String?, values: MutableSet<String>?): SharedPreferences.Editor = this
            override fun putInt(key: String?, value: Int): SharedPreferences.Editor = this
            override fun putLong(key: String?, value: Long): SharedPreferences.Editor = this
            override fun putFloat(key: String?, value: Float): SharedPreferences.Editor = this
            override fun putBoolean(key: String?, value: Boolean): SharedPreferences.Editor = this
            override fun remove(key: String?): SharedPreferences.Editor = apply {
                if (key != null) {
                    pending.remove(key)
                    removals.add(key)
                }
            }
            override fun clear(): SharedPreferences.Editor = apply { clearAll = true }
            override fun commit(): Boolean {
                apply()
                return true
            }
            override fun apply() {
                if (clearAll) data.clear()
                for (k in removals) data.remove(k)
                data.putAll(pending)
            }
        }
    }

    @Test
    fun `default filter name is stored per account`() {
        val prefs = InMemorySharedPreferences()

        assertNull(DefaultPostFilterPreferences.getDefaultFilterName(prefs, "alice"))
        assertNull(DefaultPostFilterPreferences.getDefaultFilterName(prefs, Account.ANONYMOUS_ACCOUNT))

        DefaultPostFilterPreferences.setDefaultFilterName(prefs, "alice", "Main Filter")
        DefaultPostFilterPreferences.setDefaultFilterName(prefs, Account.ANONYMOUS_ACCOUNT, "Anon Filter")

        assertEquals("Main Filter", DefaultPostFilterPreferences.getDefaultFilterName(prefs, "alice"))
        assertEquals("Anon Filter", DefaultPostFilterPreferences.getDefaultFilterName(prefs, Account.ANONYMOUS_ACCOUNT))
        assertTrue(DefaultPostFilterPreferences.isDefaultFilter(prefs, "alice", "Main Filter"))
        assertFalse(DefaultPostFilterPreferences.isDefaultFilter(prefs, "alice", "Anon Filter"))
    }

    @Test
    fun `renaming or deleting the default filter updates the stored default`() {
        val prefs = InMemorySharedPreferences()
        DefaultPostFilterPreferences.setDefaultFilterName(prefs, "alice", "Old Name")

        DefaultPostFilterPreferences.onFilterRenamed(prefs, "alice", "Other Filter", "Renamed Other")
        assertEquals("Old Name", DefaultPostFilterPreferences.getDefaultFilterName(prefs, "alice"))

        DefaultPostFilterPreferences.onFilterRenamed(prefs, "alice", "Old Name", "New Name")
        assertEquals("New Name", DefaultPostFilterPreferences.getDefaultFilterName(prefs, "alice"))

        DefaultPostFilterPreferences.onFilterDeleted(prefs, "alice", "New Name")
        assertNull(DefaultPostFilterPreferences.getDefaultFilterName(prefs, "alice"))
    }

    @Test
    fun `canBeDefaultFilter rejects wildcard filters and accepts ordinary or empty filters`() {
        val empty = PostFilter().apply { name = "Empty" }
        val ordinary = PostFilter().apply {
            name = "Ordinary"
            excludeSubreddits = "politics,news"
        }
        val wildcard = PostFilter().apply {
            name = "Wildcard"
            excludeSubreddits = "*memes*"
        }

        assertTrue(DefaultPostFilterPreferences.canBeDefaultFilter(empty))
        assertTrue(DefaultPostFilterPreferences.canBeDefaultFilter(ordinary))
        assertFalse(DefaultPostFilterPreferences.canBeDefaultFilter(wildcard))
    }

    @Test
    fun `addSubredditExclusion appends new subreddits and deduplicates case-insensitively`() {
        val filter = PostFilter().apply {
            name = "Default"
            excludeSubreddits = "politics"
        }

        assertTrue(DefaultPostFilterPreferences.addSubredditExclusion(filter, "cats"))
        assertEquals("politics,cats", filter.excludeSubreddits)

        assertFalse(DefaultPostFilterPreferences.addSubredditExclusion(filter, "CATS"))
        assertEquals("politics,cats", filter.excludeSubreddits)

        assertFalse(DefaultPostFilterPreferences.addSubredditExclusion(filter, "   "))
    }

    @Test
    fun `createDefaultUsages covers all main feeds`() {
        val usages = DefaultPostFilterPreferences.createDefaultUsages("Filtered Subreddits", "alice")
        assertTrue(PostFilterUsageGroups.coversAllFeeds(usages))
        assertTrue(usages.all { it.name == "Filtered Subreddits" && it.username == "alice" })
    }
}
