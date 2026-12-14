package ml.docilealligator.infinityforreddit.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import java.util.Objects;
import ml.docilealligator.infinityforreddit.R;
import ml.docilealligator.infinityforreddit.activities.BaseActivity;
import ml.docilealligator.infinityforreddit.adapters.navigationdrawer.PostFilterUsageEmbeddedRecyclerViewAdapter;
import ml.docilealligator.infinityforreddit.customtheme.CustomThemeWrapper;
import ml.docilealligator.infinityforreddit.customviews.LinearLayoutManagerBugFixed;
import ml.docilealligator.infinityforreddit.databinding.ItemPostFilterWithUsageBinding;
import ml.docilealligator.infinityforreddit.postfilter.PostFilter;
import ml.docilealligator.infinityforreddit.postfilter.PostFilterWithUsage;
import ml.docilealligator.infinityforreddit.utils.Utils;

public class PostFilterWithUsageRecyclerViewAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int VIEW_TYPE_HEADER = 1;
    private static final int VIEW_TYPE_POST_FILTER = 2;

    private final BaseActivity activity;
    private final CustomThemeWrapper customThemeWrapper;
    private final OnItemClickListener onItemClickListener;
    private List<PostFilterWithUsage> postFilterWithUsageList = List.of();
    @Nullable
    private String defaultPostFilterName;
    private final RecyclerView.RecycledViewPool recycledViewPool;

    public interface OnItemClickListener {
        void onItemClick(PostFilter postFilter);
    }

    public PostFilterWithUsageRecyclerViewAdapter(BaseActivity activity, CustomThemeWrapper customThemeWrapper,
                                                  OnItemClickListener onItemClickListener) {
        this.activity = activity;
        this.customThemeWrapper = customThemeWrapper;
        this.recycledViewPool = new RecyclerView.RecycledViewPool();
        this.onItemClickListener = onItemClickListener;
    }

    @Override
    public int getItemViewType(int position) {
        if (position == 0) {
            return VIEW_TYPE_HEADER;
        }
        return VIEW_TYPE_POST_FILTER;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == VIEW_TYPE_HEADER) {
            return new HeaderViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_filter_fragment_header, parent, false));
        } else {
            return new PostFilterViewHolder(ItemPostFilterWithUsageBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof PostFilterViewHolder) {
            PostFilterWithUsage item = postFilterWithUsageList.get(position - 1);
            PostFilterViewHolder viewHolder = (PostFilterViewHolder) holder;
            viewHolder.binding.postFilterNameTextViewItemPostFilter.setText(item.postFilter.name);
            boolean isDefault = defaultPostFilterName != null
                    && defaultPostFilterName.equals(item.postFilter.name);
            viewHolder.binding.defaultFilterBadgeTextViewItemPostFilter.setVisibility(
                    isDefault ? View.VISIBLE : View.GONE);
            viewHolder.adapter.setPostFilterUsageList(item.postFilterUsages);
        }
    }

    @Override
    public int getItemCount() {
        return postFilterWithUsageList == null ? 1 : 1 + postFilterWithUsageList.size();
    }

    public void setPostFilterWithUsageList(List<PostFilterWithUsage> postFilterWithUsageList) {
        this.postFilterWithUsageList = postFilterWithUsageList;
        notifyDataSetChanged();
    }

    public void setDefaultPostFilterName(@Nullable String defaultPostFilterName) {
        if (!Objects.equals(this.defaultPostFilterName, defaultPostFilterName)) {
            this.defaultPostFilterName = defaultPostFilterName;
            notifyDataSetChanged();
        }
    }

    private class PostFilterViewHolder extends RecyclerView.ViewHolder {
        ItemPostFilterWithUsageBinding binding;
        PostFilterUsageEmbeddedRecyclerViewAdapter adapter;

        public PostFilterViewHolder(@NonNull ItemPostFilterWithUsageBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            binding.postFilterNameTextViewItemPostFilter.setTextColor(customThemeWrapper.getPrimaryTextColor());
            binding.defaultFilterBadgeTextViewItemPostFilter.setTextColor(customThemeWrapper.getColorAccent());

            if (activity.typeface != null) {
                binding.postFilterNameTextViewItemPostFilter.setTypeface(activity.typeface);
                binding.defaultFilterBadgeTextViewItemPostFilter.setTypeface(activity.typeface);
            }

            binding.getRoot().setOnClickListener(view -> {
                onItemClickListener.onItemClick(postFilterWithUsageList.get(getBindingAdapterPosition() - 1).postFilter);
            });

            binding.postFilterUsageRecyclerViewItemPostFilter.setRecycledViewPool(recycledViewPool);
            binding.postFilterUsageRecyclerViewItemPostFilter.setLayoutManager(new LinearLayoutManagerBugFixed(activity));
            adapter = new PostFilterUsageEmbeddedRecyclerViewAdapter(activity);
            binding.postFilterUsageRecyclerViewItemPostFilter.setAdapter(adapter);
        }
    }

    private class HeaderViewHolder extends RecyclerView.ViewHolder {

        public HeaderViewHolder(@NonNull View itemView) {
            super(itemView);
            TextView infoTextView = itemView.findViewById(R.id.info_text_view_item_filter_fragment_header);
            infoTextView.setTextColor(customThemeWrapper.getSecondaryTextColor());
            infoTextView.setCompoundDrawablesWithIntrinsicBounds(Utils.getTintedDrawable(activity, R.drawable.ic_info_preference_day_night_24dp, activity.customThemeWrapper.getPrimaryIconColor()), null, null, null);
        }
    }
}
