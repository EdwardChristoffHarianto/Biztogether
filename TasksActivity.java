package com.example.biztogether;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.widget.AppCompatButton;
import android.widget.Toast;

import java.util.List;

public class TasksActivity extends LifecycleActivity {
    private DatabaseHelper database;
    private SessionManager session;
    private long workspaceId;
    private LinearLayout taskList;
    private TextView taskSummary;
    private String selectedFilter = "ALL";
    private AppCompatButton[] filterButtons;
    private int[] filterIds = {
            R.id.filterAll, R.id.filterPending, R.id.filterOngoing, R.id.filterCompleted
    };
    private String[] filters = {"ALL", "PENDING", "ONGOING", "COMPLETED"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tasks);
        database = new DatabaseHelper(this);
        database.seedDemoDataIfEmpty();
        session = new SessionManager(this);
        workspaceId = session.getActiveWorkspaceId();
        taskList = findViewById(R.id.taskList);
        taskSummary = findViewById(R.id.taskSummary);
        filterButtons = new AppCompatButton[filterIds.length];
        for (int i = 0; i < filterIds.length; i++) {
            final int selected = i;
            filterButtons[i] = findViewById(filterIds[i]);
            filterButtons[i].setOnClickListener(view -> selectFilter(selected));
            AnimationUtils.applyPressScale(filterButtons[i]);
        }
        findViewById(R.id.addTaskButton).setOnClickListener(view ->
                AnimationUtils.startDrillDown(this, new Intent(this, AddTaskActivity.class)));
        BottomNavHelper.setup(this, BottomNavHelper.TASKS);
        selectFilter(0);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (database != null) {
            workspaceId = session.getActiveWorkspaceId();
            refreshTasks();
        }
    }

    private void selectFilter(int index) {
        selectedFilter = filters[index];
        for (int i = 0; i < filterButtons.length; i++) {
            boolean active = i == index;
            filterButtons[i].setBackgroundResource(active
                    ? R.drawable.bg_btn_primary : R.drawable.bg_btn_outline);
            filterButtons[i].setSupportBackgroundTintList(null);
            filterButtons[i].setTextColor(getColor(active
                    ? R.color.white : R.color.text_secondary));
        }
        refreshTasks();
    }

    private void refreshTasks() {
        if (workspaceId <= 0 || taskList == null) {
            return;
        }
        taskList.removeAllViews();
        List<BusinessTask> tasks = database.getTasks(workspaceId);
        int pending = 0;
        for (BusinessTask task : tasks) {
            if ("PENDING".equals(task.status)) {
                pending++;
            }
        }
        taskSummary.setText(tasks.size() + (tasks.size() == 1 ? " task · " : " tasks · ")
                + pending + " pending");
        int shown = 0;
        for (BusinessTask task : tasks) {
            if (!"ALL".equals(selectedFilter) && !selectedFilter.equals(task.status)) {
                continue;
            }
            View card = TaskAdapter.createCard(this, task, this::refreshTasks);
            LinearLayout.LayoutParams params = ScreenUtils.topMargin(this, 8);
            taskList.addView(card, params);
            shown++;
        }
        if (shown == 0) {
            taskList.addView(ScreenUtils.text(this, "No tasks match this filter.", 14,
                    getColor(R.color.text_secondary), false), ScreenUtils.topMargin(this, 16));
        }
        AnimationUtils.applyListEntrance(taskList);
    }
}
