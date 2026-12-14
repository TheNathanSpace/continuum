package ml.docilealligator.infinityforreddit.multireddit;

import android.os.Handler;
import androidx.annotation.NonNull;
import java.util.concurrent.Executor;
import ml.docilealligator.infinityforreddit.apis.RedditAPI;
import ml.docilealligator.infinityforreddit.database.RedditDataRoomDatabase;
import ml.docilealligator.infinityforreddit.utils.APIUtils;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

public class RemoveSubredditFromMultiReddit {
    public interface RemoveSubredditFromMultiRedditListener {
        void success();
        void failed(int code);
    }

    public static void removeSubredditFromMultiReddit(
            Retrofit oauthRetrofit,
            String accessToken,
            String multipath,
            String subredditName,
            RemoveSubredditFromMultiRedditListener listener) {
        String normalizedPath = MultiRedditPathUtils.normalizeMultiPath(multipath);
        if (normalizedPath == null || subredditName.trim().isEmpty()) {
            listener.failed(-1);
            return;
        }
        oauthRetrofit.create(RedditAPI.class)
                .removeSubredditFromMultiReddit(
                        APIUtils.getOAuthHeader(accessToken),
                        normalizedPath,
                        subredditName.trim())
                .enqueue(new Callback<String>() {
                    @Override
                    public void onResponse(@NonNull Call<String> call, @NonNull Response<String> response) {
                        if (response.isSuccessful()) {
                            listener.success();
                        } else {
                            listener.failed(response.code());
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<String> call, @NonNull Throwable t) {
                        listener.failed(-1);
                    }
                });
    }

    public static void anonymousRemoveSubredditFromMultiReddit(
            Executor executor,
            Handler handler,
            RedditDataRoomDatabase redditDataRoomDatabase,
            String multipath,
            String subredditName,
            RemoveSubredditFromMultiRedditListener listener) {
        executor.execute(() -> {
            try {
                redditDataRoomDatabase.anonymousMultiredditSubredditDao()
                        .deleteSubreddit(multipath, subredditName.trim());
                handler.post(listener::success);
            } catch (Exception e) {
                handler.post(() -> listener.failed(-1));
            }
        });
    }
}
