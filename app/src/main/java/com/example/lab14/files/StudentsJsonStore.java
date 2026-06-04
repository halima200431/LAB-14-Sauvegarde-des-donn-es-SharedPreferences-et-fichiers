package com.example.lab14.files;

import android.content.Context;

import com.example.lab14.model.Student;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public final class StudentsJsonStore {

    public static final String FILE_NAME = "students.json";

    private StudentsJsonStore() {}

    public static void save(Context context, List<Student> students) throws Exception {
        JSONArray arr = new JSONArray();

        for (Student s : students) {
            JSONObject obj = new JSONObject();
            obj.put("id", s.id);
            obj.put("name", s.name);
            obj.put("age", s.age);
            arr.put(obj);
        }

        InternalTextStore.writeUtf8(context, FILE_NAME, arr.toString());
    }

    public static List<Student> load(Context context) {
        try {
            String json = InternalTextStore.readUtf8(context, FILE_NAME);
            JSONArray arr = new JSONArray(json);

            List<Student> students = new ArrayList<>();

            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);

                Student s = new Student(
                        obj.getInt("id"),
                        obj.getString("name"),
                        obj.getInt("age")
                );

                students.add(s);
            }

            return students;

        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    public static boolean delete(Context context) {
        return context.deleteFile(FILE_NAME);
    }
}