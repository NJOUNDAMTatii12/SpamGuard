package com.supptic.spamguard.ui;

import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.supptic.spamguard.R;
import com.supptic.spamguard.viewmodel.AnalyseViewModel;

public class HistoriqueActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_historique);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
        toolbar.inflateMenu(R.menu.menu_historique);

        AnalyseViewModel viewModel = new ViewModelProvider(this).get(AnalyseViewModel.class);
        AnalyseAdapter adapter = new AnalyseAdapter();
        RecyclerView recycler = findViewById(R.id.recyclerHistorique);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.setAdapter(adapter);

        View vueVide = findViewById(R.id.layoutVide);
        viewModel.getHistorique().observe(this, analyses -> {
            adapter.submitList(analyses);
            boolean vide = analyses == null || analyses.isEmpty();
            vueVide.setVisibility(vide ? View.VISIBLE : View.GONE);
            recycler.setVisibility(vide ? View.GONE : View.VISIBLE);
        });

        toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_vider) {
                viewModel.viderHistorique();
                return true;
            }
            return false;
        });
    }
}
