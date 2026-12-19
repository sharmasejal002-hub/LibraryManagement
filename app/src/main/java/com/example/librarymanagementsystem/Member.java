package com.example.librarymanagementsystem;

public class Member {

    private String id;
    private String name;
    private String studentId;
    private String course;
    private String email;
    private String phone;

    // Required empty constructor for Firebase
    public Member() {
    }

    public Member(String id, String name, String studentId,
                  String course, String email, String phone) {

        this.id = id;
        this.name = name;
        this.studentId = studentId;
        this.course = course;
        this.email = email;
        this.phone = phone;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getCourse() {
        return course;
    }

    public void setCourse(String course) {
        this.course = course;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}