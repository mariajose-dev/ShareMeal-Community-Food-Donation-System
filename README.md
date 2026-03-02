# 🍽 ShareMeal – Community Food Donation System

## 📌 Overview

**ShareMeal** is a Community Food Donation System designed to reduce food wastage and enable efficient redistribution of surplus food to NGOs.

The system connects **Donors (Restaurants & Individuals)** with **NGOs**, ensuring real-time tracking, transparency, and structured food collection management.

This project aims to bridge the gap between food surplus and food scarcity using a secure and accountable digital solution.

---

## 🎯 Objectives

- Reduce food wastage  
- Enable efficient food redistribution  
- Track donation lifecycle transparently  
- Provide role-based system control  
- Measure food saved impact (in Kg)

---

## 👥 User Roles

### 🔹 Admin

- View and manage Donors & NGOs  
- Activate / Deactivate accounts  
- View system-wide statistics  
- Monitor all donations  
- View full collection details  
- Track total food saved (Kg)

### 🔹 Donor (Restaurant / Individual)

- Add food donations  
- Edit / Cancel pending donations  
- View donation status  
- Track total food saved (Kg)  
- Edit profile & change password  

### 🔹 NGO

- View available donations (with filters)  
- Initiate collection  
- Mark collection as completed  
- Track active pickups & completed collections  
- View total food collected (Kg)  
- Edit profile & change password  

---

## 🔄 Donation Status Workflow

Each donation moves through structured states:

- `PENDING`
- `COLLECTION_INITIATED`
- `COLLECTED`
- `EXPIRED`
- `CANCELLED`

The system automatically updates expired donations based on expiry time.

---

## 🧮 Impact Tracking

The system calculates:

- ✅ Total food saved (Donor perspective)  
- ✅ Total food collected (NGO perspective)  
- ✅ System-wide food saved (Admin perspective)  

Only `COLLECTED` donations contribute to food saved metrics.

---

## 🗄 Database Schema

### Core Tables

- `users`
- `donor`
- `ngo`
- `food_donation`
- `collection`

The database ensures:

- Foreign key relationships  
- Status constraints  
- Cascade deletion  
- Timestamp tracking  
- Data validation rules  

---

## 🛠 Tech Stack

- **Language:** Java (JDK 21)  
- **UI Framework:** Java Swing  
- **IDE:** NetBeans 22  
- **Database:** Oracle 23ai  
- **JDBC Driver:** ojdbc11  
- **Architecture:** Desktop-based modular structure  

---

## 🔐 Security Features

- Role-based authentication (Admin / Donor / NGO)  
- Password validation  
- Profile update validation  
- Input format validation (Phone, Pincode, Names)  
- Status-based action control  
- Controlled collection lifecycle  

---

## 📊 Admin Dashboard Features

- View Donors & NGOs  
- Activate / Deactivate accounts  
- View all donations  
- View all collections (Who collected what & when)  
- View total food saved (Kg)  
- System statistics overview  

---

## 📦 NGO Dashboard Features

- Filter donations by:
  - Food Type  
  - Locality  
  - Pincode  
  - Donor Type  
- Initiate collection  
- Complete collection  
- View collection history with dynamic status filtering  
- Track impact metrics  

---

## 🧾 Donor Dashboard Features

- Add donation (with optional image)  
- Edit pending donations  
- Cancel pending donations  
- Auto-expiry handling  
- View detailed statistics  
- Track total food saved  

---

## 🌍 Sustainable Development Goals (SDGs)

This project aligns with:

- **SDG 2 – Zero Hunger**  
- **SDG 12 – Responsible Consumption and Production**

By redistributing surplus food, ShareMeal promotes sustainable food systems and reduces waste.

---

## 🚀 Future Enhancements

- Graphical analytics dashboard  
- Monthly impact reports  
- CO₂ reduction calculation  
- Email notifications  
- Export reports (PDF)  
- Mobile or Web version  

---

## 📌 Conclusion

ShareMeal demonstrates how technology can be used to create social impact.  
By integrating structured workflows, secure role management, and impact tracking, the system provides a scalable model for food redistribution and waste reduction.

---

## 👩‍💻 Developed By

Maria Jose  
