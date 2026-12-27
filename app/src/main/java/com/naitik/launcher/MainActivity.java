package com.naitik.launcher;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTitle("Naitik Launcher");

        ListView listView = new ListView(this);
        setContentView(listView);

        List<String> names = new ArrayList<>();
        List<String> packages = new ArrayList<>();

        Intent intent = new Intent(Intent.ACTION_MAIN, null);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> apps = getPackageManager().queryIntentActivities(intent, 0);

        for (ResolveInfo ri : apps) {
            String pkg = ri.activityInfo.packageName;
            if (!pkg.equals(getPackageName())) {
                names.add(ri.loadLabel(getPackageManager()).toString());
                packages.add(pkg);
            }
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, names);
        listView.setAdapter(adapter);

        listView.setOnItemClickListener((parent, view, position, id) -> {
            Intent launch = getPackageManager().getLaunchIntentForPackage(packages.get(position));
            if (launch != null) startActivity(launch);
        });
    }
}
