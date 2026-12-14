package ml.docilealligator.infinityforreddit.multireddit

import ml.docilealligator.infinityforreddit.account.Account
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MultiRedditPathUtilsTest {

    @Test
    fun `normalizeMultiPath ensures leading slash and removes trailing slashes`() {
        assertEquals("/user/alice/m/tech", MultiRedditPathUtils.normalizeMultiPath("/user/alice/m/tech/"))
        assertEquals("/user/alice/m/tech", MultiRedditPathUtils.normalizeMultiPath("user/alice/m/tech///"))
        assertEquals("/user/-/m/local", MultiRedditPathUtils.normalizeMultiPath(" /user/-/m/local/ "))
        assertNull(MultiRedditPathUtils.normalizeMultiPath(null))
        assertNull(MultiRedditPathUtils.normalizeMultiPath("   "))
        assertNull(MultiRedditPathUtils.normalizeMultiPath("///"))
    }

    @Test
    fun `extractOwner parses user and u multireddit paths`() {
        assertEquals("alice", MultiRedditPathUtils.extractOwner("/user/alice/m/tech/"))
        assertEquals("Bob_123", MultiRedditPathUtils.extractOwner("/u/Bob_123/m/news"))
        assertEquals("-", MultiRedditPathUtils.extractOwner("/user/-/m/my_multi"))
        assertNull(MultiRedditPathUtils.extractOwner("/r/programming"))
        assertNull(MultiRedditPathUtils.extractOwner("/user/alice"))
        assertNull(MultiRedditPathUtils.extractOwner(null))
    }

    @Test
    fun `isOwnedBy matches signed-in user case-insensitively`() {
        assertTrue(MultiRedditPathUtils.isOwnedBy("/user/Alice/m/tech/", "alice"))
        assertTrue(MultiRedditPathUtils.isOwnedBy("/user/alice/m/tech", "ALICE"))
        assertFalse(MultiRedditPathUtils.isOwnedBy("/user/bob/m/tech", "alice"))
        assertFalse(MultiRedditPathUtils.isOwnedBy("/user/-/m/local", "alice"))
    }

    @Test
    fun `isOwnedBy matches anonymous local multireddits only for anonymous account`() {
        assertTrue(MultiRedditPathUtils.isOwnedBy("/user/-/m/local", Account.ANONYMOUS_ACCOUNT))
        assertFalse(MultiRedditPathUtils.isOwnedBy("/user/alice/m/public", Account.ANONYMOUS_ACCOUNT))
        assertFalse(MultiRedditPathUtils.isOwnedBy("/user/-/m/local", null))
    }

    @Test
    fun `removeFromConcatenatedSubreddits removes matching subreddit case-insensitively`() {
        assertEquals(
            "kotlin+androiddev",
            MultiRedditPathUtils.removeFromConcatenatedSubreddits("kotlin+Programming+androiddev", "programming")
        )
        assertNull(MultiRedditPathUtils.removeFromConcatenatedSubreddits("cats", "CATS"))
        assertEquals("dogs", MultiRedditPathUtils.removeFromConcatenatedSubreddits("dogs", "cats"))
        assertNull(MultiRedditPathUtils.removeFromConcatenatedSubreddits(null, "cats"))
    }
}
