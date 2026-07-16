package com.gabriel.estoqueapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.gabriel.estoqueapp.adapter.ProductAdapter;
import com.gabriel.estoqueapp.model.Product;
import com.gabriel.estoqueapp.network.ApiService;
import com.gabriel.estoqueapp.network.RetrofitClient;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProductListActivity extends AppCompatActivity implements ProductAdapter.OnProductClickListener {

    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private EditText editSearch;
    private SwipeRefreshLayout swipeRefresh;
    private ProductAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_list);
        setTitle(getString(R.string.title_product_list));

        recyclerView = findViewById(R.id.recyclerProducts);
        progressBar = findViewById(R.id.progressBar);
        editSearch = findViewById(R.id.editSearch);
        swipeRefresh = findViewById(R.id.swipeRefresh);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ProductAdapter(this);
        recyclerView.setAdapter(adapter);

        swipeRefresh.setColorSchemeResources(R.color.colorAccent);
        swipeRefresh.setOnRefreshListener(this::carregarProdutos);

        editSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filtrar(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        carregarProdutos();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_product_list, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            confirmarLogout();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void confirmarLogout() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.action_sair)
                .setMessage(R.string.msg_confirmar_logout)
                .setPositiveButton(R.string.action_sair, (dialog, which) -> fazerLogout())
                .setNegativeButton(R.string.action_cancelar, null)
                .show();
    }

    private void fazerLogout() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void carregarProdutos() {
        // Se o SwipeRefreshLayout já está mostrando seu próprio indicador
        // (usuário puxou a lista pra atualizar), não precisa duplicar com a ProgressBar central.
        final boolean isRefreshManual = swipeRefresh.isRefreshing();
        if (!isRefreshManual) {
            progressBar.setVisibility(View.VISIBLE);
        }

        ApiService apiService = RetrofitClient.getClient().create(ApiService.class);
        apiService.getProducts().enqueue(new Callback<List<Product>>() {
            @Override
            public void onResponse(Call<List<Product>> call, Response<List<Product>> response) {
                progressBar.setVisibility(View.GONE);
                swipeRefresh.setRefreshing(false);

                if (response.isSuccessful() && response.body() != null) {
                    adapter.setProdutos(response.body());
                    if (isRefreshManual) {
                        Toast.makeText(ProductListActivity.this,
                                "Produtos atualizados! (nova chamada à API)", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(ProductListActivity.this,
                            "Erro ao buscar produtos: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Product>> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                swipeRefresh.setRefreshing(false);
                Toast.makeText(ProductListActivity.this,
                        "Falha de conexão: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onProductClick(Product produto) {
        Intent intent = new Intent(this, ProductDetailActivity.class);
        intent.putExtra(ProductDetailActivity.EXTRA_PRODUCT, produto);
        startActivity(intent);
    }
}
