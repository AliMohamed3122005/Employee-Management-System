package managers;
import employee.Employee;
import employee.FullTimeEmployee;
import employee.PartTimeEmployee;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.*;

import department.*;

/**
 * FileHandler
 */
public class FileHandler 
{   
    // Fields
    private final String employeeFilePath = "employees.csv";
    private final String departmentFilePath = "department.csv";

    // default Constructor

    // Getter
    public String getEmployeeFilePath(){return this.employeeFilePath;}
    
    public String getDepartmentFilePath(){return this.departmentFilePath;}

    protected void saveEmployees(List <Employee> employees)
    {
        if(employees==null)
            throw new IllegalArgumentException("File Employees Cannot be Null");
        List<String> rows = new ArrayList<>();
        rows.add("Type,Employee ID,age,Full Name,Department ID,Position,Salary Details");
        for (Employee employee : employees) {
            String departmentId = employee.getDepartment() == null
                    ? "" : employee.getDepartment().getDepartmentId();
            if (employee instanceof FullTimeEmployee) {
                FullTimeEmployee fullTime = (FullTimeEmployee) employee;
                rows.add(csvRow("Full-Time", String.valueOf(fullTime.getEmployeeID()),
                        String.valueOf(fullTime.getAge()), fullTime.getFullname(), departmentId,
                        fullTime.getPostion(), fullTime.getSalary() + "|" + fullTime.getBounus()));
            } else if (employee instanceof PartTimeEmployee) {
                PartTimeEmployee partTime = (PartTimeEmployee) employee;
                rows.add(csvRow("Part-Time", String.valueOf(partTime.getEmployeeID()),
                        String.valueOf(partTime.getAge()), partTime.getFullname(), departmentId,
                        partTime.getPostion(), partTime.getHourlyRate() + "|" + partTime.getHoursWorked()));
            }
        }
        writeRows(employeeFilePath, rows, "Failed to save employees");
    }   
    protected List<Employee> loadEmployees()
    {   
        File file = new File(employeeFilePath);
        if(! file.exists())
            return new ArrayList<>();
        else 
        {
            try(BufferedReader reader = Files.newBufferedReader(
                    Paths.get(employeeFilePath), StandardCharsets.UTF_8))
            {   
                reader.readLine(); // Header
                List<Employee> employees = new ArrayList<>();
                Set<Integer> employeeIDs = new HashSet<>();
                String line;
                List <Department> departments = loadDepartments();
                while((line = reader.readLine()) != null) 
                {   
                    if(line.isBlank())
                    {continue;}
                    String []data;
                    try { data = parseCsvRow(line); }
                    catch (IllegalArgumentException exception) { continue; }
                    if(data.length != 7)
                        continue;
                    if(data[0].equals("Full-Time"))
                    {   
                        int employeeID;
                        try{employeeID = Integer.parseInt(data[1]);}
                        catch(NumberFormatException e){continue;}
                        int age;
                        try{age = Integer.parseInt(data[2]);}
                        catch(NumberFormatException e){continue;}
                        String fullName = data[3].trim();
                        String departmentID = data[4].trim();
                        Department employeeDepartment = resolveDepartment(departments, departmentID);
                        String position = data[5].trim();
                        String []dataSalary = data[6].split("\\|",-1);
                        if(dataSalary.length != 2)
                            continue;
                        double salary;
                        try
                        {
                            salary = Double.parseDouble(dataSalary[0]);
                        }   
                        catch(NumberFormatException | ArrayIndexOutOfBoundsException e)
                        {continue;}
                        double bonus;
                        try
                        {
                            bonus = Double.parseDouble(dataSalary[1]);
                        }   
                        catch(NumberFormatException | ArrayIndexOutOfBoundsException e)
                        {continue;}
                        
                        if (employeeIDs.contains(employeeID))
                            continue;
                        try {
                            FullTimeEmployee employee = new FullTimeEmployee(
                                    employeeID, fullName, age, employeeDepartment,
                                    position, salary, bonus);
                            employees.add(employee);
                            employeeIDs.add(employeeID);
                        } catch (IllegalArgumentException exception) {
                            continue;
                        }
                        
                    }


                    else if(data[0].equals("Part-Time"))
                    {   
                        int employeeID; 
                        try{employeeID = Integer.parseInt(data[1]);}
                        catch(NumberFormatException | ArrayIndexOutOfBoundsException e)
                        {continue;}
                        int age;
                        try{age = Integer.parseInt(data[2]);}
                        catch(NumberFormatException | ArrayIndexOutOfBoundsException e)
                        {continue;}
                        String fullName = data[3].trim();
                        String departmentID = data[4].trim();
                        Department employeeDepartment = resolveDepartment(departments, departmentID);
                        String position = data[5].trim();
                        String []dataSalary = data[6].split("\\|",-1);
                        if(dataSalary.length != 2)
                            continue;
                        double hourlyRate;
                        try{hourlyRate = Double.parseDouble(dataSalary[0]);}
                        catch(NumberFormatException | ArrayIndexOutOfBoundsException e1)
                        {continue;}
                        double hoursWorked;
                        try{hoursWorked = Double.parseDouble(dataSalary[1]);}
                        catch(NumberFormatException | ArrayIndexOutOfBoundsException e1)
                        {continue;}
                        
                        if (employeeIDs.contains(employeeID))
                            continue;
                        try {
                            PartTimeEmployee employee = new PartTimeEmployee(
                                    employeeID, fullName, age, employeeDepartment,
                                    position, hourlyRate, hoursWorked);
                            employees.add(employee);
                            employeeIDs.add(employeeID);
                        } catch (IllegalArgumentException exception) {
                            continue;
                        }
                    }
                    else continue;


                }
                return employees;
            }
            catch(IOException e)
            {
                throw new RuntimeException("Failed to load employees", e);
            }
        }
    }

