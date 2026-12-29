package com.example.safebuddyproject;

import android.content.Intent;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import androidx.core.graphics.Insets;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.example.safebuddyproject.data.UserManager;
import com.example.safebuddyproject.data.model.EmergencyContact;
import com.example.safebuddyproject.features.EditProfileActivity;
import com.example.safebuddyproject.features.OcrScanActivity;
import com.example.safebuddyproject.features.ReportAccidentActivity;
import com.example.safebuddyproject.features.SafetyTipsActivity;
import com.example.safebuddyproject.features.SafetyWebActivity;
import com.example.safebuddyproject.features.SosActivity;
import com.example.safebuddyproject.features.SosController;
import com.example.safebuddyproject.ui.adapters.EmergencyContactAdapter;
import com.example.safebuddyproject.ui.login.WelcomeActivity;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.tabs.TabLayout;

import java.util.List;

public class DashboardActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private ActionBarDrawerToggle toggle;
    private TabLayout tabLayout;
    private ScrollView layoutDashboardTab;
    private View layoutContactsTab;
    private ListView listViewContacts;
    private EmergencyContactAdapter contactAdapter;
    private List<EmergencyContact> contactList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_dashboard);

        // System Window Insets Configuration (Status Bar / Toolbar overlap fix)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.drawer_layout), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(0, 0, 0, systemBars.bottom);
            return insets;
        });

        // Setup Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("SafeBuddy Dashboard");
        }

        ViewCompat.setOnApplyWindowInsetsListener(toolbar, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            return insets;
        });
        // Setup Navigation Drawer
        drawerLayout = findViewById(R.id.drawer_layout);
        NavigationView navigationView = findViewById(R.id.navigation_view);
        toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();
        navigationView.setNavigationItemSelectedListener(item -> {
            drawerLayout.closeDrawers();
            int id = item.getItemId();
            if (id == R.id.nav_dashboard) {
                if (tabLayout.getTabAt(0) != null) {
                    tabLayout.selectTab(tabLayout.getTabAt(0));
                }
                return true;
            } else if (id == R.id.nav_sos) {
                startActivity(new Intent(DashboardActivity.this, SosActivity.class));
                return true;
            } else if (id == R.id.nav_report) {
                startActivity(new Intent(DashboardActivity.this, ReportAccidentActivity.class));
                return true;
            } else if (id == R.id.nav_tips) {
                startActivity(new Intent(DashboardActivity.this, SafetyTipsActivity.class));
                return true;
            } else if (id == R.id.nav_web) {
                startActivity(new Intent(DashboardActivity.this, SafetyWebActivity.class));
                return true;
            } else if (id == R.id.nav_ocr) {
                startActivity(new Intent(DashboardActivity.this, OcrScanActivity.class));
                return true;
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(DashboardActivity.this, EditProfileActivity.class));
                return true;
            } else if (id == R.id.nav_logout) {
                performLogout();
                return true;
            }
            return false;
        });

        // Setup Tab Navigation
        tabLayout = findViewById(R.id.tab_layout);
        layoutDashboardTab = findViewById(R.id.layout_dashboard_tab);
        layoutContactsTab = findViewById(R.id.layout_contacts_tab);
        tabLayout.addTab(tabLayout.newTab().setText("Dashboard Hub"));
        tabLayout.addTab(tabLayout.newTab().setText("Emergency Contacts"));
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                if (tab.getPosition() == 0) {
                    layoutDashboardTab.setVisibility(View.VISIBLE);
                    layoutContactsTab.setVisibility(View.GONE);
                } else {
                    layoutDashboardTab.setVisibility(View.GONE);
                    layoutContactsTab.setVisibility(View.VISIBLE);
                }
            }
            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}
            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
        // Restore tab state during rotation
        int savedTab = savedInstanceState != null ? savedInstanceState.getInt("selected_tab", 0) : 0;
        if (tabLayout.getTabAt(savedTab) != null) {
            tabLayout.selectTab(tabLayout.getTabAt(savedTab));
        }

        // Dashboard Module Card Clicks
        CardView cardSos = findViewById(R.id.card_sos);
        CardView cardReportAccident = findViewById(R.id.card_report_accident);
        CardView cardSafetyTips = findViewById(R.id.card_safety_tips);
        CardView cardEditProfile = findViewById(R.id.card_edit_profile);
        CardView cardOcrScanner = findViewById(R.id.card_ocr_scanner);
        CardView cardSafetyWebPortal = findViewById(R.id.card_safety_web_portal);
        Button btnLogout = findViewById(R.id.btn_logout);

        cardSos.setOnClickListener(v -> SosController.triggerSos(DashboardActivity.this));
        cardReportAccident.setOnClickListener(v -> startActivity(new Intent(DashboardActivity.this, ReportAccidentActivity.class)));
        cardSafetyTips.setOnClickListener(v -> startActivity(new Intent(DashboardActivity.this, SafetyTipsActivity.class)));
        cardEditProfile.setOnClickListener(v -> startActivity(new Intent(DashboardActivity.this, EditProfileActivity.class)));
        cardOcrScanner.setOnClickListener(v -> startActivity(new Intent(DashboardActivity.this, OcrScanActivity.class)));
        cardSafetyWebPortal.setOnClickListener(v -> startActivity(new Intent(DashboardActivity.this, SafetyWebActivity.class)));
        btnLogout.setOnClickListener(v -> performLogout());

        // Setup Emergency Contacts Adapter and Data Source Integration
        listViewContacts = findViewById(R.id.listViewContacts);
        Button btnAddContact = findViewById(R.id.btnAddContact);

        loadEmergencyContacts();

        // Register ListView for Context Menu
        registerForContextMenu(listViewContacts);

        btnAddContact.setOnClickListener(v -> showAddOrEditContactDialog(null));

        // Modern Back Press Dispatcher for Navigation Drawer
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout != null && drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (tabLayout != null) {
            outState.putInt("selected_tab", tabLayout.getSelectedTabPosition());
        }
    }

    private void loadEmergencyContacts() {
        contactList = UserManager.getEmergencyContacts(this);
        contactAdapter = new EmergencyContactAdapter(this, contactList, new EmergencyContactAdapter.OnPopupMenuItemClickListener() {
            @Override
            public void onEditClick(EmergencyContact contact) {
                showAddOrEditContactDialog(contact);
            }

            @Override
            public void onDeleteClick(EmergencyContact contact) {
                deleteContact(contact);
            }
        });
        listViewContacts.setAdapter(contactAdapter);
    }

    private void deleteContact(EmergencyContact contact) {
        contactList.remove(contact);
        UserManager.saveEmergencyContacts(this, contactList);
        contactAdapter.notifyDataSetChanged();
        Toast.makeText(this, "Deleted contact: " + contact.getName(), Toast.LENGTH_SHORT).show();
    }

    private void showAddOrEditContactDialog(EmergencyContact existingContact) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(existingContact == null ? "Add Emergency Contact" : "Edit Emergency Contact");

        LinearLayout dialogLayout = new LinearLayout(this);
        dialogLayout.setOrientation(LinearLayout.VERTICAL);
        dialogLayout.setPadding(40, 30, 40, 20);

        final EditText etName = new EditText(this);
        etName.setHint("Contact Name (e.g. Sarah)");
        if (existingContact != null) etName.setText(existingContact.getName());
        dialogLayout.addView(etName);

        final EditText etRelation = new EditText(this);
        etRelation.setHint("Relationship (e.g. Sister)");
        if (existingContact != null) etRelation.setText(existingContact.getRelationship());
        dialogLayout.addView(etRelation);

        final EditText etPhone = new EditText(this);
        etPhone.setHint("Phone Number (+1234567890)");
        if (existingContact != null) etPhone.setText(existingContact.getPhoneNumber());
        dialogLayout.addView(etPhone);

        builder.setView(dialogLayout);

        builder.setPositiveButton("Save", (dialog, which) -> {
            String name = etName.getText().toString().trim();
            String relation = etRelation.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();

            if (name.isEmpty() || phone.isEmpty()) {
                Toast.makeText(DashboardActivity.this, "Name and Phone are required", Toast.LENGTH_SHORT).show();
                return;
            }

            if (existingContact == null) {
                String id = String.valueOf(System.currentTimeMillis());
                contactList.add(new EmergencyContact(id, name, relation.isEmpty() ? "Family" : relation, phone));
                Toast.makeText(this, "Added contact successfully", Toast.LENGTH_SHORT).show();
            } else {
                existingContact.setName(name);
                existingContact.setRelationship(relation);
                existingContact.setPhoneNumber(phone);
                Toast.makeText(this, "Updated contact successfully", Toast.LENGTH_SHORT).show();
            }

            UserManager.saveEmergencyContacts(DashboardActivity.this, contactList);
            contactAdapter.notifyDataSetChanged();
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    // Options Menu
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.options_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (toggle.onOptionsItemSelected(item)) {
            return true;
        }
        int id = item.getItemId();
        if (id == R.id.action_settings) {
            Toast.makeText(this, "SafeBuddy Settings", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_about) {
            Toast.makeText(this, "SafeBuddy v1.0 - Emergency Safety App", Toast.LENGTH_LONG).show();
            return true;
        } else if (id == R.id.action_logout) {
            performLogout();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // Context Menu for ListView items
    @Override
    public void onCreateContextMenu(@NonNull ContextMenu menu, @NonNull View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        if (v.getId() == R.id.listViewContacts) {
            menu.setHeaderTitle("Contact Actions");
            menu.add(0, 101, 0, "Edit Contact");
            menu.add(0, 102, 1, "Delete Contact");
        }
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        AdapterView.AdapterContextMenuInfo info = (AdapterView.AdapterContextMenuInfo) item.getMenuInfo();
        if (info != null) {
            int position = info.position;
            if (position >= 0 && position < contactList.size()) {
                EmergencyContact contact = contactList.get(position);
                if (item.getItemId() == 101) {
                    showAddOrEditContactDialog(contact);
                    return true;
                } else if (item.getItemId() == 102) {
                    deleteContact(contact);
                    return true;
                }
            }
        }
        return super.onContextItemSelected(item);
    }

    private void performLogout() {
        UserManager.logout(this);
        Toast.makeText(this, "🚪 Logged out of SafeBuddy successfully.", Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(DashboardActivity.this, WelcomeActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
