package com.example.app_despesas;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.view.Menu;

import com.google.android.material.navigation.NavigationView;

import androidx.annotation.NonNull;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.appcompat.app.AppCompatActivity;

import com.example.app_despesas.databinding.ActivityMainBinding;
import android.widget.TextView;

import com.example.app_despesas.ui.account.AccountManager;

public class MainActivity extends AppCompatActivity implements AccountManager.AccountUpdateListener {

    private AppBarConfiguration mAppBarConfiguration;
    private ActivityMainBinding binding;
    private TextView tvUserName;
    private TextView tvUserEmail;
    private AccountManager accountManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        DrawerLayout drawer = binding.drawerLayout;
        NavigationView navigationView = binding.navView;
        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_main);

        // Inicializar AccountManager
        accountManager = new AccountManager(this, this);

        // Configurar informações do usuário no header
        View headerView = navigationView.getHeaderView(0);
        tvUserName = headerView.findViewById(R.id.tvUserName);
        tvUserEmail = headerView.findViewById(R.id.tvUserEmail);

        updateUserInfo();

        // Configurar navegação sem ActionBar
        NavigationUI.setupWithNavController(navigationView, navController);

        // Configurar listener para o menu de navegação
        navigationView.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int id = item.getItemId();

                if (id == R.id.nav_logout) {
                    // Mostrar confirmação antes de sair
                    accountManager.showLogoutConfirmation();
                    drawer.closeDrawers();
                    return true;
                } else if (id == R.id.nav_edit_account) {
                    // Mostrar dialog de edição de conta
                    accountManager.showEditAccountDialog();
                    drawer.closeDrawers();
                    return true;
                } else if (id == R.id.nav_delete_account) {
                    // Mostrar confirmação de exclusão de conta
                    accountManager.showDeleteAccountConfirmation();
                    drawer.closeDrawers();
                    return true;
                } else {
                    // Para outros itens, usar navegação padrão
                    NavigationUI.onNavDestinationSelected(item, navController);
                    drawer.closeDrawers();
                    return true;
                }
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.main, menu);
        return true;
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateUserInfo();
    }

    /**
     * Atualiza as informações do usuário no header do menu
     */
    private void updateUserInfo() {
        if (accountManager != null) {
            accountManager.updateUserInfo(tvUserName, tvUserEmail);
        }
    }

    /**
     * Callback chamado quando a conta do usuário é atualizada
     */
    @Override
    public void onAccountUpdated() {
        updateUserInfo();
    }
}
