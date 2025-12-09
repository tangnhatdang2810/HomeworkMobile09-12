package com.example.myapplication;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import android.widget.TextView;

import java.util.List;

public class EmployeeAdapter extends BaseAdapter {
    private Context context;
    private List<Employee> employeeList;

    public EmployeeAdapter(Context context, List<Employee> employeeList) {
        this.context = context;
        this.employeeList = employeeList;
    }

    @Override
    public int getCount() {
        return employeeList != null ? employeeList.size() : 0;
    }

    @Override
    public Object getItem(int position) {
        return employeeList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;

        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_employee, parent, false);
            holder = new ViewHolder();
            holder.tvOrderNumber = convertView.findViewById(R.id.tvOrderNumber);
            holder.tvEmployeeName = convertView.findViewById(R.id.tvEmployeeName);
            holder.tvEmployeeAge = convertView.findViewById(R.id.tvEmployeeAge);
            holder.cbSelectEmployee = convertView.findViewById(R.id.cbSelectEmployee);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Employee employee = employeeList.get(position);
        holder.tvOrderNumber.setText("#" + (position + 1));
        holder.tvEmployeeName.setText(employee.getEmployee_name());
        holder.tvEmployeeAge.setText("Age: " + employee.getEmployee_age());
        holder.cbSelectEmployee.setChecked(employee.isSelected());

        // Handle checkbox click
        holder.cbSelectEmployee.setOnClickListener(v -> {
            employee.setSelected(((CheckBox) v).isChecked());
        });

        return convertView;
    }

    public void updateList(List<Employee> newList) {
        this.employeeList = newList;
        notifyDataSetChanged();
    }

    public List<Employee> getEmployeeList() {
        return employeeList;
    }

    static class ViewHolder {
        TextView tvOrderNumber;
        TextView tvEmployeeName;
        TextView tvEmployeeAge;
        CheckBox cbSelectEmployee;
    }
}
