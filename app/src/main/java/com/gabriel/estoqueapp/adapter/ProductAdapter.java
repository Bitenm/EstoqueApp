package com.gabriel.estoqueapp.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.gabriel.estoqueapp.R;
import com.gabriel.estoqueapp.model.Product;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    public interface OnProductClickListener {
        void onProductClick(Product produto);
    }

    private final List<Product> produtos = new ArrayList<>();
    private final OnProductClickListener listener;

    public ProductAdapter(OnProductClickListener listener) {
        this.listener = listener;
    }

    public void setProdutos(List<Product> novosProdutos) {
        produtos.clear();
        produtos.addAll(novosProdutos);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product produto = produtos.get(position);
        holder.bind(produto, listener);
    }

    @Override
    public int getItemCount() {
        return produtos.size();
    }

    static class ProductViewHolder extends RecyclerView.ViewHolder {

        private final ImageView imageProduct;
        private final TextView textTitle;
        private final TextView textPrice;

        ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            imageProduct = itemView.findViewById(R.id.imageProductItem);
            textTitle = itemView.findViewById(R.id.textTitleItem);
            textPrice = itemView.findViewById(R.id.textPriceItem);
        }

        void bind(final Product produto, final OnProductClickListener listener) {
            textTitle.setText(produto.getTitle());
            textPrice.setText(String.format(Locale.getDefault(), "R$ %.2f", produto.getPrice()));

            Glide.with(itemView.getContext())
                    .load(produto.getImage())
                    .into(imageProduct);

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onProductClick(produto);
                }
            });
        }
    }
}
