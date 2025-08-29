\# 🏥 Hospital Management System (Java)



\## 📌 Overview

This is a Hospital Management System built in Java with support for patient management, doctor management, appointments, and secure login with OTP verification.  

The project is designed to streamline hospital operations such as managing patients, scheduling appointments, and doctor records while maintaining data security and ease of access.



---



\## 🚀 Features

\- 👨‍⚕️ Doctor Management – Add, update, and manage doctor records.  

\- 🧑‍🤝‍🧑 Patient Management – Register new patients, update patient details, and maintain patient history.  

\- 📅 Appointments – Book and manage patient appointments.  

\- 🔐 Authentication – Secure login system with OTP verification (via Jakarta Mail API).  

\- 🗄 File Storage – Patient and appointment records are saved in text files.  

\- 🛢 Database Support – MySQL Connector integration for structured data management.  



---



\## 🛠 Technologies Used

\- Java (Core + OOP)

\- MySQL Connector (JDBC)  

\- Jakarta Mail API (for OTP-based login)  

\- File Handling in Java  

\- IDE: IntelliJ IDEA 



---



\## 📂 Project Structure

Hospital/

├── src/

│ ├── DS/ # Data structures

│ ├── Hospital\_Management/ # Core hospital, doctor, patient management

│ ├── Registration/ # Login \& OTP handling

├── Appointment.txt # Appointment records

├── Patient\_File.txt # Patient data

└── out/ # Compiled class files



📌 Future Enhancements



* Replace file storage with full database backend.
* Add GUI/JavaFX/Spring Boot frontend.
* Role-based access (Admin, Doctor, Patient).
* Integration with SMS/Email for notifications
