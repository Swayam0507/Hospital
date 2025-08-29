package Hospital_Management;

public abstract class Patient {
    int id;
    String name;
    String disease;
    int age;

    public Patient(int id, String name, String diseases, int age) {
        this.id = id;
        this.name = name;
        this.disease = diseases;
        this.age = age;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) return true;
        if (!(object instanceof Patient)) return false;

        Patient patient = (Patient) object;

        if (age != patient.age) return false;
        if (name == null) {
            if (patient.name != null) return false;
        } else if (!name.equalsIgnoreCase(patient.name)) return false;

        if (disease == null) {
            return patient.disease == null;
        } else {
            return disease.equalsIgnoreCase(patient.disease);
        }
    }

    @Override
    public int hashCode() {
        int result = 17;
        result = 31 * result + (name == null ? 0 : name.toLowerCase().hashCode());
        result = 31 * result + (disease == null ? 0 : disease.toLowerCase().hashCode());
        result = 31 * result + age;
        return result;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDisease() {
        return disease;
    }

    public void setDisease(String disease) {
        this.disease = disease;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String toTableRow() {
        return String.format("| %-4d | %-14s | %-16s | %-4d |\n", id, name, disease, age);
    }
}
