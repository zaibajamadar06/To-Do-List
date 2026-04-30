package com.tybca.todolist;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import androidx.appcompat.app.AlertDialog;
import android.content.DialogInterface;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.List;

public class MainActivity extends AppCompatActivity {
    Button add;
    LinearLayout layout;
    TaskDatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        add=findViewById(R.id.add);
        layout=findViewById(R.id.container);
        databaseHelper = new TaskDatabaseHelper(this);

        add.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v){
                showCreateTaskDialog();
            }
        });

        loadTasks();
    }
    private void showCreateTaskDialog(){
        AlertDialog.Builder builder=new AlertDialog.Builder(this);
        View view = getLayoutInflater().inflate(R.layout.dialog, null);

        final EditText name= view.findViewById(R.id.nameEdit);

        builder.setView(view);
        builder.setTitle("Enter your Task")
                .setPositiveButton("SAVE",new DialogInterface.OnClickListener(){
                    @Override
                    public void onClick (DialogInterface dialog,int which){
                        String taskName = name.getText().toString().trim();
                        if (!taskName.isEmpty()) {
                            databaseHelper.insertTask(taskName);
                            loadTasks();
                        }
                    }
                })
                .setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {

                    }
                });

        builder.create().show();
    }

    private void showEditTaskDialog(final long taskId, String currentTitle) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = getLayoutInflater().inflate(R.layout.dialog, null);
        final EditText name = view.findViewById(R.id.nameEdit);
        name.setText(currentTitle);
        name.setSelection(name.getText().length());

        builder.setView(view);
        builder.setTitle("Edit Task")
                .setPositiveButton("UPDATE", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        String updatedTitle = name.getText().toString().trim();
                        if (!updatedTitle.isEmpty()) {
                            databaseHelper.updateTask(taskId, updatedTitle);
                            loadTasks();
                        }
                    }
                })
                .setNegativeButton("Cancel", null);

        builder.create().show();
    }

    private void loadTasks() {
        layout.removeAllViews();
        List<TaskDatabaseHelper.TaskItem> tasks = databaseHelper.getAllTasks();
        for (TaskDatabaseHelper.TaskItem task : tasks) {
            addCard(task);
        }
    }

    private void addCard(final TaskDatabaseHelper.TaskItem task){
        final View view = getLayoutInflater().inflate(R.layout.card,null);

        TextView nameView = view.findViewById(R.id.name);
        Button edit = view.findViewById(R.id.edit);
        Button delete = view.findViewById(R.id.delete);
        nameView.setText(task.getTitle());

        edit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showEditTaskDialog(task.getId(), task.getTitle());
            }
        });

        delete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                databaseHelper.deleteTask(task.getId());
                loadTasks();
            }
        });
        layout.addView(view);
    }

}