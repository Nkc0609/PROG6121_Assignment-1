/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.assignment1.medicare;
/**
 *
 * @author masem
 */

import java.util.*;

public class MediCare {
    public static void main(String[] args) {
        HospitalManager manager = new HospitalManager();
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n1.Register 2.Search 3.Update 4.Delete 5.Allocate Bed 6.Release Bed 7.Ward Layout 8.Report 9.Exit");
            int choice = sc.nextInt(); sc.nextLine();

            switch (choice) {
                case 1 -> {
                    System.out.print("ID: "); String id = sc.nextLine();
                    System.out.print("First Name: "); String fn = sc.nextLine();
                    System.out.print("Last Name: "); String ln = sc.nextLine();
                    System.out.print("Age: "); int age = sc.nextInt(); sc.nextLine();
                    System.out.print("Gender: "); String g = sc.nextLine();
                    System.out.print("Condition: "); String cond = sc.nextLine();
                    System.out.print("Category (INPATIENT/OUTPATIENT/EMERGENCY): "); String cat = sc.nextLine();

                    Patient p = new Patient(id, fn, ln, age, g, cond, cat);
                    if (manager.register(p)) System.out.println("Registered.");
                    else System.out.println("Duplicate ID.");
                }
                case 2 -> { System.out.print("Search ID: "); Patient p = manager.search(sc.nextLine()); if (p!=null) p.display(); else System.out.println("Not found."); }
                case 3 -> {
                    System.out.print("Update ID: "); String id = sc.nextLine();
                    System.out.print("New First Name: "); String fn = sc.nextLine();
                    System.out.print("New Last Name: "); String ln = sc.nextLine();
                    System.out.print("New Age: "); int age = sc.nextInt(); sc.nextLine();
                    System.out.print("New Gender: "); String g = sc.nextLine();
                    System.out.print("New Condition: "); String cond = sc.nextLine();
                    System.out.println(manager.update(id, fn, ln, age, g, cond) ? "Updated." : "Not found.");
                }
                case 4 -> { System.out.print("Delete ID: "); System.out.println(manager.delete(sc.nextLine()) ? "Deleted." : "Not found."); }
                case 5 -> { System.out.print("Patient ID: "); String id = sc.nextLine(); System.out.print("Ward: "); String w = sc.nextLine(); System.out.print("Bed (e.g., B01): "); String b = sc.nextLine(); System.out.println(manager.allocateBed(id,w,b) ? "Allocated." : "Failed."); }
                case 6 -> { System.out.print("Bed to release: "); System.out.println(manager.releaseBed(sc.nextLine()) ? "Released." : "Not occupied."); }
                case 7 -> manager.displayWardLayout();
                case 8 -> manager.report();
                case 9 -> { System.out.println("Exiting..."); return; }
            }
        }
    }
}

class Patient {
    String id, firstName, lastName, gender, condition, category, ward, bed;
    int age;

    Patient(String id, String fn, String ln, int age, String g, String cond, String cat) {
        this.id=id; this.firstName=fn; this.lastName=ln; this.age=age; this.gender=g; this.condition=cond; this.category=cat;
    }

    void display() {
        System.out.printf("ID:%s | %s %s | Age:%d | Gender:%s | Condition:%s | Category:%s", id, firstName, lastName, age, gender, condition, category);
        if ("INPATIENT".equals(category)) System.out.printf(" | Ward:%s | Bed:%s", ward, bed);
        System.out.println();
    }
}

class HospitalManager {
    List<Patient> patients = new ArrayList<>();
    String[][] bedLayout = new String[4][5]; // 4x5 = 20 beds
    Set<String> occupiedBeds = new HashSet<>();
    final int TOTAL_BEDS = 20;

    HospitalManager() { initializeBeds(); }

    final void initializeBeds() {
        int count=1;
        for(int i=0;i<4;i++) for(int j=0;j<5;j++) bedLayout[i][j]=String.format("B%02d",count++);
    }

    boolean register(Patient p) { return patients.stream().noneMatch(x->x.id.equalsIgnoreCase(p.id)) && patients.add(p); }
    Patient search(String id) { return patients.stream().filter(p->p.id.equalsIgnoreCase(id)).findFirst().orElse(null); }
    boolean update(String id, String fn, String ln, int age, String g, String cond) {
        Patient p = search(id); if (p==null) return false;
        p.firstName=fn; p.lastName=ln; p.age=age; p.gender=g; p.condition=cond; return true;
    }
    boolean delete(String id) {
        Patient p = search(id); if (p==null) return false;
        if ("INPATIENT".equals(p.category)) occupiedBeds.remove(p.bed);
        return patients.remove(p);
    }
    boolean allocateBed(String id, String ward, String bed) {
        Patient p = search(id);
        if (p==null || occupiedBeds.contains(bed) || occupiedBeds.size()>=TOTAL_BEDS) return false;
        p.category="INPATIENT"; p.ward=ward; p.bed=bed; occupiedBeds.add(bed); return true;
    }
    boolean releaseBed(String bed) {
        for (Patient p:patients) {
            if ("INPATIENT".equals(p.category) && bed.equals(p.bed)) {
                p.category="OUTPATIENT"; p.ward=p.bed=null; occupiedBeds.remove(bed); return true;
            }
        }
        return false;
    }
    void displayWardLayout() {
        System.out.println("\n--- Ward Bed Layout (4x5) ---");
        for(int i=0;i<4;i++) {
            for(int j=0;j<5;j++) {
                String bed=bedLayout[i][j];
                System.out.print("[" + bed + (occupiedBeds.contains(bed)?": OCC":": AVL") + "] ");
            }
            System.out.println();
        }
    }
    void report() {
        System.out.println("Patients:"+patients.size()+" | Beds:"+occupiedBeds.size()+" | Occupancy:"+ (occupiedBeds.size()*100.0/TOTAL_BEDS)+"%");
        patients.forEach(Patient::display);
    }
}
