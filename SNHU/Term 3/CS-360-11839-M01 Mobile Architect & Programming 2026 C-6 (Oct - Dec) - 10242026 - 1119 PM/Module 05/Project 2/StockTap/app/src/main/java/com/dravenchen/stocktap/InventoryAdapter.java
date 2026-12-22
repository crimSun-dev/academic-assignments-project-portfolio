package com.dravenchen.stocktap;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.AccessibilityActionCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/** Shows one card per item. Status is always text plus color so color alone never carries meaning. */
public class InventoryAdapter extends RecyclerView.Adapter<InventoryAdapter.Holder> {

    public interface Listener {
        /** A plus or minus tap changed this item's count from {@code before}. */
        void onQuantityChanged(Item item, int before);
        void onEdit(Item item);
        void onDelete(Item item);
    }

    private final List<Item> shown;
    private final Listener listener;

    public InventoryAdapter(List<Item> shown, Listener listener) {
        this.shown = shown;
        this.listener = listener;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_card, parent, false);
        return new Holder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        Item item = shown.get(position);
        Context c = h.itemView.getContext();

        h.name.setText(item.name);
        h.sku.setText(detailLine(c, item));
        h.sku.setVisibility(h.sku.getText().length() == 0 ? View.GONE : View.VISIBLE);
        h.qty.setText(String.valueOf(item.quantity));

        int bg = R.drawable.bg_card;
        int color = R.color.ok;
        int label = R.string.status_ok;
        if (item.isOut()) {
            bg = R.drawable.bg_card_out;
            color = R.color.out;
            label = R.string.status_out;
        } else if (item.isLow()) {
            bg = R.drawable.bg_card_low;
            color = R.color.warn;
            label = R.string.status_low;
        }
        h.itemView.setBackgroundResource(bg);
        h.status.setText(label);
        h.status.setTextColor(ContextCompat.getColor(c, color));
        h.qty.setTextColor(ContextCompat.getColor(c, item.isOut() ? R.color.out : R.color.ink));

        h.plus.setContentDescription(c.getString(R.string.inc_desc, item.name, item.quantity));
        h.minus.setContentDescription(c.getString(R.string.dec_desc, item.name, item.quantity));
        h.delete.setContentDescription(c.getString(R.string.delete_desc, item.name));

        // Tapping the card body opens it for editing; TalkBack announces "double-tap to edit item".
        h.itemView.setOnClickListener(v -> listener.onEdit(item));
        ViewCompat.replaceAccessibilityAction(h.itemView, AccessibilityActionCompat.ACTION_CLICK,
                c.getString(R.string.edit_item_action), null);

        h.plus.setOnClickListener(v -> {
            int before = item.quantity;
            item.quantity++;
            notifyItemChanged(h.getBindingAdapterPosition());
            listener.onQuantityChanged(item, before);
        });
        h.minus.setOnClickListener(v -> {
            if (item.quantity > 0) {
                int before = item.quantity;
                item.quantity--;
                notifyItemChanged(h.getBindingAdapterPosition());
                listener.onQuantityChanged(item, before);
            }
        });
        h.delete.setOnClickListener(v -> listener.onDelete(item));
    }

    /** "SKU BC-100 · Aisle 4, Bin C", or whichever half exists. */
    private static String detailLine(Context c, Item item) {
        boolean hasSku = !item.sku.isEmpty();
        boolean hasLoc = item.location != null && !item.location.isEmpty();
        if (hasSku && hasLoc) return c.getString(R.string.sku_loc_fmt, item.sku, item.location);
        if (hasSku) return c.getString(R.string.sku_fmt, item.sku);
        if (hasLoc) return item.location;
        return "";
    }

    @Override
    public int getItemCount() {
        return shown.size();
    }

    public static class Holder extends RecyclerView.ViewHolder {
        final TextView name, sku, qty, status;
        final ImageButton plus, minus, delete;

        Holder(View v) {
            super(v);
            name = v.findViewById(R.id.itemName);
            sku = v.findViewById(R.id.itemSku);
            qty = v.findViewById(R.id.qtyText);
            status = v.findViewById(R.id.statusLabel);
            plus = v.findViewById(R.id.plusButton);
            minus = v.findViewById(R.id.minusButton);
            delete = v.findViewById(R.id.deleteButton);
        }
    }
}
