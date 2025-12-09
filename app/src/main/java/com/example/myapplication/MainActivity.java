package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private ListView lvEmployees;
    private EmployeeAdapter adapter;
    private List<Employee> employeeList;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        lvEmployees = findViewById(R.id.lvEmployees);
        employeeList = new ArrayList<>();
        adapter = new EmployeeAdapter(this, employeeList);
        lvEmployees.setAdapter(adapter);

        apiService = ApiClient.getApiService();

        loadEmployees();

        lvEmployees.setOnItemClickListener((parent, view, position, id) -> {
            Employee employee = employeeList.get(position);
            Intent intent = new Intent(MainActivity.this, EmployeeDetailActivity.class);
            intent.putExtra("employee_id", employee.getId());
            intent.putExtra("employee_name", employee.getEmployee_name());
            intent.putExtra("employee_age", employee.getEmployee_age());
            intent.putExtra("employee_salary", employee.getEmployee_salary());
            intent.putExtra("profile_image", employee.getProfile_image());
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadEmployees();
    }

    private void loadEmployees() {
        apiService.getEmployees().enqueue(new Callback<List<Employee>>() {
            @Override
            public void onResponse(Call<List<Employee>> call, Response<List<Employee>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    employeeList.clear();
                    employeeList.addAll(response.body());
                    adapter.notifyDataSetChanged();
                } else {
                    Toast.makeText(MainActivity.this, "Failed to load employees", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Employee>> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.menu_new) {
            Intent intent = new Intent(MainActivity.this, NewEmployeeActivity.class);
            startActivity(intent);
            return true;
        } else if (id == R.id.menu_delete) {
            deleteSelectedEmployees();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void deleteSelectedEmployees() {
        List<Employee> selectedEmployees = new ArrayList<>();
        for (Employee employee : employeeList) {
            if (employee.isSelected()) {
                selectedEmployees.add(employee);
            }
        }

        if (selectedEmployees.isEmpty()) {
            Toast.makeText(this, "No employees selected", Toast.LENGTH_SHORT).show();
            return;
        }

        final int totalToDelete = selectedEmployees.size();
        final int[] deletedCount = {0};

        for (Employee employee : selectedEmployees) {
            apiService.deleteEmployee(employee.getId()).enqueue(new Callback<okhttp3.ResponseBody>() {
                @Override
                public void onResponse(Call<okhttp3.ResponseBody> call, Response<okhttp3.ResponseBody> response) {
                    deletedCount[0]++;
                    if (deletedCount[0] == totalToDelete) {
                        runOnUiThread(() -> {
                            loadEmployees();
                            Toast.makeText(MainActivity.this, "Deleted " + totalToDelete + " employee(s)", Toast.LENGTH_SHORT).show();
                        });
                    }
                }

                @Override
                public void onFailure(Call<okhttp3.ResponseBody> call, Throwable t) {
                    Toast.makeText(MainActivity.this, "Failed to delete: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        }
    }
}
