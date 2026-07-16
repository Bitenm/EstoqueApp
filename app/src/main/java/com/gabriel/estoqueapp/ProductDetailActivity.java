package com.gabriel.estoqueapp;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.gabriel.estoqueapp.model.Product;

import java.util.Locale;

public class ProductDetailActivity extends AppCompatActivity {

    public static final String EXTRA_PRODUCT = "extra_product";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);
        setTitle(getString(R.string.title_product_detail));

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        Product produto = (Product) getIntent().getSerializableExtra(EXTRA_PRODUCT);
        if (produto == null) {
            finish();
            return;
        }

        ImageView imageProduct = findViewById(R.id.imageProductDetail);
        TextView textTitle = findViewById(R.id.textTitleDetail);
        TextView textPrice = findViewById(R.id.textPriceDetail);
        TextView textCategory = findViewById(R.id.textCategoryDetail);
        TextView textRating = findViewById(R.id.textRatingDetail);
        TextView textDescription = findViewById(R.id.textDescriptionDetail);

        Glide.with(this).load(produto.getImage()).into(imageProduct);
        textTitle.setText(produto.getTitle());
        textPrice.setText(String.format(Locale.getDefault(), "R$ %.2f", produto.getPrice()));
        textCategory.setText(produto.getCategory());
        textDescription.setText(produto.getDescription());

        if (produto.getRating() != null) {
            textRating.setText(String.format(Locale.getDefault(), "%.1f ★ (%d avaliacoes)",
                    produto.getRating().getRate(), produto.getRating().getCount()));
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
