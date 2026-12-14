package ml.docilealligator.infinityforreddit.post;

/**
 * Feed-scoped actions triggered from {@code PostOptionsBottomSheetFragment} on a post list.
 */
public interface PostFeedActionHandler {
    boolean canRemoveSubredditFromCurrentMultiReddit();

    void removeSubredditFromCurrentMultiReddit(String subredditName);

    void filterSubredditInDefaultPostFilter(String subredditName);
}
