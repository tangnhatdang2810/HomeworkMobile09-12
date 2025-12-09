package com.example.myapplication;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.android.material.textfield.TextInputEditText;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EmployeeDetailActivity extends AppCompatActivity {

    private ImageView ivEmployeeAvatar;
    private TextInputEditText etEmployeeName, etEmployeeAge, etEmployeeSalary, etEmployeeImageUrl;
    private Button btnSave;
    private ApiService apiService;
    private String employeeId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_employee_detail);

        ivEmployeeAvatar = findViewById(R.id.ivEmployeeAvatar);
        etEmployeeName = findViewById(R.id.etEmployeeName);
        etEmployeeAge = findViewById(R.id.etEmployeeAge);
        etEmployeeSalary = findViewById(R.id.etEmployeeSalary);
        etEmployeeImageUrl = findViewById(R.id.etEmployeeImageUrl);
        btnSave = findViewById(R.id.btnSave);

        apiService = ApiClient.getApiService();

        // Get data from intent
        employeeId = getIntent().getStringExtra("employee_id");
        String employeeName = getIntent().getStringExtra("employee_name");
        int employeeAge = getIntent().getIntExtra("employee_age", 0);
        int employeeSalary = getIntent().getIntExtra("employee_salary", 0);
        String profileImage = getIntent().getStringExtra("profile_image");

        // Display data
        etEmployeeName.setText(employeeName);
        etEmployeeAge.setText(String.valueOf(employeeAge));
        etEmployeeSalary.setText(String.valueOf(employeeSalary));
        etEmployeeImageUrl.setText(profileImage);

        // Load avatar using Glide
        if (profileImage != null && !profileImage.isEmpty()) {
            Glide.with(this)
                    .load(profileImage)
                    .placeholder(android.R.color.darker_gray)
                    .error(android.R.color.darker_gray)
                    .into(ivEmployeeAvatar);
        }

        btnSave.setOnClickListener(v -> updateEmployee());
    }

    private void updateEmployee() {
        String name = etEmployeeName.getText().toString().trim();
        String ageStr = etEmployeeAge.getText().toString().trim();
        String salaryStr = etEmployeeSalary.getText().toString().trim();
        String imageUrl = etEmployeeImageUrl.getText().toString().trim();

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
        employee.setProfile_image(imageUrl);

        apiService.updateEmployee(employeeId, employee).enqueue(new Callback<Employee>() {
            @Override
            public void onResponse(Call<Employee> call, Response<Employee> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(EmployeeDetailActivity.this, "Employee updated successfully", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(EmployeeDetailActivity.this, "Failed to update employee", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Employee> call, Throwable t) {
                Toast.makeText(EmployeeDetailActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