    protected void saveDepartments(List <Department> departments)
    {
        if(departments==null)
            throw new IllegalArgumentException("File departments Cannot be Null");
        else 
        {
            List<String> rows = new ArrayList<>();
            rows.add("Department Name,Depaertment ID");
            for (Department department : departments) {
                rows.add(csvRow(department.getDepartmentName(), department.getDepartmentId()));
            }
            writeRows(departmentFilePath, rows, "Failed to save departments");
        }
    }

    protected List<Department> loadDepartments()
    {   
        File file = new File(departmentFilePath);
        if(! file.exists())
            return new ArrayList<>();
        else 
        {
            try(BufferedReader reader = Files.newBufferedReader(
                    Paths.get(departmentFilePath), StandardCharsets.UTF_8))
            {   
                reader.readLine(); // Header
                List<Department> departments = new ArrayList<>();
                String line;

                while((line = reader.readLine()) != null) 
                {   
                    if(line.isBlank())
                    {continue;}
                    String []data;
                    try { data = parseCsvRow(line); }
                    catch (IllegalArgumentException exception) { continue; }
                    if(data.length != 2)
                        continue;
                    String departmentName = data[0].trim();
                    if(departmentName.isEmpty())
                        continue;
                    
                    String departmentId = (data[1].trim());
                    
                    try {
                        departments.add(new Department(departmentName, departmentId));
                    } catch (IllegalArgumentException exception) {
                        continue;
                    }
                }
                return departments;
            }
            catch(IOException e)
            {
                throw new RuntimeException("Failed to load departments", e);
            }
        }
    }

    // If the department id on the employee row no longer matches any loaded
    // department, keep the employee instead of dropping the whole record:
    // Employee requires a non-null department, so reconstruct a placeholder
    // that preserves the original id rather than letting the row be skipped.
    private Department resolveDepartment(List<Department> departments, String departmentID) {
        for (Department dept : departments) {
            if (dept.getDepartmentId().equals(departmentID)) {
                return dept;
            }
        }
        if (departmentID.isEmpty()) {
            return new Department("UNASSIGNED", "UNASSIGNED");
        }
        try {
            return new Department("UNKNOWN", departmentID);
        } catch (IllegalArgumentException invalidId) {
            return new Department("UNASSIGNED", "UNASSIGNED");
        }
    }

    private String csvRow(String... values) {
        List<String> escaped = new ArrayList<>();
        for (String value : values) {
            if (value == null) {
                value = "";
            }
            if (value.contains("\n") || value.contains("\r")) {
                throw new IllegalArgumentException("CSV fields cannot contain line breaks.");
            }
            if (value.contains(",") || value.contains("\"")) {
                value = "\"" + value.replace("\"", "\"\"") + "\"";
            }
            escaped.add(value);
        }
        return String.join(",", escaped);
    }

    private String[] parseCsvRow(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean inQuotes = false;
        boolean quoteClosed = false;

        for (int i = 0; i < line.length(); i++) {
            char current = line.charAt(i);
            if (inQuotes) {
                if (current == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        field.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                        quoteClosed = true;
                    }
                } else {
                    field.append(current);
                }
            } else if (quoteClosed) {
                if (current != ',') {
                    throw new IllegalArgumentException("Invalid CSV quoting.");
                }
                fields.add(field.toString());
                field.setLength(0);
                quoteClosed = false;
            } else if (current == ',') {
                fields.add(field.toString());
                field.setLength(0);
            } else if (current == '"' && field.length() == 0) {
                inQuotes = true;
            } else if (current == '"') {
                throw new IllegalArgumentException("Invalid CSV quoting.");
            } else {
                field.append(current);
            }
        }

        if (inQuotes) {
            throw new IllegalArgumentException("Unclosed CSV quote.");
        }
        fields.add(field.toString());
        return fields.toArray(new String[0]);
    }

    private void writeRows(String filePath, List<String> rows, String errorMessage) {
        Path target = Paths.get(filePath).toAbsolutePath();
        Path temporary = null;
        try {
            temporary = Files.createTempFile(target.getParent(),
                    target.getFileName().toString(), ".tmp");
            try (BufferedWriter writer = new BufferedWriter(
                    new OutputStreamWriter(new FileOutputStream(temporary.toFile()),
                            StandardCharsets.UTF_8))) {
                for (String row : rows) {
                    writer.write(row);
                    writer.newLine();
                }
            }
            try {
                Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (java.nio.file.AtomicMoveNotSupportedException exception) {
                Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException exception) {
            throw new RuntimeException(errorMessage, exception);
        } finally {
            if (temporary != null) {
                try { Files.deleteIfExists(temporary); }
                catch (IOException ignored) { }
            }
        }
    }
}
