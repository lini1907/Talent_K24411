package com.lethinhyennhi.models;

import java.util.ArrayList;

public class FakeAPI {
    public static ArrayList<Category> genCategories()
    {
        ArrayList<Category> categories=new ArrayList<>();
        categories.add(new Category(1,"Soft-Drink"));
        categories.add(new Category(2,"Beer"));
        categories.add(new Category(3,"Alcohol"));
        categories.add(new Category(4,"Fast-food"));
        categories.add(new Category(5,"Vegetables"));
        return categories;
    }
    public static ArrayList<Customer> genCustomers(int n)
    {
        ArrayList<Customer> customers = new ArrayList<>();

        String[] lastNames = {"Nguyễn", "Trần", "Lê", "Phạm", "Vũ", "Đoàn", "Ngô", "Bùi", "Hoàng", "Đặng"};
        String[] middleMale = {"Văn", "Hoàng", "Minh", "Anh", "Quốc", "Đức"};
        String[] middleFemale = {"Thị", "Kim", "Ngọc", "Thu", "Bích", "Phương"};
        String[] firstNamesMale = {"An", "Cường", "Đức", "Giang", "Hùng", "Bảo", "Tuấn", "Khang", "Nam", "Phúc"};
        String[] firstNamesFemale = {"Bích", "Em", "Hoa", "Liên", "Mai", "Nhi", "Quyên", "Trang", "Tuyết", "Yến"};

        String[] storeAddresses = {
            "120 Trần Hưng Đạo, Phường Phạm Ngũ Lão, Quận 1, TP.HCM",
            "456 Nguyễn Thị Minh Khai, Phường 5, Quận 3, TP.HCM",
            "789 Lê Duẩn, Phường Nguyễn Du, Quận Hai Bà Trưng, Hà Nội",
            "150 Đường Cầu Giấy, Phường Quan Hoa, Quận Cầu Giấy, Hà Nội",
            "234 Võ Văn Ngân, Phường Bình Thọ, TP. Thủ Đức, TP.HCM",
            "12 Nguyễn Văn Linh, Phường Nam Dương, Quận Hải Châu, Đà Nẵng",
            "345 Bạch Đằng, Phường 15, Quận Bình Thạnh, TP.HCM",
            "88 Nguyễn Trãi, Phường 3, Quận 5, TP.HCM",
            "99 Trần Phú, Phường Cầu Đất, Quận Ngô Quyền, Hải Phòng",
            "56 Nguyễn Văn Cừ, Phường An Hòa, Quận Ninh Kiều, Cần Thơ"
        };

        for (int i = 1; i <= n; i++) {
            boolean gender = (i % 2 != 0); // true: Nam, false: Nữ
            String name;
            if (gender) {
                String lName = lastNames[(i - 1) % lastNames.length];
                String mName = middleMale[(i - 1) % middleMale.length];
                String fName = firstNamesMale[(i - 1) % firstNamesMale.length];
                name = lName + " " + mName + " " + fName;
            } else {
                String lName = lastNames[(i - 1) % lastNames.length];
                String mName = middleFemale[(i - 1) % middleFemale.length];
                String fName = firstNamesFemale[(i - 1) % firstNamesFemale.length];
                name = lName + " " + mName + " " + fName;
            }

            String email = "customer" + i + "@gmail.com";
            String password = "pass" + (100 + i);
            String phone = String.format(java.util.Locale.US, "09%08d", (10000000 + i * 12345) % 90000000);
            String address = storeAddresses[(i - 1) % storeAddresses.length];

            // Sử dụng constructor đầy đủ đối số
            Customer customer = new Customer(i, name, email, password, phone, gender, address);
            customers.add(customer);
        }

        return customers;
    }
}
