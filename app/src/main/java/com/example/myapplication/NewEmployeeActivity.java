package com.example.myapplication;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class NewEmployeeActivity extends AppCompatActivity {

    private TextInputEditText etNewEmployeeName, etNewEmployeeAge, etNewEmployeeSalary, etNewEmployeeImageUrl;
    private Button btnCreate;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_new_employee);

        etNewEmployeeName = findViewById(R.id.etNewEmployeeName);
        etNewEmployeeAge = findViewById(R.id.etNewEmployeeAge);
        etNewEmployeeSalary = findViewById(R.id.etNewEmployeeSalary);
        etNewEmployeeImageUrl = findViewById(R.id.etNewEmployeeImageUrl);
        btnCreate = findViewById(R.id.btnCreate);

        apiService = ApiClient.getApiService();

        btnCreate.setOnClickListener(v -> createEmployee());
    }

    private void createEmployee() {
        String name = etNewEmployeeName.getText().toString().trim();
        String ageStr = etNewEmployeeAge.getText().toString().trim();
        String salaryStr = etNewEmployeeSalary.getText().toString().trim();
        String imageUrl = etNewEmployeeImageUrl.getText().toString().trim();

        if (name.isEmpty() || ageStr.isEmpty() || salaryStr.isEmpty()) {
            Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        int age = Integer.parseInt(ageStr);
        int salary = Integer.parseInt(salaryStr);

        Employee employee = new Employee();
        employee.setEmployee_name(name);
        employee.setEmployee_age(age);
        employee.setEmployee_salary(salary);
        employee.setProfile_image(imageUrl.isEmpty() ? "" : imageUrl);

        apiService.createEmployee(employee).enqueue(new Callback<Employee>() {
            @Override
            public void onResponse(Call<Employee> call, Response<Employee> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(NewEmployeeActivity.this, "Employee created successfully", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(NewEmployeeActivity.this, "Failed to create employee", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Employee> call, Throwable t) {
                Toast.makeText(NewEmployeeActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
