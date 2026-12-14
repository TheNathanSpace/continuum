package ml.docilealligator.infinityforreddit.multireddit

import ml.docilealligator.infinityforreddit.account.Account

/**
 * Helpers for parsing and normalizing Reddit multireddit paths such as
 * `/user/alice/m/tech/`, `/user/alice/m/tech`, or anonymous `/user/-/m/tech`.
 */
object MultiRedditPathUtils {

    /**
     * Normalizes a multireddit path so it always starts with `/` and has no trailing `/`,
     * suitable for interpolating into `/api/multi{multipath}/r/{subredditName}`.
     */
    @JvmStatic
    fun normalizeMultiPath(multiPath: String?): String? {
        val trimmed = multiPath?.trim().orEmpty()
        if (trimmed.isEmpty()) {
            return null
        }
        val withoutLeading = trimmed.trimStart('/')
        val withoutTrailing = withoutLeading.trimEnd('/')
        if (withoutTrailing.isEmpty()) {
            return null
        }
        return "/$withoutTrailing"
    }

    /**
     * Extracts the owner segment from a multireddit path like `/user/<owner>/m/<name>` or
     * `/u/<owner>/m/<name>`, or returns `null` if the path does not match that shape.
     */
    @JvmStatic
    fun extractOwner(multiPath: String?): String? {
        val normalized = normalizeMultiPath(multiPath) ?: return null
        val segments = normalized.substring(1).split('/')
        if (segments.size < 4) {
            return null
        }
        val prefix = segments[0]
        if (!prefix.equals("user", ignoreCase = true) && !prefix.equals("u", ignoreCase = true)) {
            return null
        }
        if (!segments[2].equals("m", ignoreCase = true)) {
            return null
        }
        val owner = segments[1].trim()
        return owner.ifEmpty { null }
    }

    /**
     * Returns true when [multiPath] is editable by [accountName]:
     * - For anonymous mode, local multireddits live under `/user/-/m/<name>`.
     * - For signed-in accounts, Reddit usernames are case-insensitive.
     */
    @JvmStatic
    fun isOwnedBy(multiPath: String?, accountName: String?): Boolean {
        if (accountName.isNullOrEmpty()) {
            return false
        }
        val owner = extractOwner(multiPath) ?: return false
        return if (Account.isAnonymous(accountName)) {
            owner == "-"
        } else {
            owner.equals(accountName, ignoreCase = true)
        }
    }

    /**
     * Removes [subredditName] (case-insensitively) from a `+`-joined subreddit list used by
     * anonymous multireddits, returning `null` if no subreddits remain.
     */
    @JvmStatic
    fun removeFromConcatenatedSubreddits(concatenated: String?, subredditName: String?): String? {
        if (concatenated.isNullOrEmpty() || subredditName.isNullOrBlank()) {
            return concatenated
        }
        val target = subredditName.trim()
        val remaining = concatenated.split('+')
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.equals(target, ignoreCase = true) }
        return if (remaining.isEmpty()) null else remaining.joinToString("+")
    }
}
