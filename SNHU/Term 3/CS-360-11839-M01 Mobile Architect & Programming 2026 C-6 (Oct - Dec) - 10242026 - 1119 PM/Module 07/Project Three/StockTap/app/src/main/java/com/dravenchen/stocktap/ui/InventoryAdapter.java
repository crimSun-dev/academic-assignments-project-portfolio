package com.dravenchen.stocktap.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.AccessibilityActionCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.dravenchen.stocktap.R;
import com.dravenchen.stocktap.data.Item;
import com.dravenchen.stocktap.data.StockLevel;

/** Shows one card per item and redraws only the cards that changed. */
class InventoryAdapter extends ListAdapter<Item, InventoryAdapter.CardHolder> {

    /** What the user did to a card. */
    interface Listener {
        void onAdjust(Item item, int delta);
        void onEdit(Item item);
        void onDelete(Item item);
    }

    private static final float DISABLED_ALPHA = 0.3f;

    private static final DiffUtil.ItemCallback<Item> DIFF = new DiffUtil.ItemCallback<Item>() {
        @Override
        public boolean areItemsTheSame(@NonNull Item oldItem, @NonNull Item newItem) {
            return oldItem.id == newItem.id;
        }

        @Override
        public boolean areContentsTheSame(@NonNull Item oldItem, @NonNull Item newItem) {
            return oldItem.looksLike(newItem);
        }
    };

    private final Listener listener;

    InventoryAdapter(Listener listener) {
        super(DIFF);
        this.listener = listener;
    }

    @NonNull
    @Override
    public CardHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        return new CardHolder(inflater.inflate(R.layout.item_card, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull CardHolder holder, int position) {
        holder.bind(getItem(position), listener);
    }

    /** The views of one card. */
    static class CardHolder extends RecyclerView.ViewHolder {

        private final Context context;
        private final TextView name;
        private final TextView details;
        private final TextView quantity;
        private final TextView status;
        private final ImageButton plus;
        private final ImageButton minus;
        private final ImageButton delete;

        CardHolder(View card) {
            super(card);
            context = card.getContext();
            name = card.findViewById(R.id.itemName);
            details = card.findViewById(R.id.itemSku);
            quantity = card.findViewById(R.id.qtyText);
            status = card.findViewById(R.id.statusLabel);
            plus = card.findViewById(R.id.plusButton);
            minus = card.findViewById(R.id.minusButton);
            delete = card.findViewById(R.id.deleteButton);
        }

        void bind(Item item, Listener listener) {
            name.setText(item.name);
            quantity.setText(String.valueOf(item.quantity));
            bindDetails(item);
            bindStatus(item.stockLevel());
            bindStepButton(plus, item, R.string.inc_desc, item.quantity < Item.MAX_QUANTITY);
            bindStepButton(minus, item, R.string.dec_desc, item.quantity > 0);
            delete.setContentDescription(context.getString(R.string.delete_desc, item.name));

            plus.setOnClickListener(v -> listener.onAdjust(item, +1));
            minus.setOnClickListener(v -> listener.onAdjust(item, -1));
            delete.setOnClickListener(v -> listener.onDelete(item));
            itemView.setOnClickListener(v -> listener.onEdit(item));
            // TalkBack then says "double-tap to edit item" instead of "double-tap to activate".
            ViewCompat.replaceAccessibilityAction(itemView, AccessibilityActionCompat.ACTION_CLICK,
                    context.getString(R.string.edit_item_action), null);
        }

        /** Shows the SKU and location, or whichever one the item has. */
        private void bindDetails(Item item) {
            if (item.sku == null) {
                details.setText(item.location);
            } else if (item.location.isEmpty()) {
                details.setText(context.getString(R.string.sku_fmt, item.sku));
            } else {
                details.setText(context.getString(R.string.sku_loc_fmt, item.sku, item.location));
            }
            details.setVisibility(details.length() == 0 ? View.GONE : View.VISIBLE);
        }

        /** Status is always a word as well as a color, so color alone never carries the meaning. */
        private void bindStatus(StockLevel level) {
            int background = R.drawable.bg_card;
            int color = R.color.ok;
            int label = R.string.status_ok;
            if (level == StockLevel.OUT) {
                background = R.drawable.bg_card_out;
                color = R.color.out;
                label = R.string.status_out;
            } else if (level == StockLevel.LOW) {
                background = R.drawable.bg_card_low;
                color = R.color.warn;
                label = R.string.status_low;
            }
            itemView.setBackgroundResource(background);
            status.setText(label);
            status.setTextColor(ContextCompat.getColor(context, color));
            quantity.setTextColor(ContextCompat.getColor(context,
                    level == StockLevel.OUT ? R.color.out : R.color.ink));
        }

        private void bindStepButton(
                ImageButton button, Item item, @StringRes int description, boolean enabled) {
            button.setEnabled(enabled);
            button.setAlpha(enabled ? 1f : DISABLED_ALPHA);
            button.setContentDescription(context.getString(description, item.name, item.quantity));
        }
    }
}
